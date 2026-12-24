package tn.eniso.computehive.modules.diagnostics.dal.jpa;

import tn.eniso.computehive.modules.diagnostics.infra.Diagnosis;
import tn.eniso.computehive.modules.diagnostics.infra.DiagnosisCategory;
import tn.eniso.computehive.modules.diagnostics.infra.DiagnosisStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;

@Entity
@Table(schema = "diagnostics", name = "diagnosis")
class JpaDiagnosis {

    @Id
    private String id;

    @Column(name = "job_id")
    private String jobId;

    @Column(name = "attempt_id")
    private long attemptId;

    @Column(name = "error", columnDefinition = "TEXT")
    private String error;

    @Column(name = "log_tail", columnDefinition = "TEXT")
    private String logTail;

    @Column(name = "failed_at")
    private Instant failedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private DiagnosisStatus status;

    @Column(name = "attempts")
    private int attempts;

    @Column(name = "next_attempt_at")
    private Instant nextAttemptAt;

    @Column(name = "locked_until")
    private Instant lockedUntil;

    @Enumerated(EnumType.STRING)
    @Column(name = "category")
    private DiagnosisCategory category;

    @Column(name = "cause", columnDefinition = "TEXT")
    private String cause;

    @Column(name = "suggestion", columnDefinition = "TEXT")
    private String suggestion;

    @Column(name = "model")
    private String model;

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @Version
    private Long version;

    protected JpaDiagnosis() {
    }

    static JpaDiagnosis from(Diagnosis d) {
        JpaDiagnosis e = new JpaDiagnosis();
        e.id = d.getId();
        e.jobId = d.getJobId();
        e.attemptId = d.getAttemptId();
        e.error = d.getError();
        e.logTail = d.getLogTail();
        e.failedAt = d.getFailedAt();
        e.status = d.getStatus();
        e.attempts = d.getAttempts();
        e.nextAttemptAt = d.getNextAttemptAt();
        e.lockedUntil = d.getLockedUntil();
        e.category = d.getCategory();
        e.cause = d.getCause();
        e.suggestion = d.getSuggestion();
        e.model = d.getModel();
        e.createdAt = d.getCreatedAt();
        e.updatedAt = d.getUpdatedAt();
        e.version = d.getVersion();
        return e;
    }

    Diagnosis toDomain() {
        Diagnosis d = new Diagnosis();
        d.setId(id);
        d.setJobId(jobId);
        d.setAttemptId(attemptId);
        d.setError(error);
        d.setLogTail(logTail);
        d.setFailedAt(failedAt);
        d.setStatus(status);
        d.setAttempts(attempts);
        d.setNextAttemptAt(nextAttemptAt);
        d.setLockedUntil(lockedUntil);
        d.setCategory(category);
        d.setCause(cause);
        d.setSuggestion(suggestion);
        d.setModel(model);
        d.setCreatedAt(createdAt);
        d.setUpdatedAt(updatedAt);
        d.setVersion(version);
        return d;
    }
}
