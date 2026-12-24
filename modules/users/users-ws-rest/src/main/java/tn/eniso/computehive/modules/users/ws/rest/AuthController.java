package tn.eniso.computehive.modules.users.ws.rest;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

import tn.eniso.computehive.modules.users.infra.UserInfo;
import tn.eniso.computehive.modules.users.service.api.UsersModule;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UsersModule users;
    private final LoginThrottle throttle;

    public AuthController(
        UsersModule users,
        LoginThrottle throttle
    ) {
        this.users = users;
        this.throttle = throttle;
    }

    public record SignupRequest(
        String email,
        String name,
        String password
    ) {}

    public record LoginRequest(
        String email,
        String password
    ) {}

    @GetMapping("/csrf")
    public Map<String, String> csrf(CsrfToken token) {
        return Map.of(
            "headerName", token.getHeaderName(),
            "parameterName", token.getParameterName(),
            "token", token.getToken()
        );
    }

    @PostMapping("/signup")
    public ResponseEntity<?> signup(
        @RequestBody SignupRequest request
    ) {
        if (request == null
            || blank(request.email())
            || blank(request.name())
            || request.password() == null) {

            return ResponseEntity.badRequest().body(
                Map.of("error", "Données d'inscription invalides")
            );
        }

        UserInfo created = users.register(
            request.email(),
            request.name(),
            request.password()
        );

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(Map.of(
                "message",
                "Inscription effectuée. Votre compte doit être approuvé.",
                "user",
                created
            ));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(
        @RequestBody LoginRequest request,
        HttpServletRequest httpRequest
    ) {
        if (request == null
            || blank(request.email())
            || request.password() == null) {

            return ResponseEntity.badRequest().body(
                Map.of("error", "Identifiants invalides")
            );
        }

        String throttleKey = throttleKey(
            httpRequest,
            request.email()
        );

        if (throttle.isBlocked(throttleKey)) {
            return ResponseEntity
                .status(HttpStatus.TOO_MANY_REQUESTS)
                .body(Map.of(
                    "error",
                    "Trop de tentatives. Réessayez plus tard."
                ));
        }

        Optional<UserInfo> authenticated =
            users.authenticate(
                request.email(),
                request.password()
            );

        if (authenticated.isEmpty()) {
            throttle.recordFailure(throttleKey);

            return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(Map.of(
                    "error",
                    "Identifiants incorrects ou compte non actif"
                ));
        }

        UserInfo user = authenticated.get();

        throttle.recordSuccess(throttleKey);

        HttpSession oldSession = httpRequest.getSession(false);

        if (oldSession != null) {
            oldSession.invalidate();
        }

        HttpSession session = httpRequest.getSession(true);

        session.setAttribute(
            SessionAuthenticationFilter.USER_ID_ATTRIBUTE,
            user.id()
        );

        session.setMaxInactiveInterval(30 * 60);

        return ResponseEntity.ok(Map.of(
            "message", "Connexion réussie",
            "user", user
        ));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(
        HttpServletRequest request
    ) {
        HttpSession session = request.getSession(false);

        if (session != null) {
            session.invalidate();
        }

        return ResponseEntity.ok(
            Map.of("message", "Déconnexion réussie")
        );
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(Authentication authentication) {
        if (authentication == null
            || !authentication.isAuthenticated()) {
            return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "Non authentifié"));
        }

        String userId = authentication.getName();

        return users.findById(userId)
            .<ResponseEntity<?>>map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "Utilisateur introuvable")));
    }

    private static boolean blank(String value) {
        return value == null || value.isBlank();
    }

    private static String throttleKey(
        HttpServletRequest request,
        String email
    ) {
        String ip = request.getRemoteAddr();

        String normalizedEmail = email
            .strip()
            .toLowerCase(java.util.Locale.ROOT);

        return ip + ":" + normalizedEmail;
    }
}
