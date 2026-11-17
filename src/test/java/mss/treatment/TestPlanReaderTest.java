package mss.treatment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import mss.TestFixtures;
import mss.component.InputMode;
import mss.exception.InvalidPlanException;
import mss.operation.OperationType;
import org.junit.jupiter.api.Test;

class TestPlanReaderTest {

    private static final String PLAN_ANNEXE_C = """
            {
              "nom": "Plan_test_1",
              "matrices": {
                "M1": {"mode_entree": "CSV",
                       "valeurs": [[1, 2, 1, 0], [0, 1, 2, 1], [1, 0, 1, 2], [2, 1, 0, 1]]},
                "M2": {"mode_entree": "aleatoire",
                       "valeurs": [[1, 0, 2, 1], [2, 1, 0, 1], [1, 2, 1, 0], [0, 1, 2, 1]]}
              },
              "operations": [
                {"type": "addition", "matrices": ["M1", "M2"]},
                {"type": "rotation", "matrices": ["M1"], "nombre_rotations": 2},
                {"type": "multiplication", "matrices": ["M1", "M2"]}
              ]
            }
            """;

    @Test
    void parse_planDeLAnnexeC_estAccepte() throws InvalidPlanException {
        TestPlan plan = TestPlanReader.parse(PLAN_ANNEXE_C);

        assertEquals("Plan_test_1", plan.name());
        Treatment treatment = plan.treatment();
        assertEquals(2, treatment.inputs().size());
        assertEquals(InputMode.CSV, treatment.inputs().get(0).mode());
        assertEquals(InputMode.RANDOM, treatment.inputs().get(1).mode());
        assertEquals(3, treatment.operations().size());
        assertEquals(OperationType.ROTATION, treatment.operations().get(1).type());
    }

    @Test
    void parse_planDeLAnnexeC_coute239SurOrdinateur1() throws InvalidPlanException {
        TestPlan plan = TestPlanReader.parse(PLAN_ANNEXE_C);

        int cost = plan.treatment().runOn(TestFixtures.predefinedComputers().get(0)).totalCost();

        assertEquals(239, cost);
    }

    @Test
    void parse_rotationSansNombre_vautUneRotation() throws InvalidPlanException {
        String json = plan("{\"type\": \"rotation\", \"matrices\": [\"M\"]}");

        TestPlan plan = TestPlanReader.parse(json);

        assertEquals("Rotation - Matrice M - 1 rotation(s) de 90°",
                plan.treatment().operations().get(0).describe());
    }

    @Test
    void parse_nomsDeTypesVaries_sontAcceptes() throws InvalidPlanException {
        String json = plan("{\"type\": \"Effet miroir\", \"matrices\": [\"M\"]},"
                + "{\"type\": \"DÉTERMINANT\", \"matrices\": [\"M\"]},"
                + "{\"type\": \"effet_miroir\", \"matrices\": [\"M\"]}");

        TestPlan plan = TestPlanReader.parse(json);

        assertEquals(OperationType.MIRROR, plan.treatment().operations().get(0).type());
        assertEquals(OperationType.DETERMINANT, plan.treatment().operations().get(1).type());
        assertEquals(OperationType.MIRROR, plan.treatment().operations().get(2).type());
    }

    @Test
    void read_fichierDuDepot_planModeleEstAccepte() throws InvalidPlanException {
        TestPlan plan = TestPlanReader.read(Path.of("donnees", "plans", "plan_modele.json"));

        assertEquals("Plan_test_1", plan.name());
    }

    @Test
    void read_fichierInvalideDuDepot_estRefuse() {
        InvalidPlanException e = assertThrows(InvalidPlanException.class,
                () -> TestPlanReader.read(Path.of("donnees", "plans",
                        "plan_invalide_dimensions.json")));

        assertTrue(e.getMessage().contains("même dimension"));
    }

    @Test
    void read_fichierIntrouvable_estRefuse() {
        InvalidPlanException e = assertThrows(InvalidPlanException.class,
                () -> TestPlanReader.read(Path.of("absent.json")));

        assertTrue(e.getMessage().startsWith("fichier introuvable"));
    }

    @Test
    void read_fichierNonUtf8_estRefuse() throws IOException {
        Path file = Files.createTempFile("plan", ".json");
        file.toFile().deleteOnExit();
        Files.write(file, new byte[] {'{', (byte) 0xE9, '}'});

        InvalidPlanException e = assertThrows(InvalidPlanException.class,
                () -> TestPlanReader.read(file));

        assertTrue(e.getMessage().contains("UTF-8"));
    }

    @Test
    void read_planAvecAccentsEnUtf8_estAccepte() throws IOException, InvalidPlanException {
        Path file = Files.createTempFile("plan", ".json");
        file.toFile().deleteOnExit();
        Files.writeString(file, plan("{\"type\": \"miroir\", \"matrices\": [\"M\"]}")
                .replace("Plan", "Plan é"), StandardCharsets.UTF_8);

        assertEquals("Plan é", TestPlanReader.read(file).name());
    }

    @Test
    void parse_defautsDeStructure_refusentTousLePlan() {
        assertRefused("{", "fichier JSON invalide");
        assertRefused("[]", "le plan doit être un objet JSON");
        assertRefused("{\"matrices\": {}, \"operations\": []}", "« nom » est obligatoire");
        assertRefused("{\"nom\": \" \", \"matrices\": {}, \"operations\": []}",
                "nom du plan ne peut pas être vide");
        assertRefused("{\"nom\": \"P\", \"operations\": []}", "« matrices » est obligatoire");
        assertRefused("{\"nom\": \"P\", \"matrices\": {}, \"operations\": []}",
                "au moins une matrice");
        assertRefused("{\"nom\": \"P\", \"matrices\": {\"M\": " + MATRIX_2X2 + "}}",
                "« operations » est obligatoire");
        assertRefused(plan(""), "au moins une opération");
    }

