package mss.json;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Lecteur JSON minimal (RFC 8259) pour les plans de test. Il produit des {@link Map} (objets,
 * dans l'ordre du fichier), des {@link List} (tableaux), des {@link String}, des
 * {@link BigInteger} (nombres entiers), des {@link BigDecimal} (autres nombres), des
 * {@link Boolean} et {@code null}. Une clé en double est refusée.
 */
public final class JsonParser {

    private static final int MAX_DEPTH = 100;
    private static final int HEX = 16;
    private static final int UNICODE_DIGITS = 4;

    private final String text;
    private int position;

    private JsonParser(String text) {
        this.text = text;
    }

    /**
     * Lit un document JSON complet.
     *
     * @param text texte JSON, non nul; un éventuel BOM initial est ignoré
     * @return la valeur racine
     * @throws JsonParseException si le texte n'est pas du JSON valide
     */
    public static Object parse(String text) throws JsonParseException {
        Objects.requireNonNull(text, "text");
        JsonParser parser = new JsonParser(text.startsWith("\uFEFF") ? text.substring(1) : text);
        parser.skipWhitespace();
        Object value = parser.readValue(0);
        parser.skipWhitespace();
        if (parser.position < parser.text.length()) {
            throw parser.error("contenu inattendu après la fin du document");
        }
        return value;
    }

    private Object readValue(int depth) throws JsonParseException {
        if (depth > MAX_DEPTH) {
            throw error("imbrication trop profonde");
        }
        if (position >= text.length()) {
            throw error("valeur attendue");
        }
        char current = text.charAt(position);
        return switch (current) {
            case '{' -> readObject(depth);
            case '[' -> readArray(depth);
            case '"' -> readString();
            case 't' -> readLiteral("true", Boolean.TRUE);
            case 'f' -> readLiteral("false", Boolean.FALSE);
            case 'n' -> readLiteral("null", null);
            default -> readNumber();
        };
    }

    private Map<String, Object> readObject(int depth) throws JsonParseException {
        Map<String, Object> object = new LinkedHashMap<>();
        position++;
        skipWhitespace();
        if (peek() == '}') {
            position++;
            return object;
        }
        while (true) {
            skipWhitespace();
            if (peek() != '"') {
                throw error("clé entre guillemets attendue");
            }
            String key = readString();
            skipWhitespace();
            expect(':');
            skipWhitespace();
            Object value = readValue(depth + 1);
            if (object.containsKey(key)) {
                throw error("clé en double : \"" + key + "\"");
            }
            object.put(key, value);
            skipWhitespace();
            if (consumeIf('}')) {
                return object;
            }
            expect(',');
        }
    }

    private List<Object> readArray(int depth) throws JsonParseException {
        List<Object> array = new ArrayList<>();
        position++;
        skipWhitespace();
        if (peek() == ']') {
            position++;
            return array;
        }
        while (true) {
            skipWhitespace();
            array.add(readValue(depth + 1));
            skipWhitespace();
            if (consumeIf(']')) {
                return array;
            }
            expect(',');
        }
    }

    private String readString() throws JsonParseException {
        StringBuilder result = new StringBuilder();
        position++;
        while (position < text.length()) {
            char c = text.charAt(position++);
            if (c == '"') {
                return result.toString();
            }
            if (c < ' ') {
                position--;
                throw error("caractère de contrôle dans une chaîne");
            }
            result.append(c == '\\' ? readEscape() : c);
        }
        throw error("chaîne non terminée");
    }

    private char readEscape() throws JsonParseException {
        if (position >= text.length()) {
            throw error("séquence d'échappement incomplète");
        }
        char c = text.charAt(position++);
        return switch (c) {
            case '"', '\\', '/' -> c;
            case 'b' -> '\b';
            case 'f' -> '\f';
            case 'n' -> '\n';
            case 'r' -> '\r';
            case 't' -> '\t';
            case 'u' -> readUnicode();
            default -> {
                position--;
                throw error("séquence d'échappement inconnue : \\" + c);
            }
        };
    }

    private char readUnicode() throws JsonParseException {
        if (position + UNICODE_DIGITS > text.length()) {
            throw error("séquence \\u incomplète");
        }
        try {
            char c = (char) Integer.parseInt(text.substring(position, position + UNICODE_DIGITS),
                    HEX);
            position += UNICODE_DIGITS;
            return c;
        } catch (NumberFormatException e) {
            throw error("séquence \\u invalide");
        }
    }

    private Object readLiteral(String literal, Object value) throws JsonParseException {
        if (!text.startsWith(literal, position)) {
            throw error("valeur inconnue");
        }
        position += literal.length();
        return value;
    }

    private Object readNumber() throws JsonParseException {
        int start = position;
        consumeIf('-');
        int digits = skipDigits();
        if (digits == 0) {
            position = start;
            throw error("valeur attendue");
        }
        if (digits > 1 && text.charAt(position - digits) == '0') {
            throw error("zéro initial interdit dans un nombre");
        }
        boolean integer = true;
        if (consumeIf('.')) {
            integer = false;
            requireDigits("chiffre attendu après le point décimal");
        }
        if (peek() == 'e' || peek() == 'E') {
            integer = false;
            position++;
            if (peek() == '+' || peek() == '-') {
                position++;
            }
            requireDigits("chiffre attendu dans l'exposant");
        }
        String number = text.substring(start, position);
        return integer ? new BigInteger(number) : new BigDecimal(number);
    }

    private void requireDigits(String message) throws JsonParseException {
        if (skipDigits() == 0) {
            throw error(message);
        }
    }

    private int skipDigits() {
        int start = position;
        while (position < text.length() && Character.isDigit(text.charAt(position))
                && text.charAt(position) < '\u0080') {
            position++;
        }
        return position - start;
    }

    private void skipWhitespace() {
        while (position < text.length() && " \t\r\n".indexOf(text.charAt(position)) >= 0) {
            position++;
        }
    }

    private char peek() {
        return position < text.length() ? text.charAt(position) : '\0';
    }

    private boolean consumeIf(char expected) {
        if (peek() == expected && position < text.length()) {
            position++;
            return true;
        }
        return false;
    }

    private void expect(char expected) throws JsonParseException {
        if (!consumeIf(expected)) {
            throw error("« " + expected + " » attendu");
        }
    }

    private JsonParseException error(String message) {
        int line = 1;
        int column = 1;
        for (int i = 0; i < Math.min(position, text.length()); i++) {
            if (text.charAt(i) == '\n') {
                line++;
                column = 1;
            } else {
                column++;
            }
        }
        return new JsonParseException(message + " (ligne " + line + ", colonne " + column + ")");
    }
}
