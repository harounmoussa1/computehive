
package tn.eniso.computehive.modules.users.dal.jpa;

import org.flywaydb.core.Flyway;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.autoconfigure.orm.jpa.EntityManagerFactoryDependsOnPostProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

import tn.eniso.computehive.core.dal.jpa.ModuleMigrations;

import javax.sql.DataSource;

@Configuration(proxyBeanMethods = false)
@ComponentScan(basePackageClasses = UsersJpaConfiguration.class)
@EntityScan(basePackageClasses = JpaUser.class)
@EnableJpaRepositories(basePackageClasses = SpringDataUserRepository.class)
public class UsersJpaConfiguration {

    static final String FLYWAY_BEAN = "usersFlyway";

    @Bean(name = FLYWAY_BEAN, initMethod = "migrate")
    Flyway usersFlyway(DataSource dataSource) {
        return ModuleMigrations.flyway(dataSource, "users");
    }

    @Bean
    static EntityManagerFactoryDependsOnPostProcessor usersMigrationsBeforeJpa() {
        return ModuleMigrations.beforeJpa(FLYWAY_BEAN);
    }
}
