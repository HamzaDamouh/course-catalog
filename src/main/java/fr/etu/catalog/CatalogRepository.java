package fr.etu.catalog;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Catalogue en mémoire, chargé depuis un fichier YAML.
 */
public final class CatalogRepository {

    private final List<Course> courses;

    public CatalogRepository(List<Course> courses) {
        this.courses = Collections.unmodifiableList(new ArrayList<>(courses));
    }

    public static CatalogRepository fromClasspath(String resource) throws IOException {
        CatalogFile file = YamlFiles.read(resource, CatalogFile.class);
        return new CatalogRepository(file.getCourses());
    }

    public List<Course> findAll() {
        return courses;
    }

    public Optional<Course> findByCode(String code) {
        return courses.stream()
                .filter(c -> c.getCode().equalsIgnoreCase(code))
                .findFirst();
    }

    public int size() {
        return courses.size();
    }

    /** Structure du fichier catalog.yml. */
    public static class CatalogFile {
        private List<Course> courses = new ArrayList<>();

        public List<Course> getCourses() {
            return courses;
        }

        public void setCourses(List<Course> courses) {
            this.courses = courses;
        }
    }
}
