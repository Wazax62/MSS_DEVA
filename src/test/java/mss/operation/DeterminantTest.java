package mss.operation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import mss.TestFixtures;
import mss.component.MemoryBank;
import mss.computer.Computer;
import mss.cost.CostTracker;
import mss.model.Matrix;
import mss.model.MatrixSize;
import org.junit.jupiter.api.Test;

class DeterminantTest {

    private static final int[][] MATRIX_8X8 = {
        {-1, -2, 0, 2, -3, -3, 3, 1},
        {-3, -1, 1, -3, 1, -2, -3, -3},
        {0, 0, -3, -2, -3, 1, 0, -3},
        {3, 1, -3, -2, 2, 2, 1, -3},
        {1, 1, 0, -3, -2, -3, 1, 3},
        {-2, -1, 0, -2, 1, -3, 1, -1},
        {1, 3, 2, -2, -3, 1, 1, 2},
        {-2, -1, -3, 1, 2, -3, 1, -3},
    };

    private final Computer ordinateur1 = TestFixtures.predefinedComputers().get(0);
    private final MemoryBank bank = new MemoryBank();
    private final CostTracker tracker = new CostTracker();
    private final ExecutionContext context = new ExecutionContext(ordinateur1, bank, tracker);

    @Test
    void determinant_matrice2x2_retourneMatrice1x1() {
        bank.put("A", TestFixtures.matrix(new int[][] {{3, 8}, {4, 6}}));

        Matrix result = new Determinant("A").execute(context).result();

        assertEquals(MatrixSize.ONE, result.size());
        assertEquals(-14, result.get(0, 0));
    }

    @Test
    void determinant_matriceSinguliere_retourneZero() {
        bank.put("A", TestFixtures.matrix(new int[][] {{1, 2}, {2, 4}}));

        assertEquals(0, new Determinant("A").execute(context).result().get(0, 0));
    }

    @Test
    void determinant_2x2SurOrdinateur1_coute11() {
        bank.put("A", TestFixtures.sequential(2));

        new Determinant("A").execute(context);

        // chargement 2 + déterminant 6 + stockage 1x1 1 + log 2
        assertEquals(11, tracker.total());
    }

    @Test
    void determinant_matrice4x4_correspondAuCalculDirect() {
        bank.put("A", TestFixtures.matrix(new int[][] {
            {3, -2, 0, 1}, {4, 1, 5, -3}, {-1, 2, 2, 6}, {0, 7, -4, 2}}));

        assertEquals(1199, new Determinant("A").execute(context).result().get(0, 0));
    }

    @Test
    void determinant_matricesAnnexeA_retourneLesValeursAttendues() {
        bank.put("A", TestFixtures.matrix(TestFixtures.SEL_MATRIX_A));
        bank.put("B", TestFixtures.matrix(TestFixtures.SEL_MATRIX_B));

        assertEquals(0, new Determinant("A").execute(context).result().get(0, 0));
        assertEquals(8, new Determinant("B").execute(context).result().get(0, 0));
    }

    @Test
    void determinant_matrice4x4Sequentielle_retourneZero() {
        bank.put("A", TestFixtures.sequential(4));

        assertEquals(0, new Determinant("A").execute(context).result().get(0, 0));
    }

    @Test
    void determinant_matrice8x8_correspondAuCalculDirect() {
        bank.put("A", TestFixtures.matrix(MATRIX_8X8));

        assertEquals(43350, new Determinant("A").execute(context).result().get(0, 0));
    }

    @Test
    void determinant_matriceIdentite16x16_retourneUn() {
        int[][] identity = new int[16][16];
        for (int i = 0; i < 16; i++) {
            identity[i][i] = 1;
        }
        bank.put("A", TestFixtures.matrix(identity));

        assertEquals(1, new Determinant("A").execute(context).result().get(0, 0));
    }

    @Test
    void determinant_4x4SurOrdinateur1_coute128() {
        bank.put("A", TestFixtures.matrix(TestFixtures.SEL_MATRIX_A));

        new Determinant("A").execute(context);

        // 6 mineurs 2x2 : 10 chargements x 2 + 6 déterminants x 6 + 6 stockages 1x1 = 62
        // 4 sous-déterminants 3x3 : (3 chargements x 2 + 3 produits + 2 sommes + 1 stockage) x 4
        // = 48
        // racine : 4 chargements x 2 + 4 produits + 3 sommes + stockage 1x1 = 16; log 2
        assertEquals(128, tracker.total());
    }

    @Test
    void determinant_depassementDEntier_lanceArithmeticException() {
        bank.put("A", TestFixtures.matrix(new int[][] {{100000, 0}, {0, 100000}}));
        Determinant determinant = new Determinant("A");

        assertThrows(ArithmeticException.class, () -> determinant.execute(context));
    }

    @Test
    void describe_uneMatrice_nommeLaMatrice() {
        assertEquals("Déterminant - Matrice A", new Determinant("A").describe());
    }
}
