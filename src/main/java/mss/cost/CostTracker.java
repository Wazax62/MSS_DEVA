package mss.cost;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Compteur de coût d'un traitement : garde chaque action pondérée dans l'ordre d'exécution et
 * leur somme (SEL 4.3 : coût total = somme des poids des actions exécutées).
 */
public final class CostTracker {

    private final List<CostEntry> entries = new ArrayList<>();
    private int total;

    /**
     * Enregistre une action pondérée.
     *
     * @param componentName nom du composant, non nul
     * @param action        libellé de l'action, non nul
     * @param weight        poids de l'action, positif
     */
    public void record(String componentName, String action, int weight) {
        Objects.requireNonNull(componentName, "componentName");
        Objects.requireNonNull(action, "action");
        if (weight <= 0) {
            throw new IllegalArgumentException("Un poids doit être positif");
        }
        entries.add(new CostEntry(componentName, action, weight));
        total += weight;
    }

    /**
     * Retourne le coût cumulé.
     *
     * @return la somme des poids enregistrés
     */
    public int total() {
        return total;
    }

    /**
     * Retourne les actions enregistrées, dans l'ordre d'exécution.
     *
     * @return une vue non modifiable
     */
    public List<CostEntry> entries() {
        return Collections.unmodifiableList(entries);
    }
}
