package mss.component;

import java.io.PrintStream;
import java.util.Objects;
import java.util.Optional;

import mss.model.Matrix;
import mss.weight.WeightTable;

/**
 * Contrôleur de sortie en console, utilisé par Sortie1, Sortie2, Sortie3 et les contrôleurs
 * personnalisés.
 */
public final class ConsoleOutputManager extends OutputManager {

    private static final String INDENT = "    ";

    private final PrintStream out;
    private final PrintStream err;

    /**
     * Crée le contrôleur sur la sortie standard.
     *
     * @param name         nom unique, non vide
     * @param weights      poids des actions prises en charge
     * @param exportFormat format d'enregistrement du bilan, ou {@code null}
     */
    public ConsoleOutputManager(String name, WeightTable<OutputAction> weights,
                                ExportFormat exportFormat) {
        this(name, weights, exportFormat, System.out);
    }

    /**
     * Crée le contrôleur sur un flux donné (utile pour les tests).
     *
     * @param name         nom unique, non vide
     * @param weights      poids des actions prises en charge
     * @param exportFormat format d'enregistrement du bilan, ou {@code null}
     * @param out          flux de sortie, non nul; reçoit aussi les erreurs
     */
    public ConsoleOutputManager(String name, WeightTable<OutputAction> weights,
                                ExportFormat exportFormat, PrintStream out) {
        super(name, weights, exportFormat);
        this.out = Objects.requireNonNull(out, "out");
        this.err = out == System.out ? System.err : out;
    }

    @Override
    protected void doShowLog(String line, Optional<Matrix> matrix) {
        out.println(line);
        matrix.ifPresent(this::printMatrix);
    }

    @Override
    protected void doShowMessage(String message) {
        out.println(message);
    }

    @Override
    protected void doShowMatrix(String title, Matrix matrix) {
        out.println(title);
        printMatrix(matrix);
    }

    @Override
    protected void doShowError(String message) {
        err.println("Erreur : " + message);
    }

    private void printMatrix(Matrix matrix) {
        int dimension = matrix.size().dimension();
        int width = cellWidth(matrix);
        for (int row = 0; row < dimension; row++) {
            StringBuilder line = new StringBuilder(INDENT);
            for (int col = 0; col < dimension; col++) {
                line.append(String.format("%" + width + "d ", matrix.get(row, col)));
            }
            out.println(line.toString().stripTrailing());
        }
    }

    private static int cellWidth(Matrix matrix) {
        int dimension = matrix.size().dimension();
        int width = 1;
        for (int row = 0; row < dimension; row++) {
            for (int col = 0; col < dimension; col++) {
                width = Math.max(width, String.valueOf(matrix.get(row, col)).length());
            }
        }
        return width;
    }
}
