package fr.etu.catalog;

import java.io.IOException;

/**
 * Configuration lue dans application.yml.
 */
public class AppConfig {

    private String name = "course-catalog";
    private int port = 8080;
    private String welcome = "${name} : ${count} cours disponibles";

    public static AppConfig load(String resource) throws IOException {
        return YamlFiles.read(resource, AppConfig.class);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        this.port = port;
    }

    public String getWelcome() {
        return welcome;
    }

    public void setWelcome(String welcome) {
        this.welcome = welcome;
    }
}
