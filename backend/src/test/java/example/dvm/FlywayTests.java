package example.dvm;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;

import javax.sql.DataSource;

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FlywayTests {
    private SpringApplicationBuilder application() {
        return new SpringApplicationBuilder(DvmApplication.class).web(WebApplicationType.NONE);
    }

    @Test
    void nodbHasNoMigrationInfrastructure() {
        try (var context = application().profiles("nodb").run()) {
            assertThat(context.getBeansOfType(Flyway.class)).isEmpty();
            assertThat(context.getBeansOfType(DataSource.class)).isEmpty();
        }
    }

    @Test
    @EnabledIfEnvironmentVariable(named = "DVM_TEST_POSTGRES", matches = "true")
    void db04ValidatesChecksumsAndProtectsHistory() {
        try (var context = application().profiles("local").run()) {
            var flyway = context.getBean(Flyway.class);
            flyway.validate();
            assertThat(flyway.info().pending()).isEmpty();
            var jdbc = new JdbcTemplate(context.getBean(DataSource.class));
            assertThat(jdbc.queryForObject("""
                    SELECT current_user = 'dvm_app'
                      AND NOT has_schema_privilege('dvm', 'CREATE')
                      AND NOT has_table_privilege(c.oid,
                          'SELECT,INSERT,UPDATE,DELETE,TRUNCATE,REFERENCES,TRIGGER,MAINTAIN')
                      AND relowner = 'dvm_migrator'::regrole
                    FROM pg_class c WHERE oid = 'dvm.flyway_schema_history'::regclass
                    """, Boolean.class)).isTrue();
        }
    }

    @Test
    @EnabledIfEnvironmentVariable(named = "DVM_TEST_POSTGRES", matches = "true")
    void db03FirstRunAndRepeat(@TempDir Path altered) throws Exception {
        try (var database = new DisposablePostgres();
             var context = database.start(application())) {
            var flyway = context.getBean(Flyway.class);
            var initial = flyway.info().applied();
            assertThat(initial).isNotEmpty();
            assertThat(initial[0].getScript()).isEqualTo("V001__initialize_schema.sql");
            assertThat(initial[0].getChecksum()).isNotNull();
            assertThat(initial[0].getInstalledBy()).isEqualTo("dvm_migrator");
            assertThat(flyway.migrate().migrationsExecuted).isZero();
            assertThat(flyway.info().applied()).hasSize(initial.length);
            flyway.validate();

            // Validate a divergent copy without editing the applied script or its history.
            Files.writeString(altered.resolve(initial[0].getScript()), "SELECT 1;");
            var mismatch = Flyway.configure().configuration(flyway.getConfiguration())
                    .locations("filesystem:" + altered).load().validateWithResult();
            assertThat(mismatch.validationSuccessful).isFalse();
            assertThat(mismatch.invalidMigrations).anyMatch(migration ->
                    migration.errorDetails.errorCode.toString().equals("CHECKSUM_MISMATCH"));

            try (var connection = context.getBean(DataSource.class).getConnection();
                 var statement = connection.createStatement()) {
                assertThatThrownBy(() -> statement.execute("CREATE TABLE dvm.denied_probe (id integer)"))
                        .isInstanceOfSatisfying(SQLException.class, error ->
                                assertThat(error.getSQLState()).isEqualTo("42501"));
            }
        }
    }

    @Test
    @EnabledIfEnvironmentVariable(named = "DVM_TEST_POSTGRES", matches = "true")
    void invalidMigrationStopsLocalStartup() throws Exception {
        try (var database = new DisposablePostgres()) {
            var builder = application().initializers(context ->
                    context.getBeanFactory().registerSingleton("invalidMigration", new V999999__Invalid()));
            assertThatThrownBy(() -> database.start(builder))
                    .hasRootCauseInstanceOf(SQLException.class)
                    .hasStackTraceContaining("isolated_migration_failure");
        }
    }

    static class V999999__Invalid extends BaseJavaMigration {
        @Override
        public void migrate(Context context) throws SQLException {
            try (var statement = context.getConnection().createStatement()) {
                statement.execute("SELECT isolated_migration_failure()");
            }
        }
    }
}
