package example.dvm;

import java.net.InetAddress;
import java.net.ServerSocket;
import java.time.Duration;
import javax.sql.DataSource;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertTimeout;

class DatabaseTests {
    private ConfigurableApplicationContext start(String... args) {
        return new SpringApplicationBuilder(DvmApplication.class)
                .web(WebApplicationType.NONE).run(args);
    }

    @Test
    void db08DefaultNeedsNoDatabase() {
        try (var context = start()) {
            assertThat(context.getEnvironment().getDefaultProfiles()).containsExactly("nodb");
            assertThat(context.getBeansOfType(DataSource.class)).isEmpty();
        }
    }

    @Test
    @EnabledIfEnvironmentVariable(named = "DVM_TEST_POSTGRES", matches = "true")
    void db02AuthenticatedConnection() {
        try (var context = start("--spring.profiles.active=local")) {
            var jdbc = new JdbcTemplate(context.getBean(DataSource.class));
            assertThat(jdbc.queryForObject("SELECT 1", Integer.class)).isEqualTo(1);
            assertThat(jdbc.queryForObject("SELECT current_database() || '/' || current_user", String.class))
                    .isEqualTo("dvm_os_dev/dvm_app");
        }
    }

    @Test
    @EnabledIfEnvironmentVariable(named = "DVM_TEST_POSTGRES", matches = "true")
    void db07RestrictedApplicationRole() {
        try (var context = start("--spring.profiles.active=local")) {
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
        }
    }

    @Test
    void db09UnavailableDatabaseStopsStartup() throws Exception {
        // Reserve an isolated loopback port without accepting PostgreSQL connections.
        try (var socket = new ServerSocket(0, 1, InetAddress.getByName("127.0.0.1"))) {
            String url = "jdbc:postgresql://127.0.0.1:" + socket.getLocalPort() + "/dvm_os_dev";
            assertTimeout(Duration.ofSeconds(15), () ->
                assertThatThrownBy(() -> start("--spring.profiles.active=local", "--DVM_DB_URL=" + url,
                        "--DVM_DB_USERNAME=dvm_app", "--DVM_DB_PASSWORD=" + java.util.UUID.randomUUID()))
                    .hasRootCauseMessage("Local database verification failed"));
        }
    }
}
