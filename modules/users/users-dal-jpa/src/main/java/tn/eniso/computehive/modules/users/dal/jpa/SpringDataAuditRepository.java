
package tn.eniso.computehive.modules.users.dal.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

interface SpringDataAuditRepository
    extends JpaRepository<JpaAuditEntry, String> {
}
