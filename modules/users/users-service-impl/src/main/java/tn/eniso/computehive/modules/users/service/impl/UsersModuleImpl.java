
package tn.eniso.computehive.modules.users.service.impl;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import tn.eniso.computehive.core.infra.exception.*;
import tn.eniso.computehive.core.infra.util.Checks;
import tn.eniso.computehive.modules.users.infra.*;
import tn.eniso.computehive.modules.users.service.api.UsersModule;
import tn.eniso.computehive.modules.users.service.impl.entity.UserCrudService;

import java.nio.charset.StandardCharsets;
import java.util.*;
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
        return UserInfo.of(
            create(email, name, password,
                UserRole.MEMBER,
                UserStatus.PENDING)
        );
    }

    @Override
    public void createFirstAdmin(String email, String password) {
        if (!crud.hasAdmin()) {
            create(
                email,
                "Administrateur",
                password,
                UserRole.ADMIN,
                UserStatus.ACTIVE
            );
        }
    }

    private User create(
        String email,
        String name,
        String password,
        UserRole role,
        UserStatus status
    ) {
        String mail = normalize(email);

        Checks.require(
            mail.length() <= 254 && EMAIL.matcher(mail).matches(),
            "Adresse e-mail invalide"
        );

        Checks.requireNonBlank(name, "name");

        Checks.require(
            name.length() <= 100,
            "Nom trop long"
        );

        Checks.require(
            password != null
                && password.length() >= 12
                && password.getBytes(StandardCharsets.UTF_8).length <= 72,
            "Mot de passe : 12 caractères minimum, 72 octets maximum"
        );

        if (crud.findByEmail(mail).isPresent()) {
            throw new ConflictException(
                "Un compte existe déjà avec cette adresse"
            );
        }

        return crud.create(
            User.create(
                mail,
                name.strip(),
                encoder.encode(password),
                role,
                status
            )
        );
    }

    @Override
    public Optional<UserInfo> authenticate(
        String email,
        String password
    ) {
        Optional<User> user = crud.findByEmail(normalize(email));

        String hash = user
            .map(User::passwordHash)
            .orElse(dummyHash);

        boolean valid = password != null
            && encoder.matches(password, hash);

        return user
            .filter(u -> valid)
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
        User user = member(userId);

        return UserInfo.of(
            crud.update(
                user,
                user.apply(action, adminId),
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
        User user = member(userId);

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
            "Un compte admin ne se modifie pas ici"
        );

        return user;
    }

    private static String normalize(String email) {
        return email == null
            ? ""
            : email.strip().toLowerCase(Locale.ROOT);
    }
}
