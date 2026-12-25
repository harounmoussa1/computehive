package tn.eniso.computehive.modules.users.dal.jpa;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.jdbc.core.JdbcTemplate;

import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import jakarta.persistence.EntityManager;

import tn.eniso.computehive.modules.users.dal.api.AuditRepository;
import tn.eniso.computehive.modules.users.dal.api.UserRepository;

import tn.eniso.computehive.modules.users.infra.*;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=validate")
@AutoConfigureTestDatabase(
    replace = AutoConfigureTestDatabase.Replace.NONE
)
@Testcontainers(disabledWithoutDocker = true)
class JpaUserRepositoryIT {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> POSTGRES =
        new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private UserRepository users;

    @Autowired
    private AuditRepository audits;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private EntityManager entityManager;

    private User member(String email) {
        return User.create(
            email,
            "Test User",
            "$2a$10$abcdefghijklmnopqrstuv",
            UserRole.MEMBER,
            UserStatus.PENDING
        );
    }

    @Test
    void migrationsCreateTablesInUsersSchema() {
        Integer userTable = jdbc.queryForObject(
            """
            SELECT COUNT(*)
            FROM information_schema.tables
            WHERE table_schema = 'users'
              AND table_name = 'app_user'
            """,
            Integer.class
        );

        Integer auditTable = jdbc.queryForObject(
            """
            SELECT COUNT(*)
            FROM information_schema.tables
            WHERE table_schema = 'users'
              AND table_name = 'audit_log'
            """,
            Integer.class
        );

        assertThat(userTable).isEqualTo(1);
        assertThat(auditTable).isEqualTo(1);
    }

    @Test
    void savesAndReloadsUser() {
        User saved = users.save(member("test@example.com"));

        User loaded = users.findById(saved.id()).orElseThrow();

        assertThat(loaded.id()).isEqualTo(saved.id());
        assertThat(loaded.email()).isEqualTo("test@example.com");
        assertThat(loaded.name()).isEqualTo("Test User");
        assertThat(loaded.role()).isEqualTo(UserRole.MEMBER);
        assertThat(loaded.status()).isEqualTo(UserStatus.PENDING);
        assertThat(loaded.passwordHash()).isEqualTo(
            saved.passwordHash()
        );
        assertThat(loaded.version()).isNotNull();
    }

    @Test
    void findsUserByNormalizedEmail() {
        users.save(member("test@example.com"));

        assertThat(users.findByEmail("test@example.com"))
            .isPresent();

        assertThat(users.findByEmail("unknown@example.com"))
            .isEmpty();
    }

    @Test
    void findsUsersByStatus() {
        users.save(member("pending@example.com"));

        User active = member("active@example.com")
            .apply(AccountAction.APPROVE, "admin-id");

        users.save(active);

        assertThat(users.findByStatus(UserStatus.PENDING))
            .extracting(User::email)
            .containsExactly("pending@example.com");

        assertThat(users.findByStatus(UserStatus.ACTIVE))
            .extracting(User::email)
            .containsExactly("active@example.com");
    }

    @Test
    void checksAdminRole() {
        assertThat(users.existsByRole(UserRole.ADMIN)).isFalse();

        users.save(User.create(
            "admin@example.com",
            "Administrator",
            "$2a$10$abcdefghijklmnopqrstuv",
            UserRole.ADMIN,
            UserStatus.ACTIVE
        ));

        assertThat(users.existsByRole(UserRole.ADMIN)).isTrue();
    }

    @Test
    void savesAuditEntry() {
        User user = users.save(member("audit@example.com"));

        audits.save(AuditEntry.of(
            user.id(),
            "SIGNUP",
            user.id()
        ));

        // JdbcTemplate ne voit pas les écritures JPA encore en attente : on force le flush.
        entityManager.flush();

        Integer count = jdbc.queryForObject(
            """
            SELECT COUNT(*)
            FROM users.audit_log
            WHERE actor_id = ?
              AND target_id = ?
              AND action = 'SIGNUP'
            """,
            Integer.class,
            user.id(),
            user.id()
        );

        assertThat(count).isEqualTo(1);
    }
}
