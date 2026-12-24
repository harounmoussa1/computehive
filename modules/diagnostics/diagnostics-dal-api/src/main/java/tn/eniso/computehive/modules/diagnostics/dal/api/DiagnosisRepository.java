package tn.eniso.computehive.modules.diagnostics.dal.api;

import tn.eniso.computehive.modules.diagnostics.infra.Diagnosis;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface DiagnosisRepository {

    Diagnosis save(Diagnosis diagnosis);

    Optional<Diagnosis> findById(String id);

    Optional<Diagnosis> findByJobAndAttempt(String jobId, long attemptId);

    /** Diagnostic de la tentative la plus récente du job. */
    Optional<Diagnosis> findLatestByJob(String jobId);

    /** Diagnostics à traiter : PENDING arrivés à échéance, ou RUNNING dont la réservation a expiré. */
    List<Diagnosis> findDue(Instant now, int limit);
}
