package tn.eniso.computehive.modules.diagnostics.infra;

import java.time.Instant;

/** Vue publique : ni l'erreur brute ni les logs ne sortent du module. */
public record DiagnosisInfo(String jobId, long attemptId, DiagnosisStatus status, DiagnosisCategory category,
                            String cause, String suggestion, String model, Instant createdAt, Instant updatedAt) {

    public static DiagnosisInfo of(Diagnosis d) {
        return new DiagnosisInfo(d.getJobId(), d.getAttemptId(), d.getStatus(), d.getCategory(),
            d.getCause(), d.getSuggestion(), d.getModel(), d.getCreatedAt(), d.getUpdatedAt());
    }
}
