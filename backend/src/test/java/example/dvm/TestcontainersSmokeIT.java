package example.dvm;

import java.sql.SQLException;
import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TestcontainersSmokeIT {
    @Test
    @Timeout(5)
    void deadlineInterruptsBlockedOperation() throws InterruptedException {
        var stopped = new CountDownLatch(1);
        assertThatThrownBy(() -> DisposablePostgres.bounded(Duration.ofSeconds(1), () -> {
            try {
                new CountDownLatch(1).await();
                return null;
            } finally {
                stopped.countDown();
            }
        })).isInstanceOf(TimeoutException.class);
        assertThat(stopped.await(2, TimeUnit.SECONDS)).isTrue();
    }

    @Test
    @Timeout(180)
    void connectsOnlyToDisposablePostgres() throws Exception {
        try (var database = new DisposablePostgres()) {
            DisposablePostgres.bounded(Duration.ofSeconds(30), () -> {
                verify(database);
                return null;
            });
        }
    }

    private void verify(DisposablePostgres database) {
        assertThatThrownBy(() -> database.connect("dvm_app", UUID.randomUUID().toString()))
                .isInstanceOfSatisfying(SQLException.class, ex -> assertThat(ex.getSQLState()).isEqualTo("28P01"));
        try (var context = database.start(new SpringApplicationBuilder(DvmApplication.class)
                .web(WebApplicationType.NONE))) {
            var jdbc = context.getBean(JdbcTemplate.class);
            assertThat(jdbc.queryForObject("SELECT 1", Integer.class)).isEqualTo(1);
            assertThat(jdbc.queryForObject("""
                    SELECT current_database() = 'dvm_os_dev' AND current_user = 'dvm_app'
                      AND current_schema() = 'dvm' AND current_setting('server_version_num') = '170012'
                      AND pg_get_userbyid(nspowner) = 'dvm_provisioner'
                      AND NOT has_table_privilege('dvm.flyway_schema_history',
                          'SELECT,INSERT,UPDATE,DELETE,TRUNCATE,REFERENCES,TRIGGER,MAINTAIN')
                      AND NOT EXISTS (SELECT FROM pg_database d, LATERAL aclexplode(d.datacl) a
                          WHERE d.datname = current_database() AND a.grantee = 0)
                    FROM pg_namespace WHERE nspname = 'dvm'
                    """, Boolean.class)).isTrue();
            assertThat(jdbc.queryForObject("""
                    SELECT count(*) = 2 AND bool_and(rolcanlogin
                      AND NOT (rolsuper OR rolcreatedb OR rolcreaterole OR rolreplication OR rolbypassrls)
                      AND NOT EXISTS (SELECT FROM pg_auth_members WHERE member = r.oid)
                      AND has_database_privilege(oid, current_database(), 'CONNECT')
                      AND NOT has_database_privilege(oid, current_database(), 'CREATE,TEMP')
                      AND NOT has_database_privilege(oid, 'postgres', 'CONNECT')
                      AND NOT has_database_privilege(oid, 'template1', 'CONNECT')
                      AND has_schema_privilege(oid, 'dvm', 'USAGE')
                      AND has_schema_privilege(oid, 'dvm', 'CREATE') = (rolname = 'dvm_migrator')
                      AND NOT EXISTS (SELECT FROM pg_namespace n WHERE nspname <> 'dvm'
                          AND has_schema_privilege(r.oid, n.oid, 'CREATE')))
                    FROM pg_roles r WHERE rolname IN ('dvm_app', 'dvm_migrator')
                    """, Boolean.class)).isTrue();
        }
    }
}
