package mss.report;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Random;

import mss.TestFixtures;
import mss.component.ComponentFactory;
import mss.component.InputMode;
import mss.computer.Computer;
import mss.computer.ComputerFactory;
import mss.cost.ActionLine;
import mss.json.JsonParser;
import mss.operation.Determinant;
import mss.operation.HighLevelOperation;
import mss.operation.Multiplication;
import mss.treatment.InputMatrix;
import mss.treatment.Treatment;
import mss.treatment.TreatmentResult;
import org.junit.jupiter.api.Test;

class ReportTest {

    private final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    private final List<Computer> computers = new ComputerFactory().predefinedComputers(
            new ComponentFactory(new Random(TestFixtures.SEED),
                    new PrintStream(bytes, true, StandardCharsets.UTF_8)));

    @Test
    void of_multiplicationAnnexeA_retrouveLesTotauxDeLAnnexeB() throws Exception {
        TreatmentResult result = run(computers.get(0), new Multiplication("A", "B"));

        Report report = Report.of(result);

        assertEquals(147, report.totalCost());
        assertEquals(9L, report.acquisition().total());
        assertEquals(138L, report.operations().get(0).costs().total());
        assertTrue(report.export().isEmpty());
        ActionLine loads = line(report, "Charger un bloc 2x2 vers l'UT");
        assertEquals(new ActionLine("Mémoire1", "Charger un bloc 2x2 vers l'UT", 24, 2), loads);
        assertEquals(8, line(report, "Multiplication de deux blocs 2x2").executions());
        assertEquals(12, line(report, "Stocker un bloc 2x2 provenant de l'UT").executions());
        assertEquals(4, line(report, "Addition de deux blocs 2x2").executions());
    }

    @Test
    void render_multiplicationAnnexeA_contientLesInformationsDeLaSel() throws Exception {
        TreatmentResult result = run(computers.get(0), new Multiplication("A", "B"));

        String text = ReportText.render(Report.of(result)).replace(System.lineSeparator(), "\n");

        assertTrue(text.contains("Ordinateur utilisé : Ordinateur1"));
        assertTrue(text.contains("  Unité de traitement : UT1"));
        assertTrue(text.contains("Matrice A - chargée depuis un fichier CSV (4x4) :"));
        assertTrue(text.contains("Matrice B - générée aléatoirement (4x4) :"));
        assertTrue(text.contains("Opération 1 : Multiplication - Matrices A et B"));
        assertTrue(text.contains("    6 4 3 3\n    4 6 4 2\n    2 4 7 3\n    4 2 6 4"));
        assertTrue(text.contains("Mémoire1  | Charger un bloc 2x2 vers l'UT         |"
                + "         24 |              2 |   48"));
        assertTrue(text.contains("Coût de l'étape : 138"));
        assertTrue(text.endsWith("Coût total du traitement : 147"));
        assertFalse(text.contains("Enregistrement du bilan"));
    }

    @Test
    void render_determinant_presenteUneValeurEntiere() throws Exception {
        TreatmentResult result = run(computers.get(0), new Determinant("B"));

        String text = ReportText.render(Report.of(result));

        assertTrue(text.contains("Résultat : valeur entière 8"));
    }

    @Test
    void renderJson_multiplicationAnnexeA_contientLesMemesInformations()
            throws Exception {
        TreatmentResult result = run(computers.get(0), new Multiplication("A", "B"));

        Map<?, ?> json = (Map<?, ?>) JsonParser.parse(ReportJson.render(Report.of(result)));

        assertEquals(BigInteger.valueOf(147), json.get("cout_total"));
        assertEquals("Ordinateur1", ((Map<?, ?>) json.get("ordinateur")).get("nom"));
        assertEquals(2, ((List<?>) json.get("matrices_entree")).size());
        Map<?, ?> operation = (Map<?, ?>) ((List<?>) json.get("operations")).get(0);
        assertEquals("multiplication", operation.get("type"));
        assertEquals(BigInteger.valueOf(138), operation.get("cout"));
        Map<?, ?> resultat = (Map<?, ?>) operation.get("resultat");
        assertEquals("matrice", resultat.get("type"));
        assertEquals(4, ((List<?>) resultat.get("valeurs")).size());
        assertFalse(json.containsKey("enregistrement"));
    }

    @Test
    void renderJson_determinant_presenteUnEntier() throws Exception {
        TreatmentResult result = run(computers.get(0), new Determinant("B"));

        Map<?, ?> json = (Map<?, ?>) JsonParser.parse(ReportJson.render(Report.of(result)));

        Map<?, ?> operation = (Map<?, ?>) ((List<?>) json.get("operations")).get(0);
        Map<?, ?> resultat = (Map<?, ?>) operation.get("resultat");
        assertEquals("entier", resultat.get("type"));
        assertEquals(BigInteger.valueOf(8), resultat.get("valeur"));
    }

    @Test
    void render_comparaison_triParCoutCroissantSansInterpretation() throws Exception {
        List<TreatmentResult> results = List.of(
                run(computers.get(2), new Multiplication("A", "B")),
                run(computers.get(0), new Multiplication("A", "B")),
                run(computers.get(1), new Multiplication("A", "B")));

        String text = ComputerComparison.render(results).replace(System.lineSeparator(), "\n");

        String[] lines = text.split("\n");
        assertEquals("COMPARAISON DES ORDINATEURS", lines[0]);
        assertTrue(lines[1].startsWith("Ordinateur  | Unité de traitement | Mémoire"));
        assertTrue(lines[3].startsWith("Ordinateur2 | UT2"));
        assertTrue(lines[3].endsWith("119"));
        assertTrue(lines[4].startsWith("Ordinateur1 | UT1"));
        assertTrue(lines[4].endsWith("147"));
        assertTrue(lines[5].startsWith("Ordinateur3 | UT3"));
        assertTrue(lines[5].endsWith("159"));
        assertEquals(6, lines.length);
    }

    private static ActionLine line(Report report, String action) {
        return report.operations().get(0).costs().lines().stream()
                .filter(line -> line.action().equals(action))
                .findFirst().orElseThrow();
    }

    private static TreatmentResult run(Computer computer, HighLevelOperation operation)
            throws Exception {
        Treatment treatment = new Treatment(List.of(
                new InputMatrix("A", TestFixtures.matrix(TestFixtures.SEL_MATRIX_A),
                        InputMode.CSV),
                new InputMatrix("B", TestFixtures.matrix(TestFixtures.SEL_MATRIX_B),
                        InputMode.RANDOM)), List.of(operation));
        return treatment.runOn(computer);
    }
}
