package mss.operation;

import static org.junit.jupiter.api.Assertions.assertEquals;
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

class DeterminantTest {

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
    void validate_matrice4x4_lanceException() {
        Determinant determinant = new Determinant("A");

        assertThrows(InvalidOperationException.class,
                () -> determinant.validate(Map.of("A", MatrixSize.FOUR)));
    }

    @Test
    void describe_uneMatrice_nommeLaMatrice() {
        assertEquals("Déterminant - Matrice A", new Determinant("A").describe());
    }
}
