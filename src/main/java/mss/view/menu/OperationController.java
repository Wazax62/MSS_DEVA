package mss.view.menu;

import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import mss.component.InputMode;
import mss.computer.Computer;
import mss.exception.CsvFormatException;
import mss.exception.InvalidMatrixException;
import mss.exception.InvalidOperationException;
import mss.model.Matrix;
import mss.model.MatrixSize;
import mss.operation.Addition;
import mss.operation.Determinant;
import mss.operation.HighLevelOperation;
import mss.operation.Mirror;
import mss.operation.Multiplication;
import mss.operation.OperationType;
import mss.operation.Rotation;
import mss.treatment.InputMatrix;
import mss.treatment.OperationBuilder;
import mss.view.Context;
import mss.view.Controller;
import mss.view.Option;

/**
 * Préparation d'un traitement manuel (UML : OperationController, SEL 4.4 et 4.6) : choix de
 * l'ordinateur, ajout des matrices d'entrée (CSV ou aléatoire), séquence ordonnée d'opérations,
 * puis lancement. Une opération invalide est refusée avec sa raison et n'est pas ajoutée.
 */
public final class OperationController extends Controller {

    private static final String CANCEL = "0";
    private static final String QUOTE = "\"";

    /**
     * Crée le contrôleur.
     *
     * @param context état partagé, non nul
     */
    public OperationController(Context context) {
        super(context);
    }

    @Override
    public void handleOutput() {
        io().println("Ordinateur : " + context().computer().map(Computer::toString)
                .orElse("aucun (choisissez-en un)"));
        List<InputMatrix> inputs = builder().inputs();
        io().println(inputs.isEmpty() ? "Matrices disponibles : aucune"
                : "Matrices disponibles :");
        inputs.forEach(input -> io().println("  " + input.id() + " - "
                + input.matrix().size().label() + ", " + input.mode().label()));
        showOperationList();
    }

    @Override
    protected List<Option> getOptions() {
        return List.of(
                new Option("Choisir l'ordinateur",
                        () -> views().showView(new LoadComputerView(context()))),
                new Option("Charger une matrice depuis un fichier CSV", this::loadCsvMatrix),
                new Option("Générer une matrice aléatoire", this::generateRandomMatrix),
                new Option("Ajouter une opération", this::askOperation),
                new Option("Lancer le traitement", this::openProcessingView));
    }

    @Override
    protected String backLabel() {
        return "Annuler le traitement";
    }

    @Override
    protected void goBack() {
        builder().clear();
        views().rollback();
    }

    private void showOperationList() {
        List<HighLevelOperation> operations = builder().operations();
        io().println(operations.isEmpty() ? "Séquence d'opérations : vide"
                : "Séquence d'opérations :");
        for (int i = 0; i < operations.size(); i++) {
            io().println("  " + (i + 1) + ". " + operations.get(i).describe());
        }
    }

    private void loadCsvMatrix() {
        Optional<Computer> computer = requireComputer();
        if (computer.isEmpty()) {
            return;
        }
        String path = io().readLine("Chemin du fichier CSV (0 pour annuler) : ").trim();
        if (path.startsWith(QUOTE) && path.endsWith(QUOTE) && path.length() > 1) {
            path = path.substring(1, path.length() - 1);
        }
        if (path.equals(CANCEL)) {
            return;
        }
        try {
            Matrix matrix = computer.get().inputManager().readCsv(Path.of(path));
            showAddedMatrix(builder().addMatrix(matrix, InputMode.CSV), matrix);
        } catch (CsvFormatException | InvalidMatrixException e) {
            io().error("chargement refusé. " + e.getMessage());
        } catch (InvalidPathException e) {
            io().error("chemin invalide : " + path);
        }
    }

