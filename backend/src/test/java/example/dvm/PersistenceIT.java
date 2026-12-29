package example.dvm;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.Duration;
import java.util.Map;
import java.util.UUID;

import javax.sql.DataSource;

import com.github.dockerjava.api.model.ExposedPort;
import com.github.dockerjava.api.model.PortBinding;
import com.github.dockerjava.api.model.Ports;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.MapPropertySource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** H03-DB-05: fresh, non-reused PostgreSQL per test. No shared database variables. */
class PersistenceIT {
    private static final DockerImageName IMAGE = DockerImageName.parse(
            "postgres@sha256:d37cf83f425854e3332fe14def56d7f1562ee512fe7b7888b9754e3b62d32a85")
            .asCompatibleSubstituteFor("postgres");

    private static final class Fixture implements AutoCloseable {
        private final PostgreSQLContainer postgres = new PostgreSQLContainer(IMAGE)
                .withDatabaseName("dvm_os_dev").withUsername("dvm_provisioner")
                .withPassword(UUID.randomUUID().toString())
                .withReuse(false).withTmpFs(Map.of("/var/lib/postgresql/data", "rw"))
                .withStartupTimeout(Duration.ofSeconds(90))
                .withCreateContainerCmdModifier(command -> command.getHostConfig().withPortBindings(
                        new PortBinding(Ports.Binding.bindIp("127.0.0.1"), new ExposedPort(5432))));
        private final String app = UUID.randomUUID().toString();
        private final String migrator = UUID.randomUUID().toString();

        Fixture() throws Exception {
            try {
                postgres.start();
                String host = postgres.getHost();
                if (!(host.equals("localhost") || host.equals("127.0.0.1")) ||
                        postgres.getMappedPort(5432) == 5432) {
                    throw new IllegalStateException("Expected a disposable local loopback PostgreSQL");
                }
                // UUID-only synthetic passwords; never use externally supplied credentials.
                try (var connection = DriverManager.getConnection(url(), postgres.getUsername(), postgres.getPassword());
                     var statement = connection.createStatement()) {
                    statement.execute("CREATE ROLE dvm_app LOGIN PASSWORD '" + app + "'");
                    statement.execute("CREATE ROLE dvm_migrator LOGIN PASSWORD '" + migrator + "'");
                    statement.execute("""
                            REVOKE TEMPORARY, CONNECT ON DATABASE dvm_os_dev FROM PUBLIC;
                            GRANT CONNECT ON DATABASE dvm_os_dev TO dvm_app, dvm_migrator;
                            CREATE SCHEMA dvm;
                            GRANT USAGE ON SCHEMA dvm TO dvm_app;
                            GRANT USAGE, CREATE ON SCHEMA dvm TO dvm_migrator;
                            """);
                }
            } catch (Exception failure) {
                postgres.close();
                throw failure;
            }
        }

        String url() {
            return "jdbc:postgresql://127.0.0.1:" + postgres.getMappedPort(5432) + "/dvm_os_dev";
        }

        ConfigurableApplicationContext start() {
            return start(new SpringApplicationBuilder(DvmApplication.class).web(WebApplicationType.NONE));
        }

        ConfigurableApplicationContext start(SpringApplicationBuilder builder) {
            var properties = new MapPropertySource("disposable-postgres", Map.of(
                    "DVM_DB_URL", url(), "DVM_DB_USERNAME", "dvm_app", "DVM_DB_PASSWORD", app,
                    "DVM_MIGRATION_USERNAME", "dvm_migrator", "DVM_MIGRATION_PASSWORD", migrator));
            return builder.profiles("local").initializers(context ->
                    context.getEnvironment().getPropertySources().addFirst(properties)).run();
        }

        void createSyntheticTable() throws SQLException {
            try (var connection = DriverManager.getConnection(url(), "dvm_migrator", migrator);
                 var statement = connection.createStatement()) {
                statement.execute("""
                        CREATE TABLE dvm.it_probe (id integer PRIMARY KEY, label text NOT NULL);
                        GRANT SELECT, INSERT ON dvm.it_probe TO dvm_app;
                        """);
            }
        }

