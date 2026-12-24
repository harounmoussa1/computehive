
package tn.eniso.computehive.modules.users.infra;

import tn.eniso.computehive.core.infra.exception.ConflictException;

import java.time.Instant;
import java.util.UUID;

public record User(
    String id,
    String email,
    String name,
    String passwordHash,
    UserRole role,
    UserStatus status,
    boolean diagnosticsAllowed,
    Instant createdAt,
    Instant decidedAt,
    String decidedBy,
    Long version
) {

    public static User create(
        String email,
        String name,
        String passwordHash,
        UserRole role,
        UserStatus status
    ) {
        return new User(
            UUID.randomUUID().toString(),
            email,
            name,
            passwordHash,
            role,
            status,
            false,
            Instant.now(),
            null,
            null,
            null
        );
    }

    public User apply(AccountAction action, String adminId) {
        if (status != action.from()) {
            throw new ConflictException(
                "Action " + action + " impossible sur un compte " + status
            );
        }

        return new User(
            id,
            email,
            name,
            passwordHash,
            role,
            action.to(),
            diagnosticsAllowed,
            createdAt,
            Instant.now(),
            adminId,
            version
        );
    }

    public User withDiagnostics(boolean allowed) {
        return new User(
            id,
            email,
            name,
            passwordHash,
            role,
            status,
            allowed,
            createdAt,
            decidedAt,
            decidedBy,
            version
        );
    }
}
