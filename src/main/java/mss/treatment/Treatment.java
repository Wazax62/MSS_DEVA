package mss.treatment;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import mss.component.MemoryBank;
import mss.computer.Computer;
import mss.cost.CostTracker;
import mss.exception.InvalidOperationException;
import mss.model.MatrixSize;
import mss.operation.ExecutionContext;
import mss.operation.HighLevelOperation;
import mss.operation.OperationResult;

/**
 * Charge de travail : des matrices d'entrée et une séquence ordonnée d'opérations de haut niveau.
 * Un même traitement peut s'exécuter sur plusieurs ordinateurs, chaque fois dans les mêmes
 * conditions (SEL 4.12 et 4.13).
 */
public final class Treatment {

    /** Titre de l'étape d'acquisition des matrices dans le détail des coûts. */
    public static final String ACQUISITION_TITLE = "Acquisition des matrices d'entrée";

    private final List<InputMatrix> inputs;
    private final List<HighLevelOperation> operations;

    /**
     * Crée et valide le traitement.
     *
     * @param inputs     matrices d'entrée, identifiants uniques, au moins une
     * @param operations opérations dans l'ordre d'exécution, au moins une
     * @throws InvalidOperationException si une opération est invalide pour ces entrées
     */
    public Treatment(List<InputMatrix> inputs, List<HighLevelOperation> operations)
            throws InvalidOperationException {
        Objects.requireNonNull(inputs, "inputs");
        Objects.requireNonNull(operations, "operations");
        if (inputs.isEmpty() || operations.isEmpty()) {
            throw new InvalidOperationException(
                    "Un traitement exige au moins une matrice et une opération");
        }
        Map<String, MatrixSize> available = indexSizes(inputs);
        for (HighLevelOperation operation : operations) {
            operation.validate(available);
        }
        this.inputs = List.copyOf(inputs);
        this.operations = List.copyOf(operations);
    }

    /**
     * Exécute le traitement sur un ordinateur : acquisition et stockage des entrées, puis chaque
     * opération dans l'ordre. La mémoire est vidée à la fin.
     *
     * @param computer ordinateur, non nul
     * @return les résultats et le coût
     */
    public TreatmentResult runOn(Computer computer) {
        Objects.requireNonNull(computer, "computer");
        MemoryBank bank = new MemoryBank();
        CostTracker tracker = new CostTracker();
        tracker.startSection(ACQUISITION_TITLE);
        for (InputMatrix input : inputs) {
            computer.inputManager().chargeAcquisition(input.mode(), input.matrix().size(),
                    tracker);
            computer.memory().storeMatrix(bank, input.id(), input.matrix(), tracker);
        }
        ExecutionContext context = new ExecutionContext(computer, bank, tracker);
        List<OperationResult> results = new ArrayList<>();
        for (HighLevelOperation operation : operations) {
            tracker.startSection(operation.describe());
            results.add(operation.execute(context));
        }
        bank.clear();
        return new TreatmentResult(computer, inputs, results, tracker);
    }

    /**
     * Retourne les matrices d'entrée.
     *
     * @return une liste non modifiable, dans l'ordre d'acquisition
     */
    public List<InputMatrix> inputs() {
        return inputs;
    }

    /**
     * Retourne les opérations de haut niveau.
     *
     * @return une liste non modifiable, dans l'ordre d'exécution
     */
    public List<HighLevelOperation> operations() {
        return operations;
    }

    private static Map<String, MatrixSize> indexSizes(List<InputMatrix> inputs)
            throws InvalidOperationException {
        Map<String, MatrixSize> sizes = new LinkedHashMap<>();
        for (InputMatrix input : inputs) {
            if (sizes.put(input.id(), input.matrix().size()) != null) {
                throw new InvalidOperationException(
                        "Identifiant de matrice en double : " + input.id());
            }
        }
        return sizes;
    }
}
