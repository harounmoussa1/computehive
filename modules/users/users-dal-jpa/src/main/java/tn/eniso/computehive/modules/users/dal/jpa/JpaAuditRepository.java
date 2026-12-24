
package tn.eniso.computehive.modules.users.dal.jpa;

import org.springframework.stereotype.Repository;
import tn.eniso.computehive.modules.users.dal.api.AuditRepository;
import tn.eniso.computehive.modules.users.infra.AuditEntry;

@Repository
class JpaAuditRepository implements AuditRepository {

    private final SpringDataAuditRepository repository;

    JpaAuditRepository(SpringDataAuditRepository repository) {
        this.repository = repository;
    }

    @Override
    public void save(AuditEntry entry) {
        repository.save(JpaAuditEntry.from(entry));
    }
}
