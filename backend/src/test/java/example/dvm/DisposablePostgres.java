package example.dvm;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.Duration;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import org.postgresql.PGConnection;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.MapPropertySource;
import org.testcontainers.postgresql.PostgreSQLContainer;

final class DisposablePostgres implements AutoCloseable {
    private static final String IMAGE =
            "postgres@sha256:d37cf83f425854e3332fe14def56d7f1562ee512fe7b7888b9754e3b62d32a85";
    private static final Duration START = Duration.ofSeconds(90);
    private static final Duration STOP = Duration.ofSeconds(30);
    private final String app = UUID.randomUUID().toString();
    private final String migrator = UUID.randomUUID().toString();
    private final PostgreSQLContainer postgres = new PostgreSQLContainer(IMAGE)
            .withDatabaseName("dvm_os_dev")
            .withUsername("dvm_provisioner")
            .withPassword(UUID.randomUUID().toString())
            .withTmpFs(Map.of("/var/lib/postgresql/data", "rw"))
            .withStartupTimeout(START);
    private final String url;

    DisposablePostgres() throws Exception {
        try {
            url = bounded(START, () -> {
                postgres.start();
                var info = postgres.getContainerInfo();
                var bindings = info.getNetworkSettings().getPorts().getBindings();
                int port = postgres.getMappedPort(5432);
                if (Boolean.TRUE.equals(info.getHostConfig().getPrivileged())
                        || port <= 0 || port == 5432 || bindings.size() != 1
                        || bindings.values().stream().anyMatch(values -> values.length != 1
                            || !"127.0.0.1".equals(values[0].getHostIp()))) {
                    throw new IllegalStateException("Expected a private dynamic loopback port");
                }
                return "jdbc:postgresql://127.0.0.1:" + port + "/dvm_os_dev";
            });
            bounded(Duration.ofSeconds(30), () -> {
                provision();
                return null;
            });
        } catch (Exception failure) {
            try {
                close();
            } catch (Exception cleanup) {
                failure.addSuppressed(cleanup);
            }
            throw failure;
        }
    }

    private void provision() throws SQLException {
        try (var connection = connect(postgres.getUsername(), postgres.getPassword());
             var statement = connection.createStatement()) {
            connection.setAutoCommit(false);
            statement.execute("""
                    CREATE ROLE dvm_app LOGIN;
                    CREATE ROLE dvm_migrator LOGIN;
                    REVOKE CONNECT, TEMPORARY ON DATABASE dvm_os_dev FROM PUBLIC;
                    GRANT CONNECT ON DATABASE dvm_os_dev TO dvm_app, dvm_migrator;
                    REVOKE CONNECT ON DATABASE postgres, template1 FROM PUBLIC;
                    CREATE SCHEMA dvm;
                    GRANT USAGE ON SCHEMA dvm TO dvm_app;
                    GRANT USAGE, CREATE ON SCHEMA dvm TO dvm_migrator;
                    """);
            var pg = connection.unwrap(PGConnection.class);
            pg.alterUserPassword("dvm_app", app.toCharArray(), "scram-sha-256");
            pg.alterUserPassword("dvm_migrator", migrator.toCharArray(), "scram-sha-256");
            connection.commit();
        }
    }

    Connection connect(String user, String password) throws SQLException {
        return DriverManager.getConnection(url + "?connectTimeout=3&socketTimeout=5", user, password);
    }

    ConfigurableApplicationContext start(SpringApplicationBuilder builder) {
        var properties = new MapPropertySource("isolated", Map.of(
                "DVM_DB_URL", url,
                "DVM_DB_USERNAME", "dvm_app", "DVM_DB_PASSWORD", app,
                "DVM_MIGRATION_USERNAME", "dvm_migrator", "DVM_MIGRATION_PASSWORD", migrator));
        return builder.profiles("local").initializers(context ->
                context.getEnvironment().getPropertySources().addFirst(properties)).run();
    }

    static <T> T bounded(Duration limit, Callable<T> operation) throws Exception {
        var task = new FutureTask<>(operation);
        Thread.startVirtualThread(task);
        try {
            return task.get(limit.toMillis(), TimeUnit.MILLISECONDS);
        } catch (TimeoutException | InterruptedException failure) {
            task.cancel(true);
            throw failure;
        } catch (ExecutionException failure) {
            if (failure.getCause() instanceof Exception cause) {
                throw cause;
            }
            throw failure;
        }
    }

    @Override
    public void close() throws Exception {
        bounded(STOP, () -> {
            postgres.stop();
            return null;
        });
    }
}
