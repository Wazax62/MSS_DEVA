package mss.component;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Random;

import mss.TestFixtures;
import mss.cost.CostTracker;
import mss.model.Block2x2;
import org.junit.jupiter.api.Test;

class ProcessingUnitTest {

    private final ProcessingUnit ut1 =
            new ComponentFactory(new Random(TestFixtures.SEED)).predefinedProcessingUnits().get(0);
    private final CostTracker tracker = new CostTracker();
    private final Block2x2 block = new Block2x2(1, 2, 3, 4);

    @Test
    void add_deuxBlocs_retourneSommeEtCoute2() {
        Block2x2 sum = ut1.add(block, new Block2x2(10, 20, 30, 40), tracker);

        assertEquals(new Block2x2(11, 22, 33, 44), sum);
        assertEquals(2, tracker.total());
    }

    @Test
    void multiply_deuxBlocs_retourneProduitEtCoute7() {
        Block2x2 product = ut1.multiply(block, new Block2x2(5, 6, 7, 8), tracker);

        assertEquals(new Block2x2(19, 22, 43, 50), product);
        assertEquals(7, tracker.total());
    }

    @Test
    void rotate_bloc_tourneDansLeSensHoraire() {
        assertEquals(new Block2x2(3, 1, 4, 2), ut1.rotate(block, tracker));
        assertEquals(3, tracker.total());
    }

    @Test
    void swapColumns_bloc_echangeLesColonnes() {
        assertEquals(new Block2x2(2, 1, 4, 3), ut1.swapColumns(block, tracker));
        assertEquals(3, tracker.total());
    }

    @Test
    void determinant_blocSingulier_retourneZero() {
        assertEquals(0, ut1.determinant(new Block2x2(2, 4, 1, 2), tracker));
        assertEquals(6, tracker.total());
    }

    @Test
    void determinant_valeursNegatives_retourneDeterminant() {
        assertEquals(-2, ut1.determinant(block, tracker));
    }

    @Test
    void arithmetic_soustraction_retourneDifferenceEtCoute1() {
        assertEquals(-7, ut1.arithmetic(ArithmeticOperator.SUBTRACT, 3, 10, tracker));
        assertEquals(1, tracker.total());
    }

    @Test
    void arithmetic_depassement_lanceException() {
        assertThrows(ArithmeticException.class, () ->
                ut1.arithmetic(ArithmeticOperator.MULTIPLY, Integer.MAX_VALUE, 2, tracker));
    }
}
