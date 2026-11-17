package mss.json;

import java.math.BigInteger;
import java.util.Collection;
import java.util.Map;
import java.util.Objects;

/**
 * Écriture JSON indentée. Accepte des {@link Map} (objets), des {@link Collection} (tableaux),
 * des {@link String}, des nombres entiers, des {@link Boolean} et {@code null}. Un tableau de
 * valeurs simples, comme une ligne de matrice, tient sur une seule ligne.
 */
public final class JsonWriter {

    private static final String INDENT = "  ";

    private JsonWriter() {
    }

    /**
     * Écrit une valeur JSON.
     *
     * @param value valeur à écrire
     * @param eol   séparateur de lignes, non nul
     * @return le texte JSON, terminé par un séparateur de lignes
     */
    public static String write(Object value, String eol) {
        Objects.requireNonNull(eol, "eol");
        StringBuilder out = new StringBuilder();
        append(out, value, 0, eol);
        return out.append(eol).toString();
    }

    private static void append(StringBuilder out, Object value, int level, String eol) {
        if (value instanceof Map<?, ?> map) {
            appendObject(out, map, level, eol);
        } else if (value instanceof Collection<?> collection) {
            appendArray(out, collection, level, eol);
        } else if (value instanceof String text) {
            appendString(out, text);
        } else if (value == null || value instanceof Boolean || value instanceof Integer
                || value instanceof Long || value instanceof BigInteger) {
            out.append(value);
        } else {
            throw new IllegalArgumentException(
                    "Type JSON non pris en charge : " + value.getClass());
        }
    }

    private static void appendObject(StringBuilder out, Map<?, ?> map, int level, String eol) {
        if (map.isEmpty()) {
            out.append("{}");
            return;
        }
        out.append('{').append(eol);
        int remaining = map.size();
        for (Map.Entry<?, ?> entry : map.entrySet()) {
            out.append(INDENT.repeat(level + 1));
            appendString(out, String.valueOf(entry.getKey()));
            out.append(": ");
            append(out, entry.getValue(), level + 1, eol);
            out.append(--remaining > 0 ? "," : "").append(eol);
        }
        out.append(INDENT.repeat(level)).append('}');
    }

    private static void appendArray(StringBuilder out, Collection<?> collection, int level,
                                    String eol) {
        boolean flat = collection.stream()
                .noneMatch(item -> item instanceof Map || item instanceof Collection);
        if (flat) {
            out.append('[');
            boolean first = true;
            for (Object item : collection) {
                out.append(first ? "" : ", ");
                append(out, item, level + 1, eol);
                first = false;
            }
            out.append(']');
            return;
        }
        out.append('[').append(eol);
        int remaining = collection.size();
        for (Object item : collection) {
            out.append(INDENT.repeat(level + 1));
            append(out, item, level + 1, eol);
            out.append(--remaining > 0 ? "," : "").append(eol);
        }
        out.append(INDENT.repeat(level)).append(']');
    }

    private static void appendString(StringBuilder out, String text) {
        out.append('"');
        for (char c : text.toCharArray()) {
            switch (c) {
                case '"' -> out.append("\\\"");
                case '\\' -> out.append("\\\\");
                case '\n' -> out.append("\\n");
                case '\r' -> out.append("\\r");
                case '\t' -> out.append("\\t");
                default -> out.append(c < ' ' ? String.format("\\u%04x", (int) c) : c);
            }
        }
        out.append('"');
    }
}
