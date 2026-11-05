package mss.component;

import java.io.PrintStream;
import java.math.BigInteger;
import java.util.Objects;

import mss.model.Matrix;
import mss.weight.WeightTable;

/**
 * Contrôleur de sortie en console, utilisé par Sortie1, Sortie2, Sortie3 et les contrôleurs
 * personnalisés.
 */
public final class ConsoleOutputManager extends OutputManager {

    private static final String INDENT = "    ";

    private final PrintStream out;

    /**
     * Crée le contrôleur sur un flux donné : la console, ou un flux de test.
     *
     * @param name         nom unique, non vide
     * @param weights      poids des actions prises en charge
     * @param exportFormat format d'enregistrement du bilan, ou {@code null}
     * @param out          flux de sortie, non nul
     */
    public ConsoleOutputManager(String name, WeightTable<OutputAction> weights,
                                ExportFormat exportFormat, PrintStream out) {
        super(name, weights, exportFormat);
        this.out = Objects.requireNonNull(out, "out");
    }

    @Override
    protected void doShowLog(String line) {
        out.println(line);
    }

    @Override
    protected void doShowLogMatrix(Matrix matrix) {
        printMatrix(matrix);
    }

    @Override
    protected void doShowLogValue(BigInteger value) {
        out.println(INDENT + value);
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
