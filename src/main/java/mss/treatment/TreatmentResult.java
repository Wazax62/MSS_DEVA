package mss.treatment;

import java.util.List;
import java.util.Objects;

import mss.computer.Computer;
import mss.cost.CostTracker;
import mss.operation.OperationResult;

/**
 * Données d'un traitement exécuté sur un ordinateur : la matière du bilan (SEL 4.11), mis en
 * forme par {@code mss.report}.
 *
 * @param computer ordinateur utilisé
 * @param inputs   matrices d'entrée
 * @param results  résultats, dans l'ordre d'exécution
 * @param tracker  actions pondérées et coût total
 */
public record TreatmentResult(Computer computer, List<InputMatrix> inputs,
                              List<OperationResult> results, CostTracker tracker) {

    /**
     * Vérifie les parties et copie les listes.
     */
    public TreatmentResult {
        Objects.requireNonNull(computer, "computer");
        Objects.requireNonNull(tracker, "tracker");
        inputs = List.copyOf(inputs);
        results = List.copyOf(results);
    }

    /**
     * Retourne le coût total du traitement.
     *
     * @return la somme des poids des actions exécutées
     */
    public int totalCost() {
        return tracker.total();
    }
}
