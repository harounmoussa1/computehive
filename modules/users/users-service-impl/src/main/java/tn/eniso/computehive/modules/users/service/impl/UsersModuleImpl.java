package tn.eniso.computehive.modules.users.service.impl;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import tn.eniso.computehive.core.infra.exception.ConflictException;
import tn.eniso.computehive.core.infra.exception.NotFoundException;
import tn.eniso.computehive.core.infra.util.Checks;
import tn.eniso.computehive.modules.users.infra.*;
import tn.eniso.computehive.modules.users.service.api.UsersModule;
import tn.eniso.computehive.modules.users.service.impl.entity.UserCrudService;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;

@Service
public class UsersModuleImpl implements UsersModule {

    private static final Pattern EMAIL = Pattern.compile(
        "[a-z0-9._%+-]+@[a-z0-9.-]+\\.[a-z]{2,}"
    );

    private final UserCrudService crud;
    private final PasswordEncoder encoder;
    private final String dummyHash;

    public UsersModuleImpl(
        UserCrudService crud,
        PasswordEncoder encoder
    ) {
        this.crud = crud;
        this.encoder = encoder;
        this.dummyHash = encoder.encode("compte-inexistant");
    }

    @Override
    public UserInfo register(
        String email,
        String name,
        String password
    ) {
        User user = create(
            email,
            name,
            password,
            UserRole.MEMBER,
            UserStatus.PENDING
        );

        return UserInfo.of(user);
    }

    @Override
    public void createFirstAdmin(String email, String password) {
        if (crud.hasAdmin()) {
            return;
        }

        create(
            email,
            "Administrateur",
            password,
            UserRole.ADMIN,
            UserStatus.ACTIVE
        );
    }

    private User create(
        String email,
        String name,
        String password,
        UserRole role,
        UserStatus status
    ) {
        String normalizedEmail = normalize(email);

        Checks.require(
            normalizedEmail.length() <= 254
                && EMAIL.matcher(normalizedEmail).matches(),
            "Adresse e-mail invalide"
        );

        Checks.requireNonBlank(name, "name");

        String normalizedName = name.strip();

        Checks.require(
            normalizedName.length() <= 100,
            "Nom trop long"
        );

        Checks.require(
            password != null
                && password.length() >= 12
                && password.getBytes(StandardCharsets.UTF_8).length <= 72,
            "Mot de passe : 12 caractères minimum et 72 octets maximum"
        );

        if (crud.findByEmail(normalizedEmail).isPresent()) {
            throw new ConflictException(
                "Un compte existe déjà avec cette adresse"
            );
        }

        String passwordHash = encoder.encode(password);

        User user = User.create(
            normalizedEmail,
            normalizedName,
            passwordHash,
            role,
            status
        );

        return crud.create(user);
    }

    @Override
    public Optional<UserInfo> authenticate(
        String email,
        String password
    ) {
        Optional<User> candidate =
            crud.findByEmail(normalize(email));

        String hash = candidate
            .map(User::passwordHash)
            .orElse(dummyHash);

        boolean passwordMatches =
            password != null && encoder.matches(password, hash);

        return candidate
            .filter(user -> passwordMatches)
            .filter(user -> user.status() == UserStatus.ACTIVE)
            .map(UserInfo::of);
    }

    @Override
    public Optional<UserInfo> findById(String id) {
        return crud.findById(id).map(UserInfo::of);
    }

    @Override
    public List<UserInfo> findAll(UserStatus status) {
        return crud.findByStatus(status)
            .stream()
            .map(UserInfo::of)
            .toList();
    }

    @Override
    public UserInfo changeStatus(
        String userId,
        AccountAction action,
        String adminId
    ) {
        Checks.requireNonBlank(userId, "userId");
        Checks.requireNonBlank(adminId, "adminId");

        if (action == null) {
            throw new IllegalArgumentException("Action obligatoire");
        }

        User user = member(userId);

        User updated = user.apply(action, adminId);

        return UserInfo.of(
            crud.update(
                user,
                updated,
                adminId,
                action.name()
            )
        );
    }

    @Override
    public UserInfo setDiagnostics(
        String userId,
        boolean allowed,
        String adminId
    ) {
        Checks.requireNonBlank(userId, "userId");
        Checks.requireNonBlank(adminId, "adminId");

        User user = member(userId);

        if (user.diagnosticsAllowed() == allowed) {
            return UserInfo.of(user);
        }

        String action = allowed
            ? "DIAGNOSTICS_ON"
            : "DIAGNOSTICS_OFF";

        return UserInfo.of(
            crud.update(
                user,
                user.withDiagnostics(allowed),
                adminId,
                action
            )
        );
    }

    private User member(String id) {
        User user = crud.findById(id)
            .orElseThrow(() -> new NotFoundException("User", id));

        Checks.require(
            user.role() != UserRole.ADMIN,
            "Un compte administrateur ne peut pas être modifié ici"
        );

        return user;
    }

    private static String normalize(String email) {
        return email == null
            ? ""
            : email.strip().toLowerCase(Locale.ROOT);
    }
}
