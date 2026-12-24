
package tn.eniso.computehive.modules.scheduling.infra;

import tn.eniso.computehive.core.infra.util.Checks;

import java.time.Instant;

/**
 * Événement publié lorsqu'une tentative de job passe à FAILED.
 *
 * Cet événement est destiné aux consommateurs externes,
 * notamment au module diagnostics.
 */
public record AttemptFailedEvent(
    String jobId,
    long attemptId,
    String error,
    String logTail,
    Instant failedAt
) {

    public AttemptFailedEvent {
        Checks.requireNonBlank(jobId, "jobId");
        Checks.require(attemptId >= 1, "attemptId must be >= 1");
        Checks.requireNonNull(failedAt, "failedAt");
    }
}
