package mss.report;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Random;

import mss.TestFixtures;
import mss.component.ComponentFactory;
import mss.component.InputMode;
import mss.computer.Computer;
import mss.computer.ComputerFactory;
import mss.json.JsonParseException;
import mss.json.JsonParser;
import mss.operation.Multiplication;
import mss.treatment.InputMatrix;
import mss.treatment.Treatment;
import mss.treatment.TreatmentResult;
import org.junit.jupiter.api.Test;

class ReportServiceTest {

    private static final Clock CLOCK =
            Clock.fixed(Instant.parse("2026-11-17T14:30:05Z"), ZoneOffset.UTC);

    private final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    private final List<Computer> computers = new ComputerFactory().predefinedComputers(
            new ComponentFactory(new Random(TestFixtures.SEED),
                    new PrintStream(bytes, true, StandardCharsets.UTF_8)));

    @Test
    void publish_sortie1_afficheLeBilanSansFichierNiPoidsSupplementaire() throws Exception {
        Path directory = Files.createTempDirectory("bilans");
        TreatmentResult result = run(computers.get(0));

        ReportService.Published published = new ReportService(directory, CLOCK).publish(result);

        assertTrue(published.file().isEmpty());
        assertEquals(147, result.totalCost());
        assertTrue(console().contains("Coût total du traitement : 147"));
        try (var files = Files.list(directory)) {
            assertEquals(0L, files.count());
        }
    }

    @Test
    void publish_sortie2_enregistreLeBilanTxtIdentiqueALaConsole() throws Exception {
        Path directory = Files.createTempDirectory("bilans");
        TreatmentResult result = run(computers.get(1));
        int costBeforeExport = result.totalCost();

        ReportService.Published published = new ReportService(directory, CLOCK).publish(result);

        Path file = published.file().orElseThrow();
        assertEquals("bilan_Ordinateur2_20261117_143005.txt", file.getFileName().toString());
        assertEquals(costBeforeExport + 4, result.totalCost());
        assertEquals(result.totalCost(), published.report().totalCost());
        String content = Files.readString(file, StandardCharsets.UTF_8)
                .replace(System.lineSeparator(), "\n");
        assertTrue(console().contains(content.stripTrailing()));
        assertTrue(content.contains("Enregistrement du bilan - actions pondérées :"));
        assertTrue(content.contains("Sortie2   | Enregistrer le bilan dans un fichier"));
        assertTrue(content.stripTrailing().endsWith("Coût total du traitement : "
                + result.totalCost()));
    }

    @Test
    void publish_sortie3_enregistreLeBilanJsonValide() throws Exception {
        Path directory = Files.createTempDirectory("bilans");
        TreatmentResult result = run(computers.get(2));
        int costBeforeExport = result.totalCost();

        ReportService.Published published = new ReportService(directory, CLOCK).publish(result);

        Path file = published.file().orElseThrow();
        assertEquals("bilan_Ordinateur3_20261117_143005.json", file.getFileName().toString());
        assertEquals(costBeforeExport + 2, result.totalCost());
        Map<?, ?> json = parseJson(file);
        assertEquals(BigInteger.valueOf(result.totalCost()), json.get("cout_total"));
        Map<?, ?> export = (Map<?, ?>) json.get("enregistrement");
        assertEquals(BigInteger.TWO, export.get("cout"));
        assertEquals(1, ((List<?>) json.get("operations")).size());
    }

    @Test
    void publish_deuxBilansDansLaMemeSeconde_creentDeuxFichiers() throws Exception {
        Path directory = Files.createTempDirectory("bilans");
        ReportService service = new ReportService(directory, CLOCK);

        Path first = service.publish(run(computers.get(1))).file().orElseThrow();
        Path second = service.publish(run(computers.get(1))).file().orElseThrow();

        assertNotEquals(first, second);
        assertTrue(second.getFileName().toString().endsWith("_2.txt"));
        try (var files = Files.list(directory)) {
            assertEquals(2L, files.count());
        }
    }

    @Test
    void publish_dossierImpossibleACreer_afficheUneErreurSansAjouterLePoids()
            throws Exception {
        Path notADirectory = Files.createTempFile("bilans", ".tmp");
        notADirectory.toFile().deleteOnExit();
        TreatmentResult result = run(computers.get(1));
        int costBeforeExport = result.totalCost();

        ReportService.Published published =
                new ReportService(notADirectory, CLOCK).publish(result);

        assertTrue(published.file().isEmpty());
        assertEquals(costBeforeExport, result.totalCost());
        assertTrue(console().contains("Erreur : enregistrement du bilan impossible."));
        assertFalse(console().contains("Bilan enregistré"));
        assertTrue(console().contains("BILAN DU TRAITEMENT"));
    }

    private String console() {
        return bytes.toString(StandardCharsets.UTF_8).replace(System.lineSeparator(), "\n");
    }

    private static Map<?, ?> parseJson(Path file) throws IOException, JsonParseException {
        return (Map<?, ?>) JsonParser.parse(Files.readString(file, StandardCharsets.UTF_8));
    }

    private static TreatmentResult run(Computer computer) throws Exception {
        Treatment treatment = new Treatment(List.of(
                new InputMatrix("A", TestFixtures.matrix(TestFixtures.SEL_MATRIX_A),
                        InputMode.CSV),
                new InputMatrix("B", TestFixtures.matrix(TestFixtures.SEL_MATRIX_B),
                        InputMode.RANDOM)), List.of(new Multiplication("A", "B")));
        return treatment.runOn(computer);
    }
}
