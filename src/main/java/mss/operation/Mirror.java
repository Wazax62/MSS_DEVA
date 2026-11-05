package mss.operation;

import java.util.List;
import java.util.Objects;

import mss.model.BlockDecomposer;
import mss.model.BlockPosition;
import mss.model.MatrixSize;

/**
 * Effet miroir horizontal : inversion de l'ordre des colonnes (SEL 4.6.4).
 *
 * <p>Chaque bloc 2x2 voit ses colonnes permutées (opération de bas niveau) puis est replacé à sa
 * position symétrique (reconstruction logique, sans poids).
 */
public final class Mirror extends HighLevelOperation {

    /**
     * Crée l'effet miroir.
     *
     * @param inputId identifiant de la matrice, non nul
     */
    public Mirror(String inputId) {
        super(List.of(Objects.requireNonNull(inputId, "inputId")));
    }

    @Override
    public OperationType type() {
        return OperationType.MIRROR;
    }

    @Override
    protected void validateSizes(List<MatrixSize> sizes) {
        // Toutes les tailles d'entrée sont acceptées.
    }

    @Override
    protected OperationResult compute(ExecutionContext context) {
        String sourceId = inputIds().get(0);
        MatrixSize size = context.sizeOf(sourceId);
        String targetId = context.allocateTemporary(size);
        int blocksPerSide = size.blocksPerSide();
        for (BlockPosition position : BlockDecomposer.blocksOf(size)) {
            context.storeBlock(targetId, position.mirroredHorizontally(blocksPerSide),
                    context.processingUnit().swapColumns(
                            context.loadBlock(sourceId, position), context.tracker()));
        }
        return OperationResult.ofMatrix(this, context.read(targetId));
    }
}
