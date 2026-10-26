package mss;

import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

import mss.component.InputManager;
import mss.component.InputMode;
import mss.component.OutputManager;
import mss.computer.Computer;
import mss.exception.CsvFormatException;
import mss.exception.InvalidMatrixException;
import mss.exception.InvalidOperationException;
import mss.operation.Addition;
import mss.operation.Mirror;
import mss.operation.OperationResult;
import mss.operation.Rotation;
import mss.treatment.InputMatrix;
import mss.treatment.Treatment;
import mss.treatment.TreatmentResult;

/**
 * Superviseur du système : prépare les traitements et les fait exécuter par les ordinateurs.
 * En DEV V1, il exécute une démonstration fixe; les menus de la console arrivent en DEV V3.
 */
public final class Mss {

    private static final String MATRIX_A = "A";
    private static final String MATRIX_B = "B";
    private static final int DEMO_ROTATIONS = 2;

    private final List<Computer> computers;

    /**
     * Crée le superviseur.
     *
     * @param computers ordinateurs disponibles, au moins un
     */
    public Mss(List<Computer> computers) {
        Objects.requireNonNull(computers, "computers");
        if (computers.isEmpty()) {
            throw new IllegalArgumentException("Au moins un ordinateur est requis");
        }
        this.computers = List.copyOf(computers);
    }

    /**
     * Démonstration DEV V1 : A est lue dans un CSV, B est générée (4x4), puis la séquence
     * addition A + B, deux rotations de A et effet miroir de B s'exécute sur chaque ordinateur.
     *
     * @param csvPath fichier CSV de la matrice A, non nul
     * @return un résultat par ordinateur, dans l'ordre des ordinateurs
     * @throws CsvFormatException        si le fichier CSV est mal formé
     * @throws InvalidMatrixException    si la matrice A est invalide
     * @throws InvalidOperationException si la séquence est refusée
     */
    public List<TreatmentResult> runDemo(Path csvPath)
            throws CsvFormatException, InvalidMatrixException, InvalidOperationException {
        InputManager input = computers.get(0).inputManager();
        InputMatrix matrixA = new InputMatrix(MATRIX_A, input.readCsv(csvPath), InputMode.CSV);
        InputMatrix matrixB = new InputMatrix(MATRIX_B,
                input.generateRandom(matrixA.matrix().size()), InputMode.RANDOM);
        Treatment treatment = new Treatment(List.of(matrixA, matrixB), List.of(
                new Addition(List.of(MATRIX_A, MATRIX_B)),
                new Rotation(MATRIX_A, DEMO_ROTATIONS),
                new Mirror(MATRIX_B)));
        return computers.stream().map(computer -> runAndReport(treatment, computer)).toList();
    }

    private static TreatmentResult runAndReport(Treatment treatment, Computer computer) {
        OutputManager output = computer.outputManager();
        output.showMessage("");
        output.showMessage("=== " + computer + " ===");
        TreatmentResult result = treatment.runOn(computer);
        for (InputMatrix input : result.inputs()) {
            output.showMatrix("Matrice " + input.id() + " (" + input.mode().label() + ")",
                    input.matrix());
        }
        for (OperationResult operation : result.results()) {
            output.showMatrix("Résultat - " + operation.operation().describe(),
                    operation.result());
        }
        output.showMessage("Coût total : " + result.totalCost());
        return result;
    }
}
