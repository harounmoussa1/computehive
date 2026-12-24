
package tn.eniso.computehive.modules.users.infra;

import java.time.Instant;
import java.util.UUID;

public record AuditEntry(
    String id,
    String actorId,
    String action,
    String targetId,
    Instant at
) {

    public static AuditEntry of(
        String actorId,
        String action,
        String targetId
    ) {
        return new AuditEntry(
            UUID.randomUUID().toString(),
            actorId,
            action,
            targetId,
            Instant.now()
        );
    }
}
