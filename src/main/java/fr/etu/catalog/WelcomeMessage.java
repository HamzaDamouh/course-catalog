package fr.etu.catalog;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Construit le message d'accueil à partir d'un gabarit du type
 * "${name} : ${count} cours disponibles".
 *
 * Remplace commons-text (une seule utilisation dans le projet) par une
 * substitution simple : pas de valeurs par défaut (${x:-y}), pas d'échappement
 * ($${x}), pas de lookups (${sys:...}). Une variable inconnue reste inchangée.
 */
public final class WelcomeMessage {

    private static final Pattern VARIABLE = Pattern.compile("\\$\\{([A-Za-z0-9_.-]+)}");

    private WelcomeMessage() {
    }

    public static String render(String template, Map<String, ?> values) {
        Matcher matcher = VARIABLE.matcher(template);
        StringBuilder out = new StringBuilder();
        while (matcher.find()) {
            Object value = values.get(matcher.group(1));
            String replacement = value != null ? String.valueOf(value) : matcher.group();
            matcher.appendReplacement(out, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(out);
        return out.toString();
    }
}
