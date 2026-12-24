
package tn.eniso.computehive.modules.users.dal.api;

import tn.eniso.computehive.modules.users.infra.User;
import tn.eniso.computehive.modules.users.infra.UserRole;
import tn.eniso.computehive.modules.users.infra.UserStatus;

import java.util.List;
import java.util.Optional;

public interface UserRepository {

    User save(User user);

    Optional<User> findById(String id);

    Optional<User> findByEmail(String email);

    List<User> findAll();

    List<User> findByStatus(UserStatus status);

    boolean existsByRole(UserRole role);
}