        @Override
        public void close() {
            postgres.close();
        }
    }

    @Test
    void emptyDatabaseAppliesOriginalV001WithExpectedChecksum() throws Exception {
        try (var fixture = new Fixture(); var context = fixture.start()) {
            var flyway = context.getBean(Flyway.class);
            assertThat(flyway.info().applied()).hasSize(1);
            var migration = flyway.info().applied()[0];
            assertThat(migration.getScript()).isEqualTo("V001__initialize_schema.sql");
            assertThat(migration.getChecksum()).isEqualTo(-1716768693);
            assertThat(migration.getInstalledBy()).isEqualTo("dvm_migrator");
            assertThat(new JdbcTemplate(context.getBean(DataSource.class))
                    .queryForObject("SELECT current_database() || '/' || current_user", String.class))
                    .isEqualTo("dvm_os_dev/dvm_app");
        }
    }

    @Test
    void repeatStartupAndMigrationAreIdempotent() throws Exception {
        try (var fixture = new Fixture()) {
            try (var first = fixture.start()) {
                assertThat(first.getBean(Flyway.class).info().applied()).hasSize(1);
            }
            try (var second = fixture.start()) {
                var flyway = second.getBean(Flyway.class);
                assertThat(flyway.migrate().migrationsExecuted).isZero();
                flyway.validate();
                assertThat(flyway.info().applied()).hasSize(1);
                assertThat(flyway.info().pending()).isEmpty();
            }
        }
    }

    @Test
    void divergentCopyFailsChecksumValidation(@TempDir Path altered) throws Exception {
        try (var fixture = new Fixture(); var context = fixture.start()) {
            var flyway = context.getBean(Flyway.class);
            Files.writeString(altered.resolve("V001__initialize_schema.sql"), "SELECT 1;");
            var mismatch = Flyway.configure().configuration(flyway.getConfiguration())
                    .locations("filesystem:" + altered).load().validateWithResult();
            assertThat(mismatch.validationSuccessful).isFalse();
            assertThat(mismatch.invalidMigrations).anyMatch(m ->
                    m.errorDetails.errorCode.toString().equals("CHECKSUM_MISMATCH"));
            flyway.validate();
        }
    }

    @Test
    void restrictedApplicationRoleCannotCreateOrAlterHistory() throws Exception {
        try (var fixture = new Fixture(); var context = fixture.start()) {
            var jdbc = new JdbcTemplate(context.getBean(DataSource.class));
            assertThat(jdbc.queryForObject("""
                    SELECT rolcanlogin AND NOT (rolsuper OR rolcreatedb OR rolcreaterole OR rolreplication OR rolbypassrls)
                      AND has_database_privilege(current_database(), 'CONNECT')
                      AND NOT has_database_privilege(current_database(), 'CREATE,TEMP')
                      AND has_schema_privilege('dvm', 'USAGE')
                      AND NOT EXISTS (SELECT FROM pg_namespace WHERE has_schema_privilege(oid, 'CREATE'))
                      AND NOT EXISTS (SELECT FROM pg_auth_members WHERE member = r.oid)
                      AND NOT EXISTS (SELECT FROM pg_class WHERE relowner = r.oid)
                    FROM pg_roles r WHERE rolname = current_user
                    """, Boolean.class)).isTrue();
            assertThat(jdbc.queryForObject("""
                    SELECT NOT has_table_privilege(c.oid,
                          'SELECT,INSERT,UPDATE,DELETE,TRUNCATE,REFERENCES,TRIGGER,MAINTAIN')
                      AND relowner = 'dvm_migrator'::regrole
                    FROM pg_class c WHERE oid = 'dvm.flyway_schema_history'::regclass
                    """, Boolean.class)).isTrue();
            try (var connection = context.getBean(DataSource.class).getConnection();
                 var statement = connection.createStatement()) {
                assertThatThrownBy(() -> statement.execute("CREATE TABLE dvm.denied_probe (id integer)"))
                        .isInstanceOfSatisfying(SQLException.class,
                                error -> assertThat(error.getSQLState()).isEqualTo("42501"));
            }
        }
    }

