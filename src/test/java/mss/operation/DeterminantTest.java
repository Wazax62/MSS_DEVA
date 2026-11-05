package mss.operation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigInteger;
import java.util.Random;

import mss.TestFixtures;
import mss.component.MemoryBank;
import mss.computer.Computer;
import mss.cost.CostTracker;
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
    void determinant_matrice2x2_retourneUneValeurEtPasDeMatrice() {
        bank.put("A", TestFixtures.matrix(new int[][] {{3, 8}, {4, 6}}));

        OperationResult result = new Determinant("A").execute(context);

        assertEquals(BigInteger.valueOf(-14), result.value().orElseThrow());
        assertTrue(result.matrix().isEmpty());
    }

    @Test
    void determinant_matriceSinguliere_retourneZero() {
        bank.put("A", TestFixtures.matrix(new int[][] {{1, 2}, {2, 4}}));

        assertEquals(BigInteger.valueOf(0), determinantOf("A"));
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

        assertEquals(BigInteger.valueOf(1199), determinantOf("A"));
    }

    @Test
    void determinant_matricesAnnexeA_retourneLesValeursAttendues() {
        bank.put("A", TestFixtures.matrix(TestFixtures.SEL_MATRIX_A));
        bank.put("B", TestFixtures.matrix(TestFixtures.SEL_MATRIX_B));

        assertEquals(BigInteger.valueOf(0), determinantOf("A"));
        assertEquals(BigInteger.valueOf(8), determinantOf("B"));
    }

    @Test
    void determinant_matrice4x4Sequentielle_retourneZero() {
        bank.put("A", TestFixtures.sequential(4));

        assertEquals(BigInteger.valueOf(0), determinantOf("A"));
    }

    @Test
    void determinant_matrice8x8_correspondAuCalculDirect() {
        bank.put("A", TestFixtures.matrix(MATRIX_8X8));

        assertEquals(BigInteger.valueOf(43350), determinantOf("A"));
    }

    @Test
    void determinant_matriceIdentite16x16_retourneUn() {
        int[][] identity = new int[16][16];
        for (int i = 0; i < 16; i++) {
            identity[i][i] = 1;
        }
        bank.put("A", TestFixtures.matrix(identity));

        assertEquals(BigInteger.valueOf(1), determinantOf("A"));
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
    void determinant_grandesValeurs2x2_resultatExactAuDelaDUnInt() {
        bank.put("A", TestFixtures.matrix(new int[][] {{100000, 0}, {0, 100000}}));

        assertEquals(BigInteger.TEN.pow(10), determinantOf("A"));
    }

    @Test
    void determinant_diagonale100En16x16_resultatExactDe10Puissance32() {
        int[][] diagonal = new int[16][16];
        for (int i = 0; i < 16; i++) {
            diagonal[i][i] = 100;
        }
        bank.put("A", TestFixtures.matrix(diagonal));

        assertEquals(BigInteger.TEN.pow(32), determinantOf("A"));
    }

    @Test
    void determinant_matriceAleatoire16x16_egalAuCalculExactIndependant() {
        Random random = new Random(TestFixtures.SEED);
        int[][] values = new int[16][16];
        for (int[] row : values) {
            for (int col = 0; col < row.length; col++) {
                row[col] = random.nextInt(201) - 100;
            }
        }
        bank.put("A", TestFixtures.matrix(values));

        assertEquals(bareiss(values), determinantOf("A"));
    }

    @Test
    void determinant_deuxFoisLaMemeMatrice_memeCoutChaqueFois() {
        bank.put("A", TestFixtures.sequential(2));

        new Determinant("A").execute(context);
        new Determinant("A").execute(context);

        assertEquals(22, tracker.total());
    }

    @Test
    void describe_uneMatrice_nommeLaMatrice() {
        assertEquals("Déterminant - Matrice A", new Determinant("A").describe());
    }

    private BigInteger determinantOf(String id) {
        return new Determinant(id).execute(context).value().orElseThrow();
    }

    /**
     * Déterminant exact par l'algorithme de Bareiss, indépendant de la méthode testée.
     *
     * @param values matrice carrée
     * @return le déterminant exact
     */
    private static BigInteger bareiss(int[][] values) {
        int n = values.length;
        BigInteger[][] m = new BigInteger[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                m[i][j] = BigInteger.valueOf(values[i][j]);
            }
        }
        BigInteger previous = BigInteger.ONE;
        int sign = 1;
        for (int k = 0; k < n - 1; k++) {
            if (m[k][k].signum() == 0) {
                int swap = k + 1;
                while (swap < n && m[swap][k].signum() == 0) {
                    swap++;
                }
                if (swap == n) {
                    return BigInteger.ZERO;
                }
                BigInteger[] row = m[k];
                m[k] = m[swap];
                m[swap] = row;
                sign = -sign;
            }
            for (int i = k + 1; i < n; i++) {
                for (int j = k + 1; j < n; j++) {
                    m[i][j] = m[i][j].multiply(m[k][k]).subtract(m[i][k].multiply(m[k][j]))
                            .divide(previous);
                }
            }
            previous = m[k][k];
        }
        return sign == 1 ? m[n - 1][n - 1] : m[n - 1][n - 1].negate();
    }
}
