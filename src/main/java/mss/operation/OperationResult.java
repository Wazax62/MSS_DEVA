package mss.operation;

import java.math.BigInteger;
import java.util.Objects;
import java.util.Optional;

import mss.model.Matrix;

/**
 * Résultat d'une opération de haut niveau : une matrice (addition, multiplication, rotation,
 * effet miroir) ou une valeur entière exacte (déterminant, SEL 4.6.1 et 4.11).
 */
public final class OperationResult {

    private final HighLevelOperation operation;
    private final Matrix matrix;
    private final BigInteger value;

    private OperationResult(HighLevelOperation operation, Matrix matrix, BigInteger value) {
        this.operation = Objects.requireNonNull(operation, "operation");
        this.matrix = matrix;
        this.value = value;
    }

    /**
     * Crée un résultat matriciel.
     *
     * @param operation opération exécutée, non nulle
     * @param matrix    matrice obtenue, non nulle
     * @return le résultat
     */
    public static OperationResult ofMatrix(HighLevelOperation operation, Matrix matrix) {
        return new OperationResult(operation, Objects.requireNonNull(matrix, "matrix"), null);
    }

    /**
     * Crée un résultat sous forme de valeur entière.
     *
     * @param operation opération exécutée, non nulle
     * @param value     valeur obtenue, non nulle
     * @return le résultat
     */
    public static OperationResult ofValue(HighLevelOperation operation, BigInteger value) {
        return new OperationResult(operation, null, Objects.requireNonNull(value, "value"));
    }

    /**
     * Retourne l'opération exécutée.
     *
     * @return l'opération
     */
    public HighLevelOperation operation() {
        return operation;
    }

    /**
     * Retourne la matrice obtenue.
     *
     * @return la matrice, ou vide pour un déterminant
     */
    public Optional<Matrix> matrix() {
        return Optional.ofNullable(matrix);
    }

    /**
     * Retourne la valeur obtenue.
     *
     * @return la valeur, ou vide pour une opération matricielle
     */
    public Optional<BigInteger> value() {
        return Optional.ofNullable(value);
    }
}
