
package tn.eniso.computehive.modules.users.infra;

import java.time.Instant;

public record UserInfo(
    String id,
    String email,
    String name,
    UserRole role,
    UserStatus status,
    boolean diagnosticsAllowed,
    Instant createdAt
) {

    public static UserInfo of(User user) {
        return new UserInfo(
            user.id(),
            user.email(),
            user.name(),
            user.role(),
            user.status(),
            user.diagnosticsAllowed(),
            user.createdAt()
        );
    }
}
