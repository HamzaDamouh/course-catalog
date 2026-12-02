package fr.etu.catalog;

import org.apache.commons.text.StringSubstitutor;

import java.util.Map;

/**
 * Construit le message d'accueil à partir d'un gabarit du type
 * "${name} : ${count} cours disponibles".
 *
 * Seul usage de commons-text dans tout le projet.
 */
public final class WelcomeMessage {

    private WelcomeMessage() {
    }

    public static String render(String template, Map<String, ?> values) {
        return new StringSubstitutor(values).replace(template);
    }
}
