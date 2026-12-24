
package tn.eniso.computehive.modules.users.dal.jpa;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.eniso.computehive.modules.users.infra.UserRole;
import tn.eniso.computehive.modules.users.infra.UserStatus;

import java.util.List;
import java.util.Optional;

interface SpringDataUserRepository
    extends JpaRepository<JpaUser, String> {

    Optional<JpaUser> findByEmail(String email);

    List<JpaUser> findByStatus(UserStatus status, Sort sort);

    boolean existsByRole(UserRole role);
}
