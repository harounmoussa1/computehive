package tn.eniso.computehive.modules.scheduling.ws.grpc;

import org.springframework.beans.factory.annotation.Autowired;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import tn.eniso.computehive.contracts.worker.v1.AgentMessage;
import tn.eniso.computehive.contracts.worker.v1.ServerCommand;
import tn.eniso.computehive.contracts.worker.v1.WorkerGatewayGrpc;
import tn.eniso.computehive.core.infra.exception.ComputeHiveException;
import tn.eniso.computehive.core.infra.exception.NotFoundException;
import tn.eniso.computehive.core.infra.exception.RemoteModuleUnavailableException;
import tn.eniso.computehive.core.infra.exception.ValidationException;
import tn.eniso.computehive.core.infra.log.LogKeys;
import tn.eniso.computehive.modules.scheduling.infra.agent.AgentHello;
import tn.eniso.computehive.modules.scheduling.infra.agent.AgentRegistered;
import tn.eniso.computehive.modules.scheduling.infra.agent.MessageOutcome;
import tn.eniso.computehive.modules.scheduling.service.api.SchedulingModule;

import java.util.function.Supplier;

/**
 * Porte d'entrée des agents : {@code WorkerGateway.Connect}. L'agent ouvre lui-même le stream
 * (aucun port à ouvrir sur les PC) ; le serveur répond sur le même stream.
 *
 * <p>Aucune logique métier : chaque message reçu est traduit ({@link ProtoTranslator}) en <b>un</b> appel
 * de la façade {@link SchedulingModule}, qui décide de tout (fencing, dédoublonnage, appels à jobs et machines).</p>
 *
 * <ul>
 *   <li>Le premier message d'un stream doit être {@code Register} ; sinon le stream est refusé.</li>
 *   <li>Un message refusé par le module (donnée invalide, tentative inconnue…) est journalisé ; le stream
 *       reste ouvert pour les suivants.</li>
 *   <li>Un heartbeat d'une machine inconnue ferme le stream ({@code NOT_FOUND}) : l'agent se reconnecte et se
 *       réinscrit.</li>
 *   <li>{@code Ack(message_id)} répond à chaque heartbeat enregistré et à chaque message durable réglé
 *       ({@code CheckpointSaved}, {@code Finished}, {@code CommandAck}) : l'agent cesse alors de le renvoyer.
 *       {@code Progress} n'en reçoit pas.</li>
 * </ul>
 *
 * <p>L'issue de chaque message est comptée ({@link GatewayMetrics}).</p>
 */
@Component
public class WorkerGatewayService extends WorkerGatewayGrpc.WorkerGatewayImplBase {

    private static final Logger log = LoggerFactory.getLogger(WorkerGatewayService.class);

    private final SchedulingModule scheduling;
    private final AgentSessionRegistry sessions;
    private final GatewayMetrics metrics;

    private String storageUrl = "";

    @Autowired
    void configureStorageUrl(GrpcServerProperties properties) {
        this.storageUrl = properties.storageUrl();
    }

    public WorkerGatewayService(SchedulingModule scheduling, AgentSessionRegistry sessions, GatewayMetrics metrics) {
        this.scheduling = scheduling;
        this.sessions = sessions;
        this.metrics = metrics;
    }

    @Override
    public StreamObserver<AgentMessage> communicate(
        StreamObserver<ServerCommand> responses) {
        return new AgentStream(responses);
    }

    /** Un stream ouvert par un agent : il ne connaît sa machine qu'après le {@code Register}. */
    private final class AgentStream implements StreamObserver<AgentMessage> {

        private final StreamObserver<ServerCommand> responses;
        private AgentSession session;
        private boolean refused;

        private AgentStream(StreamObserver<ServerCommand> responses) {
            this.responses = responses;
        }

        @Override
        public void onNext(AgentMessage message) {
            if (refused) {
                return;
            }
            if (!message.getMessageId().isEmpty()) {
                MDC.put(LogKeys.CORRELATION_ID, message.getMessageId());
            }
            if (session != null) {
                MDC.put(LogKeys.WORKER_ID, session.machineId());
            }
            try {
                if (session == null) {
                    register(message);
                } else {
                    dispatch(message);
                }
            } finally {
                MDC.remove(LogKeys.CORRELATION_ID);
                MDC.remove(LogKeys.WORKER_ID);
            }
        }

        @Override
        public void onError(Throwable error) {
            if (session != null) {
                session.markBroken();
                sessions.close(session);
                log.info("Stream of machine {} broken: {}", session.machineId(), Status.fromThrowable(error));
            }
        }

        @Override
        public void onCompleted() {
            if (session != null) {
                sessions.close(session);
                session.complete();
                log.info("Machine {} closed its stream", session.machineId());
            } else if (!refused) {
                responses.onCompleted();
            }
        }

