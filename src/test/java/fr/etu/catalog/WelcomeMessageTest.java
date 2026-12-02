package fr.etu.catalog;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Fige le comportement attendu du gabarit, quelle que soit la bibliothèque
 * utilisée derrière (commons-text ou code maison après remédiation).
 */
class WelcomeMessageTest {

    @Test
    void replacesKnownVariables() {
        String out = WelcomeMessage.render("${name} : ${count} cours disponibles",
                Map.of("name", "course-catalog", "count", 6));
        assertEquals("course-catalog : 6 cours disponibles", out);
    }

    @Test
    void leavesUnknownVariablesUntouched() {
        String out = WelcomeMessage.render("Bonjour ${user}", Map.of("name", "x"));
        assertEquals("Bonjour ${user}", out);
    }

    @Test
    void doesNotEvaluateLookups() {
        // Avec un interpolateur commons-text, ${sys:...} serait résolu.
        // Ici, seules les valeurs fournies explicitement sont utilisées.
        String out = WelcomeMessage.render("${sys:user.home}", Map.of());
        assertEquals("${sys:user.home}", out);
    }
}
