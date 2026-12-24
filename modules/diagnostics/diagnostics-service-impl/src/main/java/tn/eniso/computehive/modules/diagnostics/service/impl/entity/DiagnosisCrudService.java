package tn.eniso.computehive.modules.diagnostics.service.impl.entity;

import tn.eniso.computehive.core.infra.exception.NotFoundException;
import tn.eniso.computehive.core.service.api.interceptor.InterceptorDispatcher;
import tn.eniso.computehive.core.service.api.interceptor.LifecyclePhase;
import tn.eniso.computehive.modules.diagnostics.dal.api.DiagnosisRepository;
import tn.eniso.computehive.modules.diagnostics.infra.Diagnosis;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/** Seul propriétaire du repository : toute écriture passe ici, chacune dans sa propre transaction. */
@Service
public class DiagnosisCrudService {

    private final DiagnosisRepository repository;
    private final InterceptorDispatcher interceptors;

    public DiagnosisCrudService(DiagnosisRepository repository, InterceptorDispatcher interceptors) {
        this.repository = repository;
        this.interceptors = interceptors;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public Diagnosis create(Diagnosis diagnosis) {
        interceptors.dispatch(LifecyclePhase.BEFORE_ADD, diagnosis, null);
        Diagnosis saved = repository.save(diagnosis);
        interceptors.dispatch(LifecyclePhase.AFTER_ADD, saved, null);
        return saved;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public Diagnosis update(String id, Consumer<Diagnosis> change) {
        Diagnosis diagnosis = repository.findById(id).orElseThrow(() -> new NotFoundException("Diagnosis", id));
        Diagnosis previous = diagnosis.copy();
        change.accept(diagnosis);
        interceptors.dispatch(LifecyclePhase.BEFORE_UPDATE, diagnosis, previous);
        Diagnosis saved = repository.save(diagnosis);
        interceptors.dispatch(LifecyclePhase.AFTER_UPDATE, saved, previous);
        return saved;
    }

    @Transactional(readOnly = true)
    public Optional<Diagnosis> findByJobAndAttempt(String jobId, long attemptId) {
        return repository.findByJobAndAttempt(jobId, attemptId);
    }

    @Transactional(readOnly = true)
    public Optional<Diagnosis> findLatestByJob(String jobId) {
        return repository.findLatestByJob(jobId);
    }

    @Transactional(readOnly = true)
    public List<Diagnosis> findDue(Instant now, int limit) {
        return repository.findDue(now, limit);
    }
}
