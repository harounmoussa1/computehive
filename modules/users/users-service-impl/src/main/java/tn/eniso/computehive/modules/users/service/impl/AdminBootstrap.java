
package tn.eniso.computehive.modules.users.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import tn.eniso.computehive.modules.users.service.api.UsersModule;

@Component
public class AdminBootstrap implements ApplicationRunner {

    private static final Logger log =
        LoggerFactory.getLogger(AdminBootstrap.class);

    private final UsersModule users;
    private final String email;
    private final String password;

    public AdminBootstrap(
        UsersModule users,
        @Value("${computehive.users.admin.email:}") String email,
        @Value("${computehive.users.admin.password:}") String password
    ) {
        this.users = users;
        this.email = email;
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (email.isBlank() || password.isBlank()) {
            log.warn("Aucun administrateur configuré.");
            return;
        }

        users.createFirstAdmin(email, password);
    }
}
