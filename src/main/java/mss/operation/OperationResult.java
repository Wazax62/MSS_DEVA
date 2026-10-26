package mss.operation;

import java.util.Objects;

import mss.model.Matrix;

/**
 * Résultat d'une opération de haut niveau.
 *
 * @param operation opération exécutée
 * @param result    matrice obtenue (1x1 pour un déterminant)
 */
public record OperationResult(HighLevelOperation operation, Matrix result) {

    /**
     * Vérifie que les deux parties sont présentes.
     */
    public OperationResult {
        Objects.requireNonNull(operation, "operation");
        Objects.requireNonNull(result, "result");
    }
}
