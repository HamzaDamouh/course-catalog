package fr.etu.catalog;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Test de bout en bout : démarre le serveur sur un port libre (0)
 * et interroge l'API comme le ferait un client.
 */
class ApiServerTest {

    private static ApiServer server;
    private static final HttpClient CLIENT = HttpClient.newHttpClient();

    @BeforeAll
    static void start() throws Exception {
        CatalogRepository repository = CatalogRepository.fromClasspath("/catalog.yml");
        server = new ApiServer(0, repository, "test");
        server.start();
    }

    @AfterAll
    static void stop() {
        server.stop();
    }

    private static HttpResponse<String> get(String path) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + server.port() + path)).build();
        return CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
    }

    @Test
    void listsCourses() throws Exception {
        HttpResponse<String> response = get("/api/courses");

        assertEquals(200, response.statusCode());
        assertTrue(response.headers().firstValue("Content-Type").orElse("").startsWith("application/json"));
        assertTrue(response.body().contains("\"code\":\"SEC701\""));
    }

    @Test
    void returnsOneCourse() throws Exception {
        HttpResponse<String> response = get("/api/courses/DEV703");

        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("Intégration et déploiement continus"));
    }

    @Test
    void unknownCourseIs404() throws Exception {
        assertEquals(404, get("/api/courses/XXX000").statusCode());
    }
}
