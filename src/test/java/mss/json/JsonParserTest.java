package mss.json;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

class JsonParserTest {

    @Test
    void parse_objetImbrique_retourneMapsEtListes() throws JsonParseException {
        Object value = JsonParser.parse("{\"a\": [1, -2, 3], \"b\": {\"c\": \"x\"}, \"d\": null,"
                + " \"e\": true}");

        Map<?, ?> map = (Map<?, ?>) value;
        assertEquals(List.of(BigInteger.ONE, BigInteger.valueOf(-2), BigInteger.valueOf(3)),
                map.get("a"));
        assertEquals("x", ((Map<?, ?>) map.get("b")).get("c"));
        assertTrue(map.containsKey("d"));
        assertEquals(Boolean.TRUE, map.get("e"));
    }

    @Test
    void parse_ordreDesClesDuFichier_estConserve() throws JsonParseException {
        Map<?, ?> map = (Map<?, ?>) JsonParser.parse("{\"z\": 1, \"a\": 2, \"m\": 3}");

        assertEquals(List.of("z", "a", "m"), List.copyOf(map.keySet()));
    }

    @Test
    void parse_nombresDecimauxEtExposants_sontDesBigDecimal() throws JsonParseException {
        assertEquals(new BigDecimal("1.5"), JsonParser.parse("1.5"));
        assertEquals(new BigDecimal("1E+3"), JsonParser.parse("1e3"));
        assertEquals(new BigInteger("12345678901234567890"),
                JsonParser.parse("12345678901234567890"));
    }

    @Test
    void parse_echappementsEtUnicode_sontDecodes() throws JsonParseException {
        assertEquals("a\"b\\c\nd\u00e9", JsonParser.parse("\"a\\\"b\\\\c\\nd\\u00e9\""));
    }

    @Test
    void parse_bomInitial_estIgnore() throws JsonParseException {
        assertEquals(BigInteger.ONE, JsonParser.parse("\uFEFF 1"));
    }

    @Test
    void parse_cleEnDouble_estRefusee() {
        JsonParseException e = assertThrows(JsonParseException.class,
                () -> JsonParser.parse("{\"a\": 1, \"a\": 2}"));

        assertTrue(e.getMessage().contains("clé en double : \"a\""));
    }

    @Test
    void parse_erreurSurDeuxiemeLigne_indiqueLaPosition() {
        JsonParseException e = assertThrows(JsonParseException.class,
                () -> JsonParser.parse("{\n  \"a\": ]\n}"));

        assertTrue(e.getMessage().contains("ligne 2"));
    }

    @Test
    void parse_documentsInvalides_sontTousRefuses() {
        String[] invalid = {"", "{", "[1, 2", "[1,]", "{\"a\" 1}", "{a: 1}", "'x'", "01", "1.",
            "\"abc", "tru", "[1] 2", "\"\\x\"", "\"\\u12\"", "{\"a\": 1,}", "-", "1e"};
        for (String text : invalid) {
            assertThrows(JsonParseException.class, () -> JsonParser.parse(text), text);
        }
    }

    @Test
    void parse_imbricationTropProfonde_estRefusee() {
        String deep = "[".repeat(500) + "]".repeat(500);

        assertThrows(JsonParseException.class, () -> JsonParser.parse(deep));
    }

    @Test
    void write_puisParse_redonneLaMemeStructure() throws JsonParseException {
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("texte", "guillemet \" et accent é");
        root.put("matrice", List.of(List.of(1, 2), List.of(3, 4)));
        root.put("vide", List.of());
        root.put("grand", new BigInteger("123456789012345678901234567890"));

        String json = JsonWriter.write(root, "\n");
        Map<?, ?> back = (Map<?, ?>) JsonParser.parse(json);

        assertEquals("guillemet \" et accent é", back.get("texte"));
        assertEquals(List.of(List.of(BigInteger.ONE, BigInteger.TWO),
                List.of(BigInteger.valueOf(3), BigInteger.valueOf(4))), back.get("matrice"));
        assertEquals(new BigInteger("123456789012345678901234567890"), back.get("grand"));
        assertTrue(json.contains("[1, 2],"));
    }
}