    @Test
    void syntheticRecordPersistsAndTransactionRollsBack() throws Exception {
        try (var fixture = new Fixture(); var context = fixture.start()) {
            fixture.createSyntheticTable();
            var source = context.getBean(DataSource.class);
            var jdbc = new JdbcTemplate(source);
            var transaction = new TransactionTemplate(new DataSourceTransactionManager(source));
            transaction.executeWithoutResult(status ->
                    jdbc.update("INSERT INTO dvm.it_probe VALUES (?, ?)", 1, "ficticio"));
            assertThat(jdbc.queryForObject("SELECT label FROM dvm.it_probe WHERE id = 1", String.class))
                    .isEqualTo("ficticio");
            transaction.executeWithoutResult(status -> {
                jdbc.update("INSERT INTO dvm.it_probe VALUES (?, ?)", 2, "reverter");
                jdbc.update("INSERT INTO dvm.it_probe VALUES (?, ?)", 3, "reverter");
                status.setRollbackOnly();
            });
            assertThat(jdbc.queryForObject("SELECT count(*) FROM dvm.it_probe", Integer.class)).isEqualTo(1);
            assertThat(jdbc.queryForObject("SELECT count(*) FROM dvm.it_probe WHERE id IN (2,3)", Integer.class))
                    .isZero();
        }
    }

    @Test
    void uniqueConstraintRejectsSecondConcurrentInsert() throws Exception {
        try (var fixture = new Fixture(); var context = fixture.start()) {
            fixture.createSyntheticTable();
            var source = context.getBean(DataSource.class);
            try (var a = source.getConnection(); var b = source.getConnection();
                 var first = a.createStatement(); var second = b.createStatement();
                 var executor = java.util.concurrent.Executors.newSingleThreadExecutor()) {
                a.setAutoCommit(false);
                first.execute("INSERT INTO dvm.it_probe VALUES (1, 'ficticio')");
                var attempted = new java.util.concurrent.CountDownLatch(1);
                var conflicting = executor.submit(() -> {
                    attempted.countDown();
                    try {
                        second.execute("INSERT INTO dvm.it_probe VALUES (1, 'duplicado')");
                        return "unexpected-success";
                    } catch (SQLException error) {
                        return error.getSQLState();
                    }
                });
                try {
                    assertThat(attempted.await(5, java.util.concurrent.TimeUnit.SECONDS)).isTrue();
                    a.commit();
                    assertThat(conflicting.get(10, java.util.concurrent.TimeUnit.SECONDS)).isEqualTo("23505");
                } finally {
                    a.rollback();
                    conflicting.cancel(true);
                }
            }
            assertThat(new JdbcTemplate(source).queryForObject("SELECT count(*) FROM dvm.it_probe", Integer.class))
                    .isEqualTo(1);
        }
    }

    @Test
    void invalidMigrationStopsStartup() throws Exception {
        try (var fixture = new Fixture()) {
            var builder = new SpringApplicationBuilder(DvmApplication.class).web(WebApplicationType.NONE)
                    .initializers(context -> context.getBeanFactory()
                            .registerSingleton("invalidMigration", new V999999__Invalid()));
            assertThatThrownBy(() -> fixture.start(builder))
                    .hasRootCauseInstanceOf(SQLException.class)
                    .hasStackTraceContaining("isolated_migration_failure");
        }
    }

    static final class V999999__Invalid extends BaseJavaMigration {
        @Override
        public void migrate(Context context) throws SQLException {
            try (var statement = context.getConnection().createStatement()) {
                statement.execute("SELECT isolated_migration_failure()");
            }
        }
    }
}
