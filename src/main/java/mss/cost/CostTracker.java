package mss.cost;

import java.util.Objects;

/**
 * Compteur de coût d'un traitement (SEL 4.3 : coût total = somme des poids des actions
 * exécutées). Le détail par action, nécessaire au bilan, sera ajouté en DEV V4.
 */
public final class CostTracker {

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
}
