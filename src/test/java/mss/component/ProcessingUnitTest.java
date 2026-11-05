package mss.component;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigInteger;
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
        assertEquals(BigInteger.ZERO, ut1.determinant(new Block2x2(2, 4, 1, 2), tracker));
        assertEquals(6, tracker.total());
    }

    @Test
    void determinant_valeursNegatives_retourneDeterminant() {
        assertEquals(BigInteger.valueOf(-2), ut1.determinant(block, tracker));
    }

    @Test
    void arithmetic_soustraction_retourneDifferenceEtCoute1() {
        assertEquals(BigInteger.valueOf(-7), ut1.arithmetic(ArithmeticOperator.SUBTRACT,
                BigInteger.valueOf(3), BigInteger.TEN, tracker));
        assertEquals(1, tracker.total());
    }

    @Test
    void arithmetic_produitAuDelaDUnLong_resultatExact() {
        BigInteger big = BigInteger.valueOf(Long.MAX_VALUE);

        BigInteger product = ut1.arithmetic(ArithmeticOperator.MULTIPLY, big, big, tracker);

        assertEquals(big.pow(2), product);
    }

    @Test
    void determinant_blocAvecValeursExtremes_resultatExact() {
        Block2x2 extreme = new Block2x2(Integer.MIN_VALUE, Integer.MAX_VALUE,
                Integer.MAX_VALUE, Integer.MIN_VALUE);
        BigInteger min = BigInteger.valueOf(Integer.MIN_VALUE);
        BigInteger max = BigInteger.valueOf(Integer.MAX_VALUE);

        assertEquals(min.pow(2).subtract(max.pow(2)), ut1.determinant(extreme, tracker));
    }
}
