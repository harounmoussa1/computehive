package tn.eniso.computehive.modules.diagnostics.service.impl;

import tn.eniso.computehive.extensions.broker.api.MessageBroker;
import tn.eniso.computehive.extensions.broker.api.Subscription;
import tn.eniso.computehive.modules.diagnostics.infra.Diagnosis;
import tn.eniso.computehive.modules.diagnostics.service.impl.entity.DiagnosisCrudService;
import tn.eniso.computehive.modules.scheduling.infra.AttemptFailedEvent;
import tn.eniso.computehive.modules.scheduling.service.api.SchedulingEvents;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.SmartLifecycle;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;
import java.time.Clock;

/** Enregistre un diagnostic PENDING. Le modèle n'est jamais appelé ici. */
@Component
public class AttemptFailedListener implements SmartLifecycle {

    static final String SUBSCRIBER = "diagnostics.attempt-failed";

    private final MessageBroker broker;
    private final DiagnosisCrudService diagnoses;
    private final Clock clock;
    private Subscription subscription;

    public AttemptFailedListener(MessageBroker broker, DiagnosisCrudService diagnoses, ObjectProvider<Clock> clock) {
        this.broker = broker;
        this.diagnoses = diagnoses;
        this.clock = clock.getIfAvailable(Clock::systemUTC);
    }

    void onAttemptFailed(AttemptFailedEvent event) {
        if (diagnoses.findByJobAndAttempt(event.jobId(), event.attemptId()).isPresent()) {
            return;
        }
        try {
            diagnoses.create(Diagnosis.open(event.jobId(), event.attemptId(), LogSanitizer.clean(event.error()),
                LogSanitizer.clean(event.logTail()), event.failedAt(), clock.instant()));
        } catch (DataIntegrityViolationException e) {
            // Doublon livré en parallèle : l'autre livraison a créé la ligne.
            if (diagnoses.findByJobAndAttempt(event.jobId(), event.attemptId()).isEmpty()) {
                throw e;
            }
        }
    }

    @Override
    public synchronized void start() {
        subscription = broker.subscribe(SchedulingEvents.ATTEMPT_FAILED, SUBSCRIBER,
            event -> onAttemptFailed(event.payload()));
    }

    @Override
    public synchronized void stop() {
        if (subscription != null) {
            subscription.close();
            subscription = null;
        }
    }

    @Override
    public synchronized boolean isRunning() {
        return subscription != null;
    }
}
