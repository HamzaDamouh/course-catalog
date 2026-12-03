package fr.etu.catalog;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Ce test traverse Jackson YAML puis SnakeYAML : c'est lui qui détecte
 * une combinaison de versions incompatible ou une exclusion abusive.
 */
class CatalogRepositoryTest {

    @Test
    void loadsCatalogFromYaml() throws Exception {
        CatalogRepository repository = CatalogRepository.fromClasspath("/catalog.yml");

        assertEquals(6, repository.size());
        assertTrue(repository.findByCode("SEC").isPresent());
        assertFalse(repository.findByCode("XXX000").isPresent());
    }

    @Test
    void loadsApplicationConfig() throws Exception {
        AppConfig config = AppConfig.load("/application.yml");

        assertEquals("course-catalog", config.getName());
        assertEquals(8080, config.getPort());
    }
}
