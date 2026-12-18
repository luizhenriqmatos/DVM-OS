package example.dvm.shared.database;

import java.sql.SQLException;

import com.zaxxer.hikari.HikariDataSource;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.migration.JavaMigration;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;

@Configuration(proxyBeanMethods = false)
@Profile("local")
class LocalDatabase {
    @Bean
    HikariDataSource dataSource(Environment environment) {
        String url = environment.getRequiredProperty("DVM_DB_URL");
        String user = environment.getRequiredProperty("DVM_DB_USERNAME");
        String password = environment.getRequiredProperty("DVM_DB_PASSWORD");
        if (environment.acceptsProfiles(Profiles.of("nodb"))
                || !url.matches("jdbc:postgresql://127[.]0[.]0[.]1:[0-9]{1,5}/dvm_os_dev")
                || !"dvm_app".equals(user) || password.isBlank()) {
            throw new IllegalStateException("Invalid local database configuration");
        }

        var pool = new HikariDataSource();
        pool.setJdbcUrl(url);
        pool.setUsername(user);
        pool.setPassword(password);
        pool.setSchema("dvm");
        pool.setMaximumPoolSize(3);
        pool.setMinimumIdle(1);
        pool.setConnectionTimeout(4000);
        pool.setValidationTimeout(2000);
        pool.addDataSourceProperty("connectTimeout", "3");
        pool.addDataSourceProperty("socketTimeout", "5");
        try {
            verify(pool);
            return pool;
        } catch (SQLException | RuntimeException failure) {
            pool.close();
            throw new IllegalStateException("Local database verification failed");
        }
    }

    @Bean(initMethod = "migrate")
    Flyway flyway(HikariDataSource applicationPool, Environment environment,
                  ObjectProvider<JavaMigration> javaMigrations) {
        String user = environment.getRequiredProperty("DVM_MIGRATION_USERNAME");
        String password = environment.getRequiredProperty("DVM_MIGRATION_PASSWORD");
        if (!"dvm_migrator".equals(user) || password.isBlank()) {
            throw new IllegalStateException("Invalid migration credentials");
        }

        return Flyway.configure()
                .dataSource(applicationPool.getJdbcUrl(), user, password)
                .defaultSchema("dvm").schemas("dvm").table("flyway_schema_history")
                .locations("classpath:db/migration").failOnMissingLocations(true)
                .javaMigrations(javaMigrations.stream().toArray(JavaMigration[]::new))
                .validateMigrationNaming(true).validateOnMigrate(true)
                .ignoreMigrationPatterns(new String[0])
                .createSchemas(false).cleanDisabled(true)
                .baselineOnMigrate(false).outOfOrder(false)
                .load();
    }

    private static void verify(HikariDataSource pool) throws SQLException {
        try (var connection = pool.getConnection();
             var statement = connection.createStatement()) {
            statement.executeQuery("SELECT 1").close();
            try (var result = statement.executeQuery("""
                    SELECT current_database() = 'dvm_os_dev' AND current_user = 'dvm_app'
                       AND current_schema() = 'dvm'
                       AND NOT (rolsuper OR rolcreatedb OR rolcreaterole OR rolreplication OR rolbypassrls)
                    FROM pg_roles WHERE rolname = current_user
                    """)) {
                if (!result.next() || !result.getBoolean(1)) {
                    throw new SQLException("Invalid database identity or privileges");
                }
            }
        }
    }
}