    private void generateRandomMatrix() {
        Optional<Computer> computer = requireComputer();
        if (computer.isEmpty()) {
            return;
        }
        List<MatrixSize> sizes = new ArrayList<>(List.of(MatrixSize.values()));
        sizes.removeIf(MatrixSize::isResultOnly);
        io().println("Taille de la matrice :");
        for (int i = 0; i < sizes.size(); i++) {
            io().println((i + 1) + ". " + sizes.get(i).label());
        }
        io().println("0. Retour");
        int choice = io().readChoice(sizes.size());
        if (choice > 0) {
            Matrix matrix = computer.get().inputManager().generateRandom(sizes.get(choice - 1));
            showAddedMatrix(builder().addMatrix(matrix, InputMode.RANDOM), matrix);
        }
    }

    private void showAddedMatrix(String id, Matrix matrix) {
        io().println("Matrice " + id + " ajoutée (" + matrix.size().label() + ").");
    }

    private void askOperation() {
        if (builder().inputs().isEmpty()) {
            io().error("ajoutez d'abord au moins une matrice d'entrée.");
            return;
        }
        OperationType[] types = OperationType.values();
        io().println("Opération à ajouter :");
        for (int i = 0; i < types.length; i++) {
            io().println((i + 1) + ". " + types[i].label());
        }
        io().println("0. Retour");
        int choice = io().readChoice(types.length);
        if (choice == 0) {
            return;
        }
        try {
            Optional<HighLevelOperation> operation = askOperationInputs(types[choice - 1]);
            if (operation.isPresent()) {
                builder().addOperation(operation.get());
                io().println("Opération ajoutée : " + operation.get().describe());
            }
        } catch (InvalidOperationException e) {
            io().error("opération refusée. " + e.getMessage());
        }
    }

    private Optional<HighLevelOperation> askOperationInputs(OperationType type)
            throws InvalidOperationException {
        return switch (type) {
            case ADDITION -> askAddition();
            case MULTIPLICATION -> askMultiplication();
            case ROTATION -> askRotation();
            case MIRROR -> askMatrix("Matrice").map(Mirror::new);
            case DETERMINANT -> askMatrix("Matrice").map(Determinant::new);
        };
    }

    private Optional<HighLevelOperation> askMultiplication() {
        return askMatrix("Matrice de gauche").flatMap(left -> askMatrix("Matrice de droite")
                .map(right -> new Multiplication(left, right)));
    }

    private Optional<HighLevelOperation> askRotation() throws InvalidOperationException {
        Optional<String> id = askMatrix("Matrice");
        if (id.isEmpty()) {
            return Optional.empty();
        }
        int rotations = io().readInt("Nombre de rotations de 90° (entier strictement positif) : ",
                1, Integer.MAX_VALUE);
        return Optional.of(new Rotation(id.get(), rotations));
    }

    private Optional<HighLevelOperation> askAddition() throws InvalidOperationException {
        int count = io().readInt("Nombre de matrices à additionner (" + Addition.MIN_MATRICES
                + " à " + Addition.MAX_MATRICES + ") : ", Addition.MIN_MATRICES,
                Addition.MAX_MATRICES);
        List<String> ids = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            Optional<String> id = askMatrix("Matrice " + i);
            if (id.isEmpty()) {
                return Optional.empty();
            }
            ids.add(id.get());
        }
        return Optional.of(new Addition(ids));
    }

    private Optional<String> askMatrix(String label) {
        while (true) {
            String id = io().readLine(label + " (0 pour annuler) : ").trim()
                    .toUpperCase(Locale.ROOT);
            if (id.equals(CANCEL)) {
                return Optional.empty();
            }
            if (builder().hasMatrix(id)) {
                return Optional.of(id);
            }
            io().error("matrice inconnue : " + id);
        }
    }

    private void openProcessingView() {
        if (requireComputer().isEmpty()) {
            return;
        }
        if (builder().operations().isEmpty()) {
            io().error("ajoutez au moins une opération avant de lancer le traitement.");
            return;
        }
        views().showView(new ProcessingView(context()));
    }

    private Optional<Computer> requireComputer() {
        Optional<Computer> computer = context().computer();
        if (computer.isEmpty()) {
            io().error("choisissez d'abord l'ordinateur (option 1).");
        }
        return computer;
    }

    private OperationBuilder builder() {
        return context().currentOperationBuilder();
    }
}
