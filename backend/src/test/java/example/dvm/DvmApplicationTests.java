package example.dvm;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import javax.sql.DataSource;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ConfigurableApplicationContext;
import tools.jackson.databind.json.JsonMapper;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class DvmApplicationTests {
    private static final HttpClient CLIENT = HttpClient.newHttpClient();
    private static final JsonMapper JSON = JsonMapper.builder().build();

    @Autowired
    ConfigurableApplicationContext context;

    @Value("${local.server.port}")
    int port;

    private HttpResponse<String> get(String path) throws IOException, InterruptedException {
        var request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + path))
                .timeout(Duration.ofSeconds(5)).GET().build();
        return CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
    }

    @Test
    void be01StartsOnLoopback() {
        assertThat(context.isActive()).isTrue();
        assertThat(port).isPositive();
        assertThat(context.getEnvironment().getProperty("server.address")).isEqualTo("127.0.0.1");
    }

    @Test
    void be02HealthIsAvailable() throws Exception {
        assertThat(get("/actuator/health").statusCode()).isEqualTo(200);
    }

    @Test
    void be03HealthOnlyReportsStatus() throws Exception {
        var response = get("/actuator/health");
        assertThat(response.headers().firstValue("Content-Type").orElseThrow())
                .matches("application/(vnd.spring-boot.actuator.v[0-9]+\\+)?json(;.*)?");
        assertThat(JSON.readTree(response.body())).isEqualTo(JSON.readTree("{\"status\":\"UP\"}"));
    }

    @Test
    void be04HasNoDataSource() {
        assertThat(context.getBeansOfType(DataSource.class)).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {"/ausente", "/actuator", "/actuator/env", "/actuator/configprops"})
    void be06ReturnsSafeProblemDetails(String path) throws Exception {
        var response = get(path + "?trace=true&message=true");
        assertThat(response.statusCode()).isEqualTo(404);
        assertThat(response.headers().firstValue("Content-Type").orElseThrow())
                .startsWith("application/problem+json");
        var problem = JSON.readTree(response.body());
        assertThat(problem).isEqualTo(JSON.readTree("""
                {"title":"Not Found","status":404}
                """));
    }
}
