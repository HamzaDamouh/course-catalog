package fr.etu.catalog;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;

/**
 * Lecture des fichiers YAML du classpath.
 *
 * Jackson délègue l'analyse syntaxique du YAML à SnakeYAML : c'est par ici
 * qu'arrive la dépendance transitive org.yaml:snakeyaml.
 */
public final class YamlFiles {

    private static final ObjectMapper YAML = new ObjectMapper(new YAMLFactory())
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    private YamlFiles() {
    }

    public static <T> T read(String resource, Class<T> type) throws IOException {
        try (InputStream in = YamlFiles.class.getResourceAsStream(resource)) {
            if (in == null) {
                throw new FileNotFoundException("Ressource introuvable : " + resource);
            }
            return YAML.readValue(in, type);
        }
    }
}
