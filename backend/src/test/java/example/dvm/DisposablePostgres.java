package example.dvm;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;

import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.MapPropertySource;

final class DisposablePostgres implements AutoCloseable {
    private static final String IMAGE = "postgres@sha256:d37cf83f425854e3332fe14def56d7f1562ee512fe7b7888b9754e3b62d32a85";
    private final String id;
    private final String app = UUID.randomUUID().toString();
    private final String migrator = UUID.randomUUID().toString();

    DisposablePostgres() throws Exception {
        id = docker("", "run", "--rm", "--pull=never", "-d", "--tmpfs", "/var/lib/postgresql/data",
                "-p", "127.0.0.1::5432", "-e", "POSTGRES_DB=dvm_os_dev", IMAGE,
                "bash", "-ec", "export POSTGRES_PASSWORD=$(openssl rand -hex 32); exec docker-entrypoint.sh postgres");
        try {
            docker("", "exec", id, "bash", "-ec",
                    "for i in {1..60}; do pg_isready -q -h 127.0.0.1 -U postgres && exit 0; sleep 1; done; exit 1");
            docker(app + "\n" + app + "\n" + migrator + "\n" + migrator + "\n",
                    "exec", "-i", id, "psql", "-X", "-v", "ON_ERROR_STOP=1", "-U", "postgres", "-d", "dvm_os_dev",
                    "-c", """
                    CREATE ROLE dvm_app LOGIN;
                    CREATE ROLE dvm_migrator LOGIN;
                    REVOKE TEMPORARY ON DATABASE dvm_os_dev FROM PUBLIC;
                    CREATE SCHEMA dvm;
                    GRANT USAGE ON SCHEMA dvm TO dvm_app;
                    GRANT USAGE, CREATE ON SCHEMA dvm TO dvm_migrator;
                    """, "-c", "\\password dvm_app", "-c", "\\password dvm_migrator");
        } catch (Exception failure) {
            close();
            throw failure;
        }
    }

    ConfigurableApplicationContext start(SpringApplicationBuilder builder) throws Exception {
        String address = docker("", "port", id, "5432/tcp");
        if (!address.matches("127[.]0[.]0[.]1:[0-9]+") || address.endsWith(":5432")) {
            throw new IllegalStateException("Expected an isolated loopback port");
        }
        var properties = new MapPropertySource("isolated", Map.of(
                "DVM_DB_URL", "jdbc:postgresql://" + address + "/dvm_os_dev",
                "DVM_DB_USERNAME", "dvm_app", "DVM_DB_PASSWORD", app,
                "DVM_MIGRATION_USERNAME", "dvm_migrator", "DVM_MIGRATION_PASSWORD", migrator));
        return builder.profiles("local").initializers(context ->
                context.getEnvironment().getPropertySources().addFirst(properties)).run();
    }

    private static String docker(String input, String... arguments) throws Exception {
        var command = new ProcessBuilder("docker");
        command.command().addAll(java.util.List.of(arguments));
        command.environment().keySet().removeIf(key -> key.startsWith("DVM_"));
        var process = command.redirectError(ProcessBuilder.Redirect.INHERIT).start();
        try (var stdin = process.getOutputStream()) {
            stdin.write(input.getBytes(StandardCharsets.UTF_8));
        }
        String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        if (process.waitFor() != 0) {
            throw new IOException("Docker failed during " + arguments[0]);
        }
        return output.strip();
    }

    @Override
    public void close() throws Exception {
        docker("", "stop", id);
    }
}
