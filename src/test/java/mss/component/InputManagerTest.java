package mss.component;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;

import mss.TestFixtures;
import mss.cost.CostTracker;
import mss.exception.CsvFormatException;
import mss.exception.InvalidMatrixException;
import mss.model.Matrix;
import mss.model.MatrixSize;
import org.junit.jupiter.api.Test;

class InputManagerTest {

    private final InputManager input1 =
            new ComponentFactory(new Random(TestFixtures.SEED)).predefinedInputManagers().get(0);

    @Test
    void readCsv_exempleDeLaSel_retourneMatrice() throws Exception {
        Path csv = csvFile("1;2;-3;4\n5;6;7;8\n9;-2;3;1\n4;5;6;7\n");

        Matrix matrix = input1.readCsv(csv);

        assertEquals(MatrixSize.FOUR, matrix.size());
        assertEquals(-3, matrix.get(0, 2));
    }

    @Test
    void readCsv_espacesAutourDesValeurs_sontIgnores() throws Exception {
        Path csv = csvFile(" 1 ; 2\n3 ;4 \n");

        assertEquals(4, input1.readCsv(csv).get(1, 1));
    }

    @Test
    void readCsv_ligneVide_lanceException() throws Exception {
        Path csv = csvFile("1;2\n\n3;4\n");

        assertThrows(CsvFormatException.class, () -> input1.readCsv(csv));
    }

    @Test
    void readCsv_enTete_lanceException() throws Exception {
        Path csv = csvFile("a;b\n1;2\n");

        assertThrows(CsvFormatException.class, () -> input1.readCsv(csv));
    }

    @Test
    void readCsv_lignesDeLongueursDifferentes_lanceException() throws Exception {
        Path csv = csvFile("1;2\n3;4;5\n");

        assertThrows(CsvFormatException.class, () -> input1.readCsv(csv));
    }

    @Test
    void readCsv_virguleCommeSeparateur_lanceException() throws Exception {
        Path csv = csvFile("1,2\n3,4\n");

        assertThrows(CsvFormatException.class, () -> input1.readCsv(csv));
    }

    @Test
    void readCsv_matrice3x3_lanceException() throws Exception {
        Path csv = csvFile("1;2;3\n4;5;6\n7;8;9\n");

        assertThrows(InvalidMatrixException.class, () -> input1.readCsv(csv));
    }

    @Test
    void readCsv_fichierAbsent_lanceException() {
        Path missing = Path.of("introuvable.csv");

        assertThrows(CsvFormatException.class, () -> input1.readCsv(missing));
    }

    @Test
    void generateRandom_16x16_valeursEntreMoins100Et100() {
        Matrix matrix = input1.generateRandom(MatrixSize.SIXTEEN);

        for (int row = 0; row < 16; row++) {
            for (int col = 0; col < 16; col++) {
                int value = matrix.get(row, col);
                assertTrue(value >= StandardInputManager.RANDOM_MIN
                        && value <= StandardInputManager.RANDOM_MAX);
            }
        }
    }

    @Test
    void chargeAcquisition_csv8x8_ajoutePoids4() {
        CostTracker tracker = new CostTracker();

        input1.chargeAcquisition(InputMode.CSV, MatrixSize.EIGHT, tracker);

        assertEquals(4, tracker.total());
    }

    private static Path csvFile(String content) throws IOException {
        Path file = Files.createTempFile("matrice", ".csv");
        file.toFile().deleteOnExit();
        Files.writeString(file, content, StandardCharsets.UTF_8);
        return file;
    }
}
