
package tn.eniso.computehive.modules.users.dal.jpa;

import jakarta.persistence.*;
import tn.eniso.computehive.modules.users.infra.*;

import java.time.Instant;

@Entity
@Table(schema = "users", name = "app_user")
class JpaUser {

    @Id
    private String id;

    @Column(nullable = false, unique = true, length = 254)
    private String email;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private UserRole role;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private UserStatus status;

    @Column(name = "diagnostics_allowed", nullable = false)
    private boolean diagnosticsAllowed;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "decided_at")
    private Instant decidedAt;

    @Column(name = "decided_by")
    private String decidedBy;

    @Version
    private Long version;

    protected JpaUser() {
    }

    static JpaUser from(User user) {
        JpaUser entity = new JpaUser();

        entity.id = user.id();
        entity.email = user.email();
        entity.name = user.name();
        entity.passwordHash = user.passwordHash();
        entity.role = user.role();
        entity.status = user.status();
        entity.diagnosticsAllowed = user.diagnosticsAllowed();
        entity.createdAt = user.createdAt();
        entity.decidedAt = user.decidedAt();
        entity.decidedBy = user.decidedBy();

        entity.version = user.version();

        return entity;
    }

    User toDomain() {
        return new User(
            id,
            email,
            name,
            passwordHash,
            role,
            status,
            diagnosticsAllowed,
            createdAt,
            decidedAt,
            decidedBy,
            version
        );
    }
}
