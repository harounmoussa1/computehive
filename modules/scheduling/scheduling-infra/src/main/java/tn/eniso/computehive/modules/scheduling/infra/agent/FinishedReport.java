
package tn.eniso.computehive.modules.scheduling.infra.agent;

import tn.eniso.computehive.core.infra.util.Checks;

public record FinishedReport(
    String jobId,
    long attemptId,
    Outcome outcome,
    Double accuracy,
    String error,
    int lastCheckpointEpoch,
    String logTail,
    String resultKey,
    String resultSha256,
    long resultSizeBytes,
    String resultFileName
) {

    public FinishedReport {
        Checks.requireNonBlank(jobId, "jobId");
        Checks.requireNonNull(outcome, "outcome");
    }

    /** Compatibilité avec les rapports sans nom de fichier. */
    public FinishedReport(String jobId, long attemptId, Outcome outcome, Double accuracy,
                          String error, int lastCheckpointEpoch, String logTail,
                          String resultKey, String resultSha256, long resultSizeBytes) {
        this(jobId, attemptId, outcome, accuracy, error, lastCheckpointEpoch, logTail,
                resultKey, resultSha256, resultSizeBytes, null);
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

    /** Sans fichier de résultat. */
    public FinishedReport(
        String jobId,
        long attemptId,
        Outcome outcome,
        Double accuracy,
        String error,
        int lastCheckpointEpoch,
        String logTail
    ) {
        this(jobId, attemptId, outcome, accuracy, error, lastCheckpointEpoch, logTail, null, null, 0);
    }

    /** {@code true} si l'agent annonce un fichier de résultat, même incomplètement. */
    public boolean hasResult() {
        return resultKey != null || resultSha256 != null || resultSizeBytes > 0;
    }

    public enum Outcome {
        SUCCEEDED,
        FAILED,
        STOPPED,
        FENCED,
        INTERRUPTED
    }
}
