package mss.operation;

import java.util.List;
import java.util.Objects;

import mss.exception.InvalidOperationException;
import mss.model.BlockDecomposer;
import mss.model.BlockPosition;
import mss.model.Matrix;
import mss.model.MatrixSize;

/**
 * Une ou plusieurs rotations successives de 90° dans le sens horaire (SEL 4.6.2). Chaque rotation
 * s'applique au résultat de la précédente, dans la même opération de haut niveau.
 *
 * <p>Tourner une matrice revient à tourner chaque bloc 2x2 (opération de bas niveau) et à le
 * replacer à sa position tournée (reconstruction logique, sans poids).
 */
public final class Rotation extends HighLevelOperation {

    /** Nombre de rotations quand le plan de test ne le précise pas. */
    public static final int DEFAULT_ROTATIONS = 1;

    private final int rotations;

    /**
     * Crée la rotation.
     *
     * @param inputId   identifiant de la matrice, non nul
     * @param rotations nombre de rotations de 90°, strictement positif
     * @throws InvalidOperationException si le nombre de rotations n'est pas positif
     */
    public Rotation(String inputId, int rotations) throws InvalidOperationException {
        super(List.of(Objects.requireNonNull(inputId, "inputId")));
        if (rotations <= 0) {
            throw new InvalidOperationException(
                    "Le nombre de rotations doit être un entier strictement positif");
        }
        this.rotations = rotations;
    }

    /**
     * Retourne le nombre de rotations demandées.
     *
     * @return le nombre de rotations de 90°
     */
    public int rotations() {
        return rotations;
    }

    @Override
    public OperationType type() {
        return OperationType.ROTATION;
    }

    @Override
    public String describe() {
        return super.describe() + " - " + rotations + " rotation(s) de 90°";
    }

    @Override
    protected void validateSizes(List<MatrixSize> sizes) {
        // Toutes les tailles d'entrée sont acceptées.
    }

    @Override
    protected Matrix compute(ExecutionContext context) {
        String sourceId = inputIds().get(0);
        MatrixSize size = context.sizeOf(sourceId);
        for (int i = 0; i < rotations; i++) {
            String targetId = context.allocateTemporary(size);
            rotateOnce(context, sourceId, targetId, size);
            sourceId = targetId;
        }
        return context.read(sourceId);
    }

    private static void rotateOnce(ExecutionContext context, String sourceId, String targetId,
                                   MatrixSize size) {
        int blocksPerSide = size.blocksPerSide();
        for (BlockPosition position : BlockDecomposer.blocksOf(size)) {
            context.storeBlock(targetId, position.rotatedClockwise(blocksPerSide),
                    context.processingUnit().rotate(
                            context.loadBlock(sourceId, position), context.tracker()));
        }
    }
}
