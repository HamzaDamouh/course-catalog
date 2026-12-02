package fr.etu.catalog;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Map;

/**
 * Point d'entrée : charge la configuration et le catalogue, puis démarre l'API.
 * La variable d'environnement PORT remplace le port configuré (utile en démo).
 */
public final class App {

    private static final Logger LOG = LogManager.getLogger(App.class);

    private App() {
    }

    public static void main(String[] args) throws Exception {
        AppConfig config = AppConfig.load("/application.yml");
        CatalogRepository repository = CatalogRepository.fromClasspath("/catalog.yml");

        String welcome = WelcomeMessage.render(config.getWelcome(),
                Map.of("name", config.getName(), "count", repository.size()));
        LOG.info(welcome);

        String envPort = System.getenv("PORT");
        int port = envPort != null ? Integer.parseInt(envPort) : config.getPort();

        ApiServer server = new ApiServer(port, repository, welcome);
        Runtime.getRuntime().addShutdownHook(new Thread(server::stop));
        server.start();
    }
}
