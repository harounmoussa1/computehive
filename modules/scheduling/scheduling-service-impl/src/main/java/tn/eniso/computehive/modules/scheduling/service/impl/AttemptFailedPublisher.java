
package tn.eniso.computehive.modules.scheduling.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import tn.eniso.computehive.core.service.api.interceptor.EntityInterceptor;
import tn.eniso.computehive.core.service.api.interceptor.InterceptorEvent;
import tn.eniso.computehive.core.service.api.interceptor.LifecyclePhase;

import tn.eniso.computehive.extensions.broker.api.MessageBroker;

import tn.eniso.computehive.modules.scheduling.infra.Assignment;
import tn.eniso.computehive.modules.scheduling.infra.AssignmentStatus;
import tn.eniso.computehive.modules.scheduling.infra.AttemptFailedEvent;
import tn.eniso.computehive.modules.scheduling.service.api.SchedulingEvents;

import java.util.Set;

/**
 * Publie ATTEMPT_FAILED lorsqu'une Assignment passe à FAILED.
 *
 * Publication après commit grâce à LifecyclePhase.AFTER_UPDATE.
 */
@Component
public class AttemptFailedPublisher
    implements EntityInterceptor<Assignment> {

    private static final Logger log =
        LoggerFactory.getLogger(AttemptFailedPublisher.class);

    private final MessageBroker broker;

    public AttemptFailedPublisher(MessageBroker broker) {
        this.broker = broker;
    }

    @Override
    public Class<Assignment> entityType() {
        return Assignment.class;
    }

    @Override
    public Set<LifecyclePhase> phases() {
        return Set.of(LifecyclePhase.AFTER_UPDATE);
    }

    @Override
    public void onEvent(InterceptorEvent<Assignment> event) {

        Assignment current = event.entity();
        Assignment previous = event.previous();

        boolean justFailed =
            current.getStatus() == AssignmentStatus.FAILED
                && previous != null
                && previous.getStatus() != AssignmentStatus.FAILED;

        if (!justFailed) {
            return;
        }

        AttemptFailedEvent payload = new AttemptFailedEvent(
            current.getJob().id(),
            current.getAttemptId(),
            current.getEndReason(),
            current.getLogTail(),
            current.getEndedAt()
        );

        String key = current.getJob().id()
            + ":"
            + current.getAttemptId();

        broker.publish(
            SchedulingEvents.ATTEMPT_FAILED,
            key,
            payload
        );

        log.info(
            "Published {} for job {} attempt {}",
            SchedulingEvents.ATTEMPT_FAILED.name(),
            current.getJob().id(),
            current.getAttemptId()
        );
    }
}
