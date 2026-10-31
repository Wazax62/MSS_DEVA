package mss.operation;

import java.util.List;
import java.util.Objects;

import mss.exception.InvalidOperationException;
import mss.model.Block2x2;
import mss.model.BlockPosition;
import mss.model.Matrix;
import mss.model.MatrixSize;

/**
 * Déterminant d'une matrice. Le résultat est une matrice 1x1.
 *
 * <p>DEV V2 ne prend en charge que les matrices 2x2 : le bloc est chargé, l'UT calcule son
 * déterminant, puis le résultat 1x1 est stocké en mémoire. Les tailles supérieures (développement
 * de Laplace) restent à faire.
 */
public final class Determinant extends HighLevelOperation {

    /**
     * Crée le déterminant.
     *
     * @param inputId identifiant de la matrice, non nul
     */
    public Determinant(String inputId) {
        super(List.of(Objects.requireNonNull(inputId, "inputId")));
    }

    @Override
    public OperationType type() {
        return OperationType.DETERMINANT;
    }

    @Override
    protected void validateSizes(List<MatrixSize> sizes) throws InvalidOperationException {
        if (sizes.get(0) != MatrixSize.TWO) {
            throw new InvalidOperationException(
                    "Le déterminant n'est pris en charge que pour une matrice 2x2");
        }
    }

    @Override
    protected Matrix compute(ExecutionContext context) {
        Block2x2 block = context.loadBlock(inputIds().get(0), new BlockPosition(0, 0));
        int value = context.processingUnit().determinant(block, context.tracker());
        String resultId = context.storeNewMatrix(Matrix.single(value));
        return context.read(resultId);
    }
}