    @Test
    void parse_matricesInvalides_refusentTousLePlan() {
        assertRefused(withMatrix("\"mode_entree\": \"fichier\", \"valeurs\": [[1,2],[3,4]]"),
                "mode_entree inconnu");
        assertRefused(withMatrix("\"valeurs\": [[1,2],[3,4]]"), "« mode_entree » est obligatoire");
        assertRefused(withMatrix("\"mode_entree\": \"CSV\","
                + " \"valeurs\": [[1,2,3],[4,5,6],[7,8,9]]"),
                "matrice M : Dimension non autorisée");
        assertRefused(withMatrix("\"mode_entree\": \"CSV\", \"valeurs\": [[1,2],[3]]"),
                "pas carrée");
        assertRefused(withMatrix("\"mode_entree\": \"CSV\", \"valeurs\": [[1,2.5],[3,4]]"),
                "ligne 1, colonne 2 : un nombre entier est attendu");
        assertRefused(withMatrix("\"mode_entree\": \"CSV\", \"valeurs\": [[1,\"a\"],[3,4]]"),
                "un nombre entier est attendu");
        assertRefused(withMatrix("\"mode_entree\": \"CSV\", \"valeurs\": [[1,99999999999],[3,4]]"),
                "valeur trop grande");
        assertRefused(withMatrix("\"mode_entree\": \"CSV\", \"valeurs\": [1,2]"),
                "la ligne 1 doit être un tableau");
        assertRefused(withMatrix("\"mode_entree\": \"CSV\", \"valeurs\": []"),
                "Dimension non autorisée");
        assertRefused(withMatrix("\"mode_entree\": \"CSV\", \"valeurs\": [[1]]"),
                "Taille d'entrée non autorisée");
    }

    @Test
    void parse_operationsInvalides_refusentTousLePlan() {
        assertRefused(plan("{\"type\": \"division\", \"matrices\": [\"M\"]}"),
                "opération 1 : type d'opération inconnu");
        assertRefused(plan("{\"matrices\": [\"M\"]}"), "« type » est obligatoire");
        assertRefused(plan("{\"type\": \"miroir\"}"), "« matrices » est obligatoire");
        assertRefused(plan("{\"type\": \"miroir\", \"matrices\": [\"Z\"]}"),
                "opération 1 : Matrice d'entrée inconnue : Z");
        assertRefused(plan("{\"type\": \"miroir\", \"matrices\": [1]}"),
                "un identifiant de matrice est attendu");
        assertRefused(plan("{\"type\": \"multiplication\", \"matrices\": [\"M\"]}"),
                "exige exactement 2 matrices");
        assertRefused(plan("{\"type\": \"miroir\", \"matrices\": [\"M\", \"M\"]}"),
                "exige exactement 1 matrice");
        assertRefused(plan("{\"type\": \"addition\", \"matrices\": [\"M\"]}"), "opération 1 :");
        assertRefused(plan("{\"type\": \"addition\", \"matrices\": [\"M\", \"M\", \"M\", \"M\","
                + " \"M\"]}"), "opération 1 :");
    }

    @Test
    void parse_rotationInvalide_refuseTousLePlan() {
        for (String invalid : new String[] {"0", "-1", "2.5", "\"2\"", "null"}) {
            assertRefused(plan("{\"type\": \"rotation\", \"matrices\": [\"M\"],"
                    + " \"nombre_rotations\": " + invalid + "}"), "strictement positif");
        }
    }

    @Test
    void parse_dimensionsIncompatibles_refuseTousLePlan() {
        String json = """
                {"nom": "P", "matrices": {
                  "P": {"mode_entree": "CSV", "valeurs": [[1, 2], [3, 4]]},
                  "Q": {"mode_entree": "CSV",
                        "valeurs": [[1, 2, 3, 4], [5, 6, 7, 8], [1, 2, 3, 4], [5, 6, 7, 8]]}},
                 "operations": [{"type": "multiplication", "matrices": ["P", "Q"]}]}
                """;

        assertRefused(json, "opération 1 : Les matrices doivent toutes avoir la même dimension");
    }

    @Test
    void parse_operationInvalideEnTroisiemePosition_indiqueSonNumero() {
        assertRefused(plan("{\"type\": \"miroir\", \"matrices\": [\"M\"]},"
                + "{\"type\": \"determinant\", \"matrices\": [\"M\"]},"
                + "{\"type\": \"miroir\", \"matrices\": [\"Z\"]}"), "opération 3 :");
    }

    private static final String MATRIX_2X2 =
            "{\"mode_entree\": \"CSV\", \"valeurs\": [[1,2],[3,4]]}";

    private static String plan(String operations) {
        return "{\"nom\": \"Plan\", \"matrices\": {\"M\": " + MATRIX_2X2 + "},"
                + " \"operations\": [" + operations + "]}";
    }

    private static String withMatrix(String matrixBody) {
        return "{\"nom\": \"Plan\", \"matrices\": {\"M\": {" + matrixBody + "}},"
                + " \"operations\": [{\"type\": \"miroir\", \"matrices\": [\"M\"]}]}";
    }

    private static void assertRefused(String json, String expectedPart) {
        InvalidPlanException e = assertThrows(InvalidPlanException.class,
                () -> TestPlanReader.parse(json), json);
        assertTrue(e.getMessage().contains(expectedPart),
                "message : " + e.getMessage() + " (attendu : " + expectedPart + ")");
    }
}