        /**
         * Inscription, puis ouverture de la session, réponse {@code Registered}, et enfin resynchronisation :
         * dans cet ordre, les {@code StopJob} de la resynchronisation trouvent la session ouverte.
         */
        private void register(AgentMessage message) {
            if (!message.hasRegister()) {
                metrics.received(message, GatewayMetrics.REJECTED);
                refuse(Status.FAILED_PRECONDITION.withDescription("the first message of a stream must be Register"));
                return;
            }
            AgentHello hello;
            AgentRegistered registered;
            try {
                hello = ProtoTranslator.toHello(message.getRegister());
                registered = scheduling.registerAgent(hello);
            } catch (ValidationException e) {
                metrics.received(message, GatewayMetrics.REJECTED);
                refuse(Status.INVALID_ARGUMENT.withDescription(e.getMessage()));
                return;
            } catch (RemoteModuleUnavailableException e) {
                // M/P : machines est injoignable. UNAVAILABLE dit à l'agent de se reconnecter plus tard.
                metrics.received(message, GatewayMetrics.UNAVAILABLE);
                log.warn("Registration of agent {} postponed: {}", message.getRegister().getAgentId(), e.getMessage());
                refuse(Status.UNAVAILABLE.withDescription("server temporarily unavailable, retry later"));
                return;
            }
            metrics.received(message, MessageOutcome.ACCEPTED);
            session = new AgentSession(registered.machineId(), responses);
            sessions.open(session);
            session.send(ProtoTranslator.toRegistered(registered, storageUrl));
            MDC.put(LogKeys.WORKER_ID, registered.machineId());
            log.info("Agent {} connected as machine {}", hello.agentId(), registered.machineId());
            // La resynchronisation fait partie de l'inscription, déjà comptée : un échec est seulement journalisé,
            // et le heartbeat suivant la refait.
            try {
                scheduling.resynchronize(registered.machineId(), hello.running());
            } catch (ComputeHiveException e) {
                log.warn("Resynchronization of machine {} rejected: {}", registered.machineId(), e.getMessage());
            } catch (RuntimeException e) {
                log.error("Resynchronization of machine {} failed", registered.machineId(), e);
            }
        }

        private void dispatch(AgentMessage message) {
            String machineId = session.machineId();
            String messageId = message.getMessageId();
            switch (message.getPayloadCase()) {
                case HEARTBEAT -> {
                    try {
                        metrics.received(message,
                                scheduling.heartbeat(machineId, ProtoTranslator.toHeartbeat(message.getHeartbeat())));
                        // Le bail est prolongé : l'Ack le dit à l'agent, qui sinon finirait par arrêter ses jobs.
                        acknowledge(message);
                    } catch (NotFoundException e) {
                        metrics.received(message, GatewayMetrics.REJECTED);
                        closeUnknownMachine();
                    } catch (ComputeHiveException e) {
                        metrics.received(message, GatewayMetrics.REJECTED);
                        log.warn("Heartbeat of machine {} rejected: {}", machineId, e.getMessage());
                    }
                }
                case PROGRESS -> safely(message, () -> scheduling.reportProgress(machineId, messageId,
                        ProtoTranslator.toProgress(message.getProgress())));
                case CHECKPOINT_SAVED -> durable(message, () -> scheduling.reportCheckpoint(machineId, messageId,
                        ProtoTranslator.toCheckpoint(message.getCheckpointSaved())));
                case FINISHED -> durable(message, () -> scheduling.reportFinished(machineId, messageId,
                        ProtoTranslator.toFinished(message.getFinished())));
                case COMMAND_ACK -> durable(message, () -> scheduling.acknowledge(machineId, messageId,
                        ProtoTranslator.toAck(message.getCommandAck())));
                case REGISTER -> {
                    metrics.received(message, MessageOutcome.IGNORED);
                    log.warn("Machine {} sent Register again on the same stream: ignored", machineId);
                }
                case PAYLOAD_NOT_SET -> {
                    metrics.received(message, MessageOutcome.IGNORED);
                    log.warn("Empty message {} from machine {} ignored", messageId, machineId);
                }
            }
        }

        /**
         * Message durable, gardé par l'outbox de l'agent jusqu'à son {@code Ack} : l'accusé part dès que le message
         * est réglé (docs/worker-protocol.md §6.9).
         */
        private void durable(AgentMessage message, Supplier<MessageOutcome> call) {
            if (safely(message, call)) {
                acknowledge(message);
            }
        }

        /**
         * Un message refusé ou en échec est journalisé ; le stream reste ouvert pour les messages suivants.
         *
         * @return {@code true} si le message est réglé : traité, ou refusé pour de bon (le renvoyer donnerait la
         *         même réponse) ; {@code false} si un module est injoignable ou si le traitement a échoué, auquel cas
         *         l'agent doit le renvoyer
         */
        private boolean safely(AgentMessage message, Supplier<MessageOutcome> call) {
            try {
                metrics.received(message, call.get());
                return true;
            } catch (RemoteModuleUnavailableException e) {
                metrics.received(message, GatewayMetrics.UNAVAILABLE);
                log.warn("{} message {} not processed, a module is unreachable; the agent may send it again: {}",
                        message.getPayloadCase(), message.getMessageId(), e.getMessage());
                return false;
            } catch (ComputeHiveException e) {
                metrics.received(message, GatewayMetrics.REJECTED);
                log.warn("{} message {} rejected: {}", message.getPayloadCase(), message.getMessageId(), e.getMessage());
                return true;
            } catch (RuntimeException e) {
                metrics.received(message, GatewayMetrics.FAILED);
                log.error("{} message {} failed; the agent may send it again", message.getPayloadCase(),
                        message.getMessageId(), e);
                return false;
            }
        }

        /** Un message sans {@code message_id} ne peut pas être acquitté : l'agent ne peut pas l'attendre. */
        private void acknowledge(AgentMessage message) {
            if (!message.getMessageId().isEmpty()) {
                session.send(ProtoTranslator.ackOf(message.getMessageId()));
            }
        }

        private void closeUnknownMachine() {
            log.warn("Heartbeat from unknown machine {}: stream closed, the agent must register again",
                    session.machineId());
            sessions.close(session);
            session.markBroken();
            responses.onError(Status.NOT_FOUND
                    .withDescription("unknown machine " + session.machineId() + ": register again")
                    .asRuntimeException());
            refused = true;
        }

        private void refuse(Status status) {
            refused = true;
            log.warn("Agent stream refused: {}", status.getDescription());
            responses.onError(status.asRuntimeException());
        }
    }
}
