package tn.eniso.computehive.modules.diagnostics.dal.jpa;

import tn.eniso.computehive.modules.diagnostics.dal.api.DiagnosisRepository;
import tn.eniso.computehive.modules.diagnostics.infra.Diagnosis;
import tn.eniso.computehive.modules.diagnostics.infra.DiagnosisStatus;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
class JpaDiagnosisRepository implements DiagnosisRepository {

    private final SpringDataDiagnosisRepository repository;

    JpaDiagnosisRepository(SpringDataDiagnosisRepository repository) {
        this.repository = repository;
    }

    /** saveAndFlush : les conflits (doublon, version périmée) sont signalés tout de suite. */
    @Override
    public Diagnosis save(Diagnosis diagnosis) {
        return repository.saveAndFlush(JpaDiagnosis.from(diagnosis)).toDomain();
    }

    @Override
    public Optional<Diagnosis> findById(String id) {
        return repository.findById(id).map(JpaDiagnosis::toDomain);
    }

    @Override
    public Optional<Diagnosis> findByJobAndAttempt(String jobId, long attemptId) {
        return repository.findByJobIdAndAttemptId(jobId, attemptId).map(JpaDiagnosis::toDomain);
    }

    @Override
    public Optional<Diagnosis> findLatestByJob(String jobId) {
        return repository.findFirstByJobIdOrderByAttemptIdDesc(jobId).map(JpaDiagnosis::toDomain);
    }

    @Override
    public List<Diagnosis> findDue(Instant now, int limit) {
        return repository.findDue(DiagnosisStatus.PENDING, DiagnosisStatus.RUNNING, now, PageRequest.of(0, limit))
            .stream().map(JpaDiagnosis::toDomain).toList();
    }
}
