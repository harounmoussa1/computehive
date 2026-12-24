
package tn.eniso.computehive.modules.users.dal.jpa;

import jakarta.persistence.*;
import tn.eniso.computehive.modules.users.infra.AuditEntry;

import java.time.Instant;

@Entity
@Table(schema = "users", name = "audit_log")
class JpaAuditEntry {

    @Id
    private String id;

    @Column(name = "actor_id", nullable = false)
    private String actorId;

    @Column(nullable = false)
    private String action;

    @Column(name = "target_id", nullable = false)
    private String targetId;

    @Column(nullable = false)
    private Instant at;

    protected JpaAuditEntry() {
    }

    static JpaAuditEntry from(AuditEntry entry) {
        JpaAuditEntry entity = new JpaAuditEntry();

        entity.id = entry.id();
        entity.actorId = entry.actorId();
        entity.action = entry.action();
        entity.targetId = entry.targetId();
        entity.at = entry.at();

        return entity;
    }
}
