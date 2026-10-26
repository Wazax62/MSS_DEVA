package mss.model;

import java.util.Arrays;
import java.util.Objects;

import mss.exception.InvalidMatrixException;

/**
 * Matrice carrée d'entiers, immuable. Sa dimension est toujours une des tailles de
 * {@link MatrixSize}.
 */
public final class Matrix {

    private final int[][] values;
    private final MatrixSize size;

    private Matrix(int[][] values, MatrixSize size) {
        this.values = values;
        this.size = size;
    }

    /**
     * Crée une matrice de n'importe quelle taille reconnue, 1x1 comprise.
     *
     * @param values valeurs, ligne par ligne; le tableau est copié
     * @return la matrice
     * @throws InvalidMatrixException si le tableau n'est pas carré ou de taille non reconnue
     */
    public static Matrix of(int[][] values) throws InvalidMatrixException {
        Objects.requireNonNull(values, "values");
        MatrixSize size = MatrixSize.fromDimension(values.length)
                .orElseThrow(() -> new InvalidMatrixException(
                        "Dimension non autorisée : " + values.length + " lignes"));
        for (int[] row : values) {
            if (row == null || row.length != values.length) {
                throw new InvalidMatrixException("La matrice n'est pas carrée");
            }
        }
        return new Matrix(deepCopy(values), size);
    }

    /**
     * Crée une matrice d'entrée : mêmes règles que {@link #of(int[][])}, sans la taille 1x1.
     *
     * @param values valeurs, ligne par ligne; le tableau est copié
     * @return la matrice
     * @throws InvalidMatrixException si la matrice n'est pas une matrice d'entrée valide
     */
    public static Matrix inputOf(int[][] values) throws InvalidMatrixException {
        Matrix matrix = of(values);
        if (!matrix.size.isInputSize()) {
            throw new InvalidMatrixException(
                    "Taille d'entrée non autorisée : 2x2, 4x4, 8x8 ou 16x16 attendue");
        }
        return matrix;
    }

    /**
     * Crée une matrice 1x1, utilisée pour présenter un déterminant.
     *
     * @param value la valeur unique
     * @return la matrice 1x1
     */
    public static Matrix single(int value) {
        return new Matrix(new int[][] {{value}}, MatrixSize.ONE);
    }

    /**
     * Retourne la taille de la matrice.
     *
     * @return la taille
     */
    public MatrixSize size() {
        return size;
    }

    /**
     * Retourne une valeur de la matrice.
     *
     * @param row ligne, à partir de 0
     * @param col colonne, à partir de 0
     * @return la valeur
     */
    public int get(int row, int col) {
        return values[row][col];
    }

    /**
     * Extrait un bloc 2x2.
     *
     * @param position position du bloc, non nulle
     * @return le bloc
     */
    public Block2x2 blockAt(BlockPosition position) {
        Objects.requireNonNull(position, "position");
        int row = position.firstRow();
        int col = position.firstCol();
        return new Block2x2(values[row][col], values[row][col + 1],
                values[row + 1][col], values[row + 1][col + 1]);
    }

    /**
     * Retourne une copie des valeurs.
     *
     * @return un nouveau tableau, ligne par ligne
     */
    public int[][] toArray() {
        return deepCopy(values);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Matrix)) {
            return false;
        }
        return Arrays.deepEquals(values, ((Matrix) other).values);
    }

    @Override
    public int hashCode() {
        return Arrays.deepHashCode(values);
    }

    @Override
    public String toString() {
        return Arrays.deepToString(values);
    }

    private static int[][] deepCopy(int[][] source) {
        int[][] copy = new int[source.length][];
        for (int i = 0; i < source.length; i++) {
            copy[i] = source[i].clone();
        }
        return copy;
    }
}
