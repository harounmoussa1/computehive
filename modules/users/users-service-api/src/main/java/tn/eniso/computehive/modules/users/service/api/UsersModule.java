
package tn.eniso.computehive.modules.users.service.api;

import tn.eniso.computehive.modules.users.infra.*;

import java.util.List;
import java.util.Optional;

public interface UsersModule {

    UserInfo register(String email, String name, String password);

    Optional<UserInfo> authenticate(String email, String password);

    Optional<UserInfo> findById(String id);

    List<UserInfo> findAll(UserStatus status);

    UserInfo changeStatus(
        String userId,
        AccountAction action,
        String adminId
    );

    UserInfo setDiagnostics(
        String userId,
        boolean allowed,
        String adminId
    );

    void createFirstAdmin(String email, String password);
}
