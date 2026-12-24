package tn.eniso.computehive.modules.diagnostics.dal.jpa;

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
@ComponentScan(basePackageClasses = DiagnosticsJpaConfiguration.class)
@EntityScan(basePackageClasses = JpaDiagnosis.class)
@EnableJpaRepositories(basePackageClasses = SpringDataDiagnosisRepository.class)
public class DiagnosticsJpaConfiguration {

    static final String MODULE = "diagnostics";
    static final String FLYWAY_BEAN = "diagnosticsFlyway";

    @Bean(name = FLYWAY_BEAN, initMethod = "migrate")
    Flyway diagnosticsFlyway(DataSource dataSource) {
        return ModuleMigrations.flyway(dataSource, MODULE);
    }

    @Bean
    static EntityManagerFactoryDependsOnPostProcessor diagnosticsMigrationsBeforeJpa() {
        return ModuleMigrations.beforeJpa(FLYWAY_BEAN);
    }
}
