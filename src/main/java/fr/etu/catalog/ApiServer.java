package fr.etu.catalog;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;

/**
 * API REST minimale construite sur le serveur HTTP du JDK
 * (aucun framework, pour garder un arbre de dépendances lisible).
 *
 *   GET /                    message d'accueil
 *   GET /api/courses         liste des cours
 *   GET /api/courses/{code}  un cours, ou 404
 */
public final class ApiServer {

    private static final Logger LOG = LogManager.getLogger(ApiServer.class);
    private static final ObjectMapper JSON = new ObjectMapper();
    private static final String COURSES = "/api/courses";

    private final HttpServer server;

    public ApiServer(int port, CatalogRepository repository, String welcome) throws IOException {
        server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext(COURSES, exchange -> handleCourses(exchange, repository));
        server.createContext("/", exchange -> handleRoot(exchange, welcome));
    }

    public void start() {
        server.start();
        LOG.info("API démarrée sur le port {}", port());
    }

    public void stop() {
        server.stop(0);
    }

    public int port() {
        return server.getAddress().getPort();
    }

    private static void handleRoot(HttpExchange exchange, String welcome) throws IOException {
        if (!isGet(exchange)) {
            return;
        }
        if (!"/".equals(exchange.getRequestURI().getPath())) {
            send(exchange, 404, Collections.singletonMap("error", "not found"));
            return;
        }
        send(exchange, 200, Collections.singletonMap("message", welcome));
    }

    private static void handleCourses(HttpExchange exchange, CatalogRepository repository) throws IOException {
        if (!isGet(exchange)) {
            return;
        }
        String path = exchange.getRequestURI().getPath();
        if (path.equals(COURSES) || path.equals(COURSES + "/")) {
            send(exchange, 200, repository.findAll());
            return;
        }
        String code = path.substring(COURSES.length() + 1);
        Optional<Course> course = repository.findByCode(code);
        if (course.isPresent()) {
            send(exchange, 200, course.get());
        } else {
            send(exchange, 404, Map.of("error", "cours inconnu", "code", code));
        }
    }

    private static boolean isGet(HttpExchange exchange) throws IOException {
        LOG.info("{} {}", exchange.getRequestMethod(), exchange.getRequestURI().getPath());
        if ("GET".equals(exchange.getRequestMethod())) {
            return true;
        }
        send(exchange, 405, Collections.singletonMap("error", "method not allowed"));
        return false;
    }

    private static void send(HttpExchange exchange, int status, Object body) throws IOException {
        byte[] bytes = JSON.writeValueAsBytes(body);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }
}
