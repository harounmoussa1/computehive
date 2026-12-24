
package tn.eniso.computehive.modules.users.dal.jpa;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import tn.eniso.computehive.modules.users.dal.api.UserRepository;
import tn.eniso.computehive.modules.users.infra.*;

import java.util.List;
import java.util.Optional;

@Repository
class JpaUserRepository implements UserRepository {

    private static final Sort BY_DATE = Sort.by("createdAt");

    private final SpringDataUserRepository repository;

    JpaUserRepository(SpringDataUserRepository repository) {
        this.repository = repository;
    }

    @Override
    public User save(User user) {
        return repository.saveAndFlush(JpaUser.from(user)).toDomain();
    }

    @Override
    public Optional<User> findById(String id) {
        return repository.findById(id).map(JpaUser::toDomain);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return repository.findByEmail(email).map(JpaUser::toDomain);
    }

    @Override
    public List<User> findAll() {
        return repository.findAll(BY_DATE)
            .stream()
            .map(JpaUser::toDomain)
            .toList();
    }

    @Override
    public List<User> findByStatus(UserStatus status) {
        return repository.findByStatus(status, BY_DATE)
            .stream()
            .map(JpaUser::toDomain)
            .toList();
    }

    @Override
    public boolean existsByRole(UserRole role) {
        return repository.existsByRole(role);
    }
}
