package mss.operation;

import java.util.List;
import java.util.Objects;

import mss.exception.InvalidOperationException;
import mss.model.Block2x2;
import mss.model.BlockDecomposer;
import mss.model.BlockPosition;
import mss.model.MatrixSize;

/**
 * Multiplication de deux matrices de même dimension : gauche x droite (SEL 4.6.5, annexe A).
 * L'ordre des matrices compte.
 *
 * <p>Pour chaque bloc résultat (i, j), il faut additionner les produits des blocs gauche (i, k)
 * et droite (k, j). Comme l'UT ne tient jamais plus de deux blocs, chaque produit est stocké en
 * mémoire; chaque produit suivant est stocké dans un espace de travail, puis rechargé avec le
 * résultat partiel pour être additionné et stocké.
 */
public final class Multiplication extends HighLevelOperation {

    private static final int MATRIX_COUNT = 2;

    /**
     * Crée la multiplication.
     *
     * @param leftId  identifiant de la matrice de gauche, non nul
     * @param rightId identifiant de la matrice de droite, non nul
     */
    public Multiplication(String leftId, String rightId) {
        super(List.of(Objects.requireNonNull(leftId, "leftId"),
                Objects.requireNonNull(rightId, "rightId")));
    }

    @Override
    public OperationType type() {
        return OperationType.MULTIPLICATION;
    }

    @Override
    protected void validateSizes(List<MatrixSize> sizes) throws InvalidOperationException {
        if (sizes.size() != MATRIX_COUNT) {
            throw new InvalidOperationException("Une multiplication exige deux matrices");
        }
        requireSameSize(sizes);
    }

    @Override
    protected OperationResult compute(ExecutionContext context) {
        MatrixSize size = context.sizeOf(inputIds().get(0));
        String resultId = context.allocateTemporary(size);
        String scratchId = context.allocateTemporary(size);
        for (BlockPosition target : BlockDecomposer.blocksOf(size)) {
            multiplyAt(context, target, size.blocksPerSide(), resultId, scratchId);
        }
        return OperationResult.ofMatrix(this, context.read(resultId));
    }

    private void multiplyAt(ExecutionContext context, BlockPosition target, int blocksPerSide,
                            String resultId, String scratchId) {
        storeProduct(context, target, 0, resultId);
        for (int k = 1; k < blocksPerSide; k++) {
            storeProduct(context, target, k, scratchId);
            Block2x2 sum = context.processingUnit().add(
                    context.loadBlock(resultId, target),
                    context.loadBlock(scratchId, target),
                    context.tracker());
            context.storeBlock(resultId, target, sum);
        }
    }

    private void storeProduct(ExecutionContext context, BlockPosition target, int k,
                              String destinationId) {
        Block2x2 product = context.processingUnit().multiply(
                context.loadBlock(inputIds().get(0), new BlockPosition(target.blockRow(), k)),
                context.loadBlock(inputIds().get(1), new BlockPosition(k, target.blockCol())),
                context.tracker());
        context.storeBlock(destinationId, target, product);
    }
}
