package mss.component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.Random;

import mss.exception.CsvFormatException;
import mss.exception.InvalidMatrixException;
import mss.model.Matrix;
import mss.model.MatrixSize;
import mss.weight.WeightTable;

/**
 * Gestionnaire de saisie utilisé par Entrée1, Entrée2, Entrée3 et les gestionnaires
 * personnalisés.
 */
public final class StandardInputManager extends InputManager {

    /** Séparateur des valeurs dans un fichier CSV. */
    public static final String CSV_SEPARATOR = ";";

    /** Plus petite valeur générée aléatoirement. */
    public static final int RANDOM_MIN = -100;

    /** Plus grande valeur générée aléatoirement. */
    public static final int RANDOM_MAX = 100;

    private final Random random;

    /**
     * Crée le gestionnaire de saisie.
     *
     * @param name    nom unique, non vide
     * @param weights poids des huit actions
     * @param random  générateur utilisé pour les matrices aléatoires, non nul
     */
    public StandardInputManager(String name, WeightTable<InputAction> weights, Random random) {
        super(name, weights);
        this.random = Objects.requireNonNull(random, "random");
    }

    @Override
    protected Matrix doReadCsv(Path path) throws CsvFormatException, InvalidMatrixException {
        List<String> lines = readLines(path);
        if (lines.isEmpty()) {
            throw new CsvFormatException("Le fichier est vide");
        }
        int[][] values = new int[lines.size()][];
        for (int i = 0; i < lines.size(); i++) {
            values[i] = parseLine(lines.get(i), i + 1);
            if (values[i].length != values[0].length) {
                throw new CsvFormatException("Ligne " + (i + 1)
                        + " : nombre de valeurs différent de la première ligne");
            }
        }
        return Matrix.inputOf(values);
    }

    @Override
    protected Matrix doGenerateRandom(MatrixSize size) {
        int dimension = size.dimension();
        int[][] values = new int[dimension][dimension];
        for (int row = 0; row < dimension; row++) {
            for (int col = 0; col < dimension; col++) {
                values[row][col] = RANDOM_MIN + random.nextInt(RANDOM_MAX - RANDOM_MIN + 1);
            }
        }
        try {
            return Matrix.inputOf(values);
        } catch (InvalidMatrixException e) {
            throw new IllegalStateException("Taille générée invalide", e);
        }
    }

    private static List<String> readLines(Path path) throws CsvFormatException {
        try {
            return Files.readAllLines(path, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new CsvFormatException("Fichier illisible : " + path, e);
        }
    }

    private static int[] parseLine(String line, int lineNumber) throws CsvFormatException {
        if (line.isBlank()) {
            throw new CsvFormatException("Ligne " + lineNumber + " : les lignes vides sont "
                    + "interdites");
        }
        String[] cells = line.split(CSV_SEPARATOR, -1);
        int[] values = new int[cells.length];
        for (int i = 0; i < cells.length; i++) {
            try {
                values[i] = Integer.parseInt(cells[i].trim());
            } catch (NumberFormatException e) {
                throw new CsvFormatException("Ligne " + lineNumber + " : « " + cells[i].trim()
                        + " » n'est pas un entier", e);
            }
        }
        return values;
    }
}
