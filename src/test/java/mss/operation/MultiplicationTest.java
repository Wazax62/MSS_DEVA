package mss.operation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Map;

import mss.TestFixtures;
import mss.component.MemoryBank;
import mss.computer.Computer;
import mss.cost.CostTracker;
import mss.exception.InvalidOperationException;
import mss.model.Matrix;
import mss.model.MatrixSize;
import org.junit.jupiter.api.Test;

class MultiplicationTest {

    private final Computer ordinateur1 = TestFixtures.predefinedComputers().get(0);
    private final MemoryBank bank = new MemoryBank();
    private final CostTracker tracker = new CostTracker();
    private final ExecutionContext context = new ExecutionContext(ordinateur1, bank, tracker);

    @Test
    void multiplication_matricesAnnexeA_retourneLeProduit() {
        bank.put("A", TestFixtures.matrix(TestFixtures.SEL_MATRIX_A));
        bank.put("B", TestFixtures.matrix(TestFixtures.SEL_MATRIX_B));

        Matrix result = new Multiplication("A", "B").execute(context).matrix().orElseThrow();

        assertEquals(TestFixtures.matrix(new int[][] {
            {6, 4, 3, 3}, {4, 6, 4, 2}, {2, 4, 7, 3}, {4, 2, 6, 4}}), result);
    }

    @Test
    void multiplication_ordreInverse_retourneUnAutreProduit() {
        bank.put("A", TestFixtures.matrix(TestFixtures.SEL_MATRIX_A));
        bank.put("B", TestFixtures.matrix(TestFixtures.SEL_MATRIX_B));

        Matrix ab = new Multiplication("A", "B").execute(context).matrix().orElseThrow();
        Matrix ba = new Multiplication("B", "A").execute(context).matrix().orElseThrow();

        assertNotEquals(ab, ba);
    }

    @Test
    void multiplication_matrice2x2_correspondAuCalculDirect() {
        bank.put("A", TestFixtures.sequential(2));
        bank.put("B", TestFixtures.sequential(2));

        Matrix result = new Multiplication("A", "B").execute(context).matrix().orElseThrow();

        assertEquals(TestFixtures.matrix(new int[][] {{7, 10}, {15, 22}}), result);
    }

    @Test
    void multiplication_matrice16x16_correspondAuCalculDirect() {
        Matrix left = TestFixtures.sequential(16);
        Matrix right = TestFixtures.sequential(16);
        bank.put("A", left);
        bank.put("B", right);

        Matrix result = new Multiplication("A", "B").execute(context).matrix().orElseThrow();

        for (int row = 0; row < 16; row++) {
            for (int col = 0; col < 16; col++) {
                assertEquals(directProduct(left, right, row, col), result.get(row, col));
            }
        }
    }

    @Test
    void multiplication_4x4SurOrdinateur1_coute136PlusLog2() {
        bank.put("A", TestFixtures.matrix(TestFixtures.SEL_MATRIX_A));
        bank.put("B", TestFixtures.matrix(TestFixtures.SEL_MATRIX_B));

        new Multiplication("A", "B").execute(context);

        // 4 blocs x (2 produits x (2 chargements x 2 + multiplication 7 + stockage 2)
        // + addition (2 chargements x 2 + addition 2 + stockage 2)) + log 2
        assertEquals(138, tracker.total());
    }

    @Test
    void multiplication_2x2SurOrdinateur1_coute13PlusLog2() {
        bank.put("A", TestFixtures.sequential(2));
        bank.put("B", TestFixtures.sequential(2));

        new Multiplication("A", "B").execute(context);

        // 2 chargements x 2 + multiplication 7 + stockage 2 + log 2
        assertEquals(15, tracker.total());
    }

    @Test
    void describe_deuxMatrices_nommeLesDeuxMatrices() {
        assertEquals("Multiplication - Matrices A et B", new Multiplication("A", "B").describe());
    }

    @Test
    void validate_dimensionsDifferentes_lanceException() {
        Multiplication multiplication = new Multiplication("A", "B");
        Map<String, MatrixSize> available = Map.of("A", MatrixSize.FOUR, "B", MatrixSize.EIGHT);

        assertThrows(InvalidOperationException.class, () -> multiplication.validate(available));
    }

    @Test
    void validate_matriceInconnue_lanceException() {
        Multiplication multiplication = new Multiplication("A", "Z");

        assertThrows(InvalidOperationException.class,
                () -> multiplication.validate(Map.of("A", MatrixSize.TWO)));
    }

    private static int directProduct(Matrix left, Matrix right, int row, int col) {
        int sum = 0;
        for (int k = 0; k < left.size().dimension(); k++) {
            sum += left.get(row, k) * right.get(k, col);
        }
        return sum;
    }
}
