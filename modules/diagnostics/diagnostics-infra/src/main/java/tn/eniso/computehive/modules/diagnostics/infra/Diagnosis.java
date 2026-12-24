package tn.eniso.computehive.modules.diagnostics.infra;

import tn.eniso.computehive.core.infra.exception.ConflictException;
import tn.eniso.computehive.core.infra.util.Checks;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

/** Diagnostic d'une tentative échouée. Les changements d'état passent par les méthodes métier. */
public class Diagnosis {

    private String id;
    private String jobId;
    private long attemptId;
    private String error;
    private String logTail;
    private Instant failedAt;
    private DiagnosisStatus status;
    private int attempts;
    private Instant nextAttemptAt;
    private Instant lockedUntil;
    private DiagnosisCategory category;
    private String cause;
    private String suggestion;
    private String model;
    private Instant createdAt;
    private Instant updatedAt;
    private Long version;

    public static Diagnosis open(String jobId, long attemptId, String error, String logTail,
                                 Instant failedAt, Instant now) {
        Diagnosis d = new Diagnosis();
        d.id = UUID.randomUUID().toString();
        d.jobId = Checks.requireNonBlank(jobId, "jobId");
        d.attemptId = attemptId;
        d.error = error;
        d.logTail = logTail;
        d.failedAt = Checks.requireNonNull(failedAt, "failedAt");
        d.status = DiagnosisStatus.PENDING;
        d.nextAttemptAt = now;
        d.createdAt = now;
        d.updatedAt = now;
        return d;
    }

    public boolean isDue(Instant now) {
        return switch (status) {
            case PENDING -> !nextAttemptAt.isAfter(now);
            case RUNNING -> lockedUntil.isBefore(now);
            case DONE, UNAVAILABLE -> false;
        };
    }

    /** Réserve le diagnostic pour un appel au modèle. */
    public void claim(Instant now, Duration lease) {
        if (!isDue(now)) {
            throw new ConflictException("diagnosis " + id + " is not due");
        }
        status = DiagnosisStatus.RUNNING;
        attempts++;
        lockedUntil = now.plus(lease);
        updatedAt = now;
    }

    public void succeed(DiagnosisCategory category, String cause, String suggestion, String model, Instant now) {
        this.category = category;
        this.cause = cause;
        this.suggestion = suggestion;
        this.model = model;
        end(DiagnosisStatus.DONE, now);
    }

    public void failAttempt(int maxAttempts, Instant now, Duration retryDelay) {
        if (attempts >= maxAttempts) {
            end(DiagnosisStatus.UNAVAILABLE, now);
        } else {
            end(DiagnosisStatus.PENDING, now);
            nextAttemptAt = now.plus(retryDelay);
        }
    }

    /** Le modèle n'a pas été appelé (disjoncteur ouvert) : l'essai n'est pas compté. */
    public void postpone(Instant now, Duration delay) {
        attempts--;
        end(DiagnosisStatus.PENDING, now);
        nextAttemptAt = now.plus(delay);
    }

    public void retry(Instant now) {
        if (status != DiagnosisStatus.DONE && status != DiagnosisStatus.UNAVAILABLE) {
            throw new ConflictException("diagnosis is already " + status);
        }
        attempts = 0;
        category = null;
        cause = null;
        suggestion = null;
        model = null;
        end(DiagnosisStatus.PENDING, now);
        nextAttemptAt = now;
    }

    private void end(DiagnosisStatus next, Instant now) {
        status = next;
        lockedUntil = null;
        updatedAt = now;
    }

    public Diagnosis copy() {
        Diagnosis c = new Diagnosis();
        c.id = id;
        c.jobId = jobId;
        c.attemptId = attemptId;
        c.error = error;
        c.logTail = logTail;
        c.failedAt = failedAt;
        c.status = status;
        c.attempts = attempts;
        c.nextAttemptAt = nextAttemptAt;
        c.lockedUntil = lockedUntil;
        c.category = category;
        c.cause = cause;
        c.suggestion = suggestion;
        c.model = model;
        c.createdAt = createdAt;
        c.updatedAt = updatedAt;
        c.version = version;
        return c;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getJobId() {
        return jobId;
    }

    public void setJobId(String jobId) {
        this.jobId = jobId;
    }

    public long getAttemptId() {
        return attemptId;
    }

    public void setAttemptId(long attemptId) {
        this.attemptId = attemptId;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public String getLogTail() {
        return logTail;
    }

    public void setLogTail(String logTail) {
        this.logTail = logTail;
    }

    public Instant getFailedAt() {
        return failedAt;
    }

    public void setFailedAt(Instant failedAt) {
        this.failedAt = failedAt;
    }

    public DiagnosisStatus getStatus() {
        return status;
    }

    public void setStatus(DiagnosisStatus status) {
        this.status = status;
    }

    public int getAttempts() {
        return attempts;
    }

    public void setAttempts(int attempts) {
        this.attempts = attempts;
    }

    public Instant getNextAttemptAt() {
        return nextAttemptAt;
    }

    public void setNextAttemptAt(Instant nextAttemptAt) {
        this.nextAttemptAt = nextAttemptAt;
    }

    public Instant getLockedUntil() {
        return lockedUntil;
    }

    public void setLockedUntil(Instant lockedUntil) {
        this.lockedUntil = lockedUntil;
    }

    public DiagnosisCategory getCategory() {
        return category;
    }

    public void setCategory(DiagnosisCategory category) {
        this.category = category;
    }

    public String getCause() {
        return cause;
    }

    public void setCause(String cause) {
        this.cause = cause;
    }

    public String getSuggestion() {
        return suggestion;
    }

    public void setSuggestion(String suggestion) {
        this.suggestion = suggestion;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }
}
