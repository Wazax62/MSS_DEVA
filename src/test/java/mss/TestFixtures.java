package mss;

import java.util.List;
import java.util.Random;

import mss.component.ComponentFactory;
import mss.computer.Computer;
import mss.computer.ComputerFactory;
import mss.exception.InvalidMatrixException;
import mss.model.Matrix;

/**
 * Données partagées par les tests.
 */
public final class TestFixtures {

    /** Graine fixe pour des matrices aléatoires reproductibles. */
    public static final long SEED = 42L;

    /** Matrice A de l'annexe A de la SEL. */
    public static final int[][] SEL_MATRIX_A = {
        {1, 2, 1, 0},
        {0, 1, 2, 1},
        {1, 0, 1, 2},
        {2, 1, 0, 1},
    };

    /** Matrice B de l'annexe A de la SEL. */
    public static final int[][] SEL_MATRIX_B = {
        {1, 0, 2, 1},
        {2, 1, 0, 1},
        {1, 2, 1, 0},
        {0, 1, 2, 1},
    };

    private TestFixtures() {
    }

    /**
     * Crée une matrice remplie de 1, 2, 3... ligne par ligne.
     *
     * @param dimension nombre de lignes
     * @return la matrice
     */
    public static Matrix sequential(int dimension) {
        int[][] values = new int[dimension][dimension];
        for (int row = 0; row < dimension; row++) {
            for (int col = 0; col < dimension; col++) {
                values[row][col] = row * dimension + col + 1;
            }
        }
        return matrix(values);
    }

    /**
     * Crée une matrice sans exception vérifiée.
     *
     * @param values valeurs valides
     * @return la matrice
     */
    public static Matrix matrix(int[][] values) {
        try {
            return Matrix.of(values);
        } catch (InvalidMatrixException e) {
            throw new IllegalArgumentException(e);
        }
    }

    /**
     * Crée les trois ordinateurs prédéfinis.
     *
     * @return Ordinateur1, Ordinateur2, Ordinateur3
     */
    public static List<Computer> predefinedComputers() {
        return new ComputerFactory().predefinedComputers(
                new ComponentFactory(new Random(SEED)));
    }
}
