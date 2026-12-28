package tn.eniso.computehive.modules.quotas.dal.jpa;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import tn.eniso.computehive.modules.quotas.dal.api.UsageRepository;
import tn.eniso.computehive.modules.quotas.infra.Usage;

import java.util.List;
import java.time.Instant;
import tn.eniso.computehive.modules.quotas.infra.UsageEvent;
import java.util.Optional;

/** Implémentation JPA de {@link UsageRepository}. */
@Repository
class JpaUsageRepository implements UsageRepository {

    private static final Sort BY_CONSUMPTION = Sort.by(Sort.Order.desc("gpuSeconds"), Sort.Order.desc("cpuSeconds"),
            Sort.Order.asc("userId"));

    private final SpringDataUsageRepository repository;

    @jakarta.persistence.PersistenceContext
    private jakarta.persistence.EntityManager entityManager;
    private final SpringDataUsageEventRepository events;

    JpaUsageRepository(SpringDataUsageRepository repository, SpringDataUsageEventRepository events) {
        this.events = events;
        this.repository = repository;
    }

    /**
     * {@code saveAndFlush} : la version incrémentée n'est connue qu'après l'écriture. Une consommation nouvelle
     * (sans version) dont l'utilisateur existe déjà est refusée plutôt que fusionnée en silence.
     */
    @Override
    public Usage save(Usage usage) {
        if (usage.getVersion() == null && repository.existsById(usage.getUserId())) {
            throw new DataIntegrityViolationException("usage of " + usage.getUserId() + " already exists");
        }
        return repository.saveAndFlush(JpaUsage.from(usage)).toDomain();
    }

    @Override
    public Optional<Usage> findByUserId(String userId) {
        return repository.findById(userId).map(JpaUsage::toDomain);
    }

    @Override
    public List<Usage> findAllByConsumption() {
        return repository.findAll(BY_CONSUMPTION).stream().map(JpaUsage::toDomain).toList();
    }

    @Override public boolean hasEvent(String jobId) { return events.existsById(jobId); }
    @Override public void appendEvent(UsageEvent event) {
        // persist, not merge: a duplicate job must fail the transaction.
        entityManager.persist(JpaUsageEvent.from(event));
        entityManager.flush();
    }
    @Override public List<UsageEvent> history(String userId, Instant since, Instant until) {
        var rows = userId == null
          ? events.findByFinishedAtGreaterThanEqualAndFinishedAtLessThanOrderByFinishedAtAsc(since, until)
          : events.findByUserIdAndFinishedAtGreaterThanEqualAndFinishedAtLessThanOrderByFinishedAtAsc(userId, since, until);
        return rows.stream().map(JpaUsageEvent::domain).toList();
    }
}
