package tn.eniso.computehive.modules.users.dal.jpa;

import org.springframework.boot.SpringBootConfiguration;
import org.springframework.context.annotation.Import;

@SpringBootConfiguration
@Import(UsersJpaConfiguration.class)
class UsersJpaTestApplication {
}
