package mss.operation;

import java.util.List;

import mss.exception.InvalidOperationException;
import mss.model.Block2x2;
import mss.model.BlockDecomposer;
import mss.model.BlockPosition;
import mss.model.MatrixSize;

/**
 * Addition de deux à quatre matrices de même dimension (SEL 4.6.3).
 *
 * <p>Pour chaque position de bloc : les deux premiers blocs sont chargés, additionnés et le
 * résultat stocké; pour chaque matrice suivante, le résultat partiel est rechargé avec le bloc
 * suivant, puis additionné et stocké. L'UT ne tient jamais plus de deux blocs.
 */
public final class Addition extends HighLevelOperation {

    /** Nombre minimal de matrices. */
    public static final int MIN_MATRICES = 2;

    /** Nombre maximal de matrices. */
    public static final int MAX_MATRICES = 4;

    /**
     * Crée l'addition.
     *
     * @param inputIds identifiants de deux à quatre matrices
     * @throws InvalidOperationException si le nombre de matrices est hors de [2, 4]
     */
    public Addition(List<String> inputIds) throws InvalidOperationException {
        super(inputIds);
        if (inputIds.size() < MIN_MATRICES || inputIds.size() > MAX_MATRICES) {
            throw new InvalidOperationException("Une addition exige de " + MIN_MATRICES
                    + " à " + MAX_MATRICES + " matrices");
        }
    }

    @Override
    public OperationType type() {
        return OperationType.ADDITION;
    }

    @Override
    protected void validateSizes(List<MatrixSize> sizes) throws InvalidOperationException {
        requireSameSize(sizes);
    }

    @Override
    protected OperationResult compute(ExecutionContext context) {
        MatrixSize size = context.sizeOf(inputIds().get(0));
        String resultId = context.allocateTemporary(size);
        for (BlockPosition position : BlockDecomposer.blocksOf(size)) {
            addAt(context, position, resultId);
        }
        return OperationResult.ofMatrix(this, context.read(resultId));
    }

    private void addAt(ExecutionContext context, BlockPosition position, String resultId) {
        List<String> ids = inputIds();
        Block2x2 sum = context.processingUnit().add(
                context.loadBlock(ids.get(0), position),
                context.loadBlock(ids.get(1), position),
                context.tracker());
        context.storeBlock(resultId, position, sum);
        for (int i = MIN_MATRICES; i < ids.size(); i++) {
            sum = context.processingUnit().add(
                    context.loadBlock(resultId, position),
                    context.loadBlock(ids.get(i), position),
                    context.tracker());
            context.storeBlock(resultId, position, sum);
        }
    }
}
