package mss.component;

import java.math.BigInteger;

import mss.model.Block2x2;
import mss.weight.WeightTable;

/**
 * Unité de traitement utilisée par UT1, UT2, UT3 et les UT personnalisées. Elles ne diffèrent
 * que par leurs poids (SEL 4.2).
 */
public final class StandardProcessingUnit extends ProcessingUnit {

    /**
     * Crée l'unité de traitement.
     *
     * @param name    nom unique, non vide
     * @param weights poids des six actions
     */
    public StandardProcessingUnit(String name, WeightTable<ProcessingUnitAction> weights) {
        super(name, weights);
    }

    @Override
    protected Block2x2 computeAdd(Block2x2 left, Block2x2 right) {
        return new Block2x2(
                Math.addExact(left.topLeft(), right.topLeft()),
                Math.addExact(left.topRight(), right.topRight()),
                Math.addExact(left.bottomLeft(), right.bottomLeft()),
                Math.addExact(left.bottomRight(), right.bottomRight()));
    }

    @Override
    protected Block2x2 computeMultiply(Block2x2 left, Block2x2 right) {
        return new Block2x2(
                productCell(left, right, 0, 0),
                productCell(left, right, 0, 1),
                productCell(left, right, 1, 0),
                productCell(left, right, 1, 1));
    }

    @Override
    protected Block2x2 computeRotate(Block2x2 block) {
        return new Block2x2(block.bottomLeft(), block.topLeft(),
                block.bottomRight(), block.topRight());
    }

    @Override
    protected Block2x2 computeSwapColumns(Block2x2 block) {
        return new Block2x2(block.topRight(), block.topLeft(),
                block.bottomRight(), block.bottomLeft());
    }

    @Override
    protected BigInteger computeDeterminant(Block2x2 block) {
        BigInteger diagonal = BigInteger.valueOf(block.topLeft())
                .multiply(BigInteger.valueOf(block.bottomRight()));
        BigInteger antiDiagonal = BigInteger.valueOf(block.topRight())
                .multiply(BigInteger.valueOf(block.bottomLeft()));
        return diagonal.subtract(antiDiagonal);
    }

    private static int productCell(Block2x2 left, Block2x2 right, int row, int col) {
        return Math.addExact(
                Math.multiplyExact(left.get(row, 0), right.get(0, col)),
                Math.multiplyExact(left.get(row, 1), right.get(1, col)));
    }
}
