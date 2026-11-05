package mss.operation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Map;

import mss.TestFixtures;
import mss.component.MemoryBank;
import mss.computer.Computer;
import mss.cost.CostTracker;
import mss.exception.InvalidOperationException;
import mss.model.Matrix;
import mss.model.MatrixSize;
import org.junit.jupiter.api.Test;

class HighLevelOperationTest {

    private final Computer ordinateur1 = TestFixtures.predefinedComputers().get(0);
    private final MemoryBank bank = new MemoryBank();
    private final CostTracker tracker = new CostTracker();
    private final ExecutionContext context = new ExecutionContext(ordinateur1, bank, tracker);

    @Test
    void rotation_exempleFigure2DeLaSel_retourneMatriceTournee() throws Exception {
        bank.put("A", TestFixtures.sequential(4));

        Matrix result = new Rotation("A", 1).execute(context).matrix().orElseThrow();

        assertEquals(TestFixtures.matrix(new int[][] {
            {13, 9, 5, 1}, {14, 10, 6, 2}, {15, 11, 7, 3}, {16, 12, 8, 4}}), result);
    }

    @Test
    void rotation_quatreRotations_retourneMatriceDeDepart() throws Exception {
        Matrix original = TestFixtures.sequential(8);
        bank.put("A", original);

        assertEquals(original, new Rotation("A", 4).execute(context).matrix().orElseThrow());
    }

    @Test
    void rotation_matrice16x16_correspondAuCalculDirect() throws Exception {
        Matrix original = TestFixtures.sequential(16);
        bank.put("A", original);

        Matrix result = new Rotation("A", 1).execute(context).matrix().orElseThrow();

        for (int row = 0; row < 16; row++) {
            for (int col = 0; col < 16; col++) {
                assertEquals(original.get(row, col), result.get(col, 15 - row));
            }
        }
    }

    @Test
    void rotation_zeroRotation_lanceException() {
        assertThrows(InvalidOperationException.class, () -> new Rotation("A", 0));
    }

    @Test
    void rotation_4x4SurOrdinateur1_coute28PlusLog2() throws Exception {
        bank.put("A", TestFixtures.sequential(4));

        new Rotation("A", 1).execute(context);

        // 4 blocs x (charger 2 + tourner 3 + stocker 2) + log 2
        assertEquals(30, tracker.total());
    }

    @Test
    void mirror_exempleFigure3DeLaSel_inverseLesColonnes() {
        bank.put("A", TestFixtures.sequential(4));

        Matrix result = new Mirror("A").execute(context).matrix().orElseThrow();

        assertEquals(TestFixtures.matrix(new int[][] {
            {4, 3, 2, 1}, {8, 7, 6, 5}, {12, 11, 10, 9}, {16, 15, 14, 13}}), result);
    }

    @Test
    void mirror_matrice2x2_echangeLesDeuxColonnes() {
        bank.put("A", TestFixtures.sequential(2));

        Matrix result = new Mirror("A").execute(context).matrix().orElseThrow();

        assertEquals(TestFixtures.matrix(new int[][] {{2, 1}, {4, 3}}), result);
    }

    @Test
    void addition_troisMatrices_retourneSomme() throws Exception {
        bank.put("A", TestFixtures.sequential(4));
        bank.put("B", TestFixtures.sequential(4));
        bank.put("C", TestFixtures.sequential(4));

        Matrix result = new Addition(List.of("A", "B", "C")).execute(context)
                .matrix().orElseThrow();

        assertEquals(48, result.get(3, 3));
        assertEquals(3, result.get(0, 0));
    }

    @Test
    void addition_deuxMatrices4x4SurOrdinateur1_coute32PlusLog2() throws Exception {
        bank.put("A", TestFixtures.sequential(4));
        bank.put("B", TestFixtures.sequential(4));

        new Addition(List.of("A", "B")).execute(context);

        // 4 blocs x (2 chargements x 2 + addition 2 + stockage 2) + log 2
        assertEquals(34, tracker.total());
    }

    @Test
    void addition_uneSeuleMatrice_lanceException() {
        assertThrows(InvalidOperationException.class, () -> new Addition(List.of("A")));
    }

    @Test
    void addition_cinqMatrices_lanceException() {
        assertThrows(InvalidOperationException.class,
                () -> new Addition(List.of("A", "B", "C", "D", "E")));
    }

    @Test
    void validate_dimensionsDifferentes_lanceException() throws Exception {
        Addition addition = new Addition(List.of("A", "B"));
        Map<String, MatrixSize> available = Map.of("A", MatrixSize.FOUR, "B", MatrixSize.EIGHT);

        assertThrows(InvalidOperationException.class, () -> addition.validate(available));
    }

    @Test
    void validate_matriceInconnue_lanceException() {
        Mirror mirror = new Mirror("Z");

        assertThrows(InvalidOperationException.class,
                () -> mirror.validate(Map.of("A", MatrixSize.TWO)));
    }
}
