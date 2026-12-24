
package tn.eniso.computehive.modules.scheduling.infra.agent;

import tn.eniso.computehive.core.infra.util.Checks;

public record FinishedReport(
    String jobId,
    long attemptId,
    Outcome outcome,
    Double accuracy,
    String error,
    int lastCheckpointEpoch,
    String logTail
) {

    public FinishedReport {
        Checks.requireNonBlank(jobId, "jobId");
        Checks.requireNonNull(outcome, "outcome");
    }

    /**
     * Constructeur de compatibilité avec les anciens appels.
     */
    public FinishedReport(
        String jobId,
        long attemptId,
        Outcome outcome,
        Double accuracy,
        String error,
        int lastCheckpointEpoch
    ) {
        this(
            jobId,
            attemptId,
            outcome,
            accuracy,
            error,
            lastCheckpointEpoch,
            null
        );
    }

    public enum Outcome {
        SUCCEEDED,
        FAILED,
        STOPPED,
        FENCED,
        INTERRUPTED
    }
}
