package tn.eniso.computehive.modules.users.ws.rest;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import tn.eniso.computehive.modules.users.infra.AccountAction;
import tn.eniso.computehive.modules.users.infra.UserStatus;
import tn.eniso.computehive.modules.users.service.api.UsersModule;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUsersController {

    private final UsersModule users;

    public AdminUsersController(UsersModule users) {
        this.users = users;
    }

    public record StatusRequest(String action) {}

    public record DiagnosticsRequest(boolean allowed) {}

    @GetMapping
    public ResponseEntity<?> list(
        @RequestParam(required = false) UserStatus status
    ) {
        return ResponseEntity.ok(users.findAll(status));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<?> find(
        @PathVariable String userId
    ) {
        return users.findById(userId)
            .<ResponseEntity<?>>map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PatchMapping("/{userId}/status")
    public ResponseEntity<?> changeStatus(
        @PathVariable String userId,
        @RequestBody StatusRequest request,
        Authentication authentication
    ) {
        if (request == null || request.action() == null) {
            return ResponseEntity.badRequest().body(
                Map.of("error", "Action obligatoire")
            );
        }

        final AccountAction action;

        try {
            action = AccountAction.valueOf(
                request.action().strip().toUpperCase()
            );
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest().body(
                Map.of(
                    "error",
                    "Action invalide. Valeurs possibles : APPROVE, REJECT, BLOCK, UNBLOCK"
                )
            );
        }

        return ResponseEntity.ok(
            users.changeStatus(
                userId,
                action,
                authentication.getName()
            )
        );
    }

    @PatchMapping("/{userId}/diagnostics")
    public ResponseEntity<?> setDiagnostics(
        @PathVariable String userId,
        @RequestBody DiagnosticsRequest request,
        Authentication authentication
    ) {
        if (request == null) {
            return ResponseEntity.badRequest().body(
                Map.of("error", "Données invalides")
            );
        }

        return ResponseEntity.ok(
            users.setDiagnostics(
                userId,
                request.allowed(),
                authentication.getName()
            )
        );
    }
}
