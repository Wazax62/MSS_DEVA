package mss.report;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import mss.computer.Computer;
import mss.cost.CostSection;
import mss.operation.OperationResult;
import mss.operation.OperationType;
import mss.treatment.InputMatrix;
import mss.treatment.TreatmentResult;

/**
 * Bilan d'un traitement exécuté sur un ordinateur (SEL 4.11) : l'ordinateur et ses quatre
 * composants, les matrices d'entrée, le détail des actions pondérées et le résultat de chaque
 * opération, et le coût total.
 *
 * @param computer    ordinateur utilisé
 * @param inputs      matrices d'entrée
 * @param acquisition actions d'acquisition des matrices
 * @param operations  opérations de haut niveau, dans l'ordre d'exécution
 * @param export      actions d'enregistrement du bilan, si le contrôleur de sortie l'a fait
 * @param totalCost   coût total du traitement
 */
public record Report(ComputerInfo computer, List<InputMatrix> inputs, CostSection acquisition,
                     List<OperationReport> operations, Optional<CostSection> export,
                     int totalCost) {

    /**
     * Vérifie les parties et copie les listes.
     */
    public Report {
        Objects.requireNonNull(computer, "computer");
        Objects.requireNonNull(acquisition, "acquisition");
        Objects.requireNonNull(export, "export");
        inputs = List.copyOf(inputs);
        operations = List.copyOf(operations);
    }

    /**
     * Construit le bilan d'un traitement terminé. L'étape d'enregistrement du bilan, si elle
     * existe, doit déjà avoir été ajoutée au coût.
     *
     * @param result traitement exécuté, non nul
     * @return le bilan
     */
    public static Report of(TreatmentResult result) {
        Objects.requireNonNull(result, "result");
        List<CostSection> sections = result.tracker().sections();
        List<OperationResult> results = result.results();
        List<OperationReport> operations = new ArrayList<>();
        for (int i = 0; i < results.size(); i++) {
            OperationResult operation = results.get(i);
            operations.add(new OperationReport(operation.operation().describe(),
                    operation.operation().type(), operation, sections.get(i + 1)));
        }
        Optional<CostSection> export = sections.size() > results.size() + 1
                ? Optional.of(sections.get(sections.size() - 1)) : Optional.empty();
        return new Report(ComputerInfo.of(result.computer()), result.inputs(), sections.get(0),
                operations, export, result.totalCost());
    }

    /**
     * Identification de l'ordinateur et de ses quatre composants.
     *
     * @param name           nom de l'ordinateur
     * @param processingUnit nom de l'unité de traitement
     * @param memory         nom de la mémoire
     * @param inputManager   nom du gestionnaire de saisie
     * @param outputManager  nom du contrôleur de sortie
     */
    public record ComputerInfo(String name, String processingUnit, String memory,
                               String inputManager, String outputManager) {

        static ComputerInfo of(Computer computer) {
            return new ComputerInfo(computer.name(), computer.processingUnit().name(),
                    computer.memory().name(), computer.inputManager().name(),
                    computer.outputManager().name());
        }
    }

    /**
     * Une opération de haut niveau exécutée.
     *
     * @param description description de l'opération, par exemple « Addition - Matrices A et B »
     * @param type        type de l'opération
     * @param result      matrice ou valeur obtenue
     * @param costs       actions pondérées de l'opération, log de suivi compris
     */
    public record OperationReport(String description, OperationType type,
                                  OperationResult result, CostSection costs) {
    }
}
