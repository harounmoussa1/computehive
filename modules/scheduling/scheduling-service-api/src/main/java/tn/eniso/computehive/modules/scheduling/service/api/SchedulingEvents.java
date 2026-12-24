
package tn.eniso.computehive.modules.scheduling.service.api;

import tn.eniso.computehive.extensions.broker.api.Topic;
import tn.eniso.computehive.modules.scheduling.infra.AttemptFailedEvent;

/**
 * Événements publics publiés par Scheduling.
 */
public final class SchedulingEvents {

    /**
     * Une tentative vient de passer à FAILED.
     *
     * Clé Kafka : jobId:attemptId
     */
    public static final Topic<AttemptFailedEvent> ATTEMPT_FAILED =
        Topic.of(
            "scheduling.attempt-failed",
            AttemptFailedEvent.class
        );

    private SchedulingEvents() {
    }
}
