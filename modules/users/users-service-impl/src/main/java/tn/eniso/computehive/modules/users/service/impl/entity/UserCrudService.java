
package tn.eniso.computehive.modules.users.service.impl.entity;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.eniso.computehive.core.service.api.interceptor.*;
import tn.eniso.computehive.modules.users.dal.api.*;
import tn.eniso.computehive.modules.users.infra.*;

import java.util.List;
import java.util.Optional;

@Service
public class UserCrudService {

    private final UserRepository users;
    private final AuditRepository audit;
    private final InterceptorDispatcher interceptors;

    public UserCrudService(
        UserRepository users,
        AuditRepository audit,
        InterceptorDispatcher interceptors
    ) {
        this.users = users;
        this.audit = audit;
        this.interceptors = interceptors;
    }

    @Transactional
    public User create(User user) {
        interceptors.dispatch(LifecyclePhase.BEFORE_ADD, user, null);

        User saved = users.save(user);

        audit.save(AuditEntry.of(
            saved.id(),
            "SIGNUP",
            saved.id()
        ));

        interceptors.dispatch(LifecyclePhase.AFTER_ADD, saved, null);

        return saved;
    }

    @Transactional
    public User update(
        User previous,
        User next,
        String actorId,
        String action
    ) {
        interceptors.dispatch(
            LifecyclePhase.BEFORE_UPDATE,
            next,
            previous
        );

        User saved = users.save(next);

        audit.save(AuditEntry.of(
            actorId,
            action,
            saved.id()
        ));

        interceptors.dispatch(
            LifecyclePhase.AFTER_UPDATE,
            saved,
            previous
        );

        return saved;
    }

    @Transactional(readOnly = true)
    public Optional<User> findById(String id) {
        return users.findById(id);
    }

    @Transactional(readOnly = true)
    public Optional<User> findByEmail(String email) {
        return users.findByEmail(email);
    }

    @Transactional(readOnly = true)
    public List<User> findByStatus(UserStatus status) {
        return status == null
            ? users.findAll()
            : users.findByStatus(status);
    }

    @Transactional(readOnly = true)
    public boolean hasAdmin() {
        return users.existsByRole(UserRole.ADMIN);
    }
}
