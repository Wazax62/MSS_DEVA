package mss.cost;

import java.util.Objects;

/**
 * Ligne du détail des actions pondérées (SEL 4.11) : une action d'un composant, le nombre de
 * fois où elle a été exécutée et son poids unitaire.
 *
 * @param component  nom du composant qui a exécuté l'action
 * @param action     libellé de l'action
 * @param executions nombre d'exécutions, positif
 * @param unitWeight poids d'une exécution
 */
public record ActionLine(String component, String action, int executions, int unitWeight) {

    /**
     * Vérifie les parties.
     */
    public ActionLine {
        Objects.requireNonNull(component, "component");
        Objects.requireNonNull(action, "action");
        if (executions <= 0 || unitWeight <= 0) {
            throw new IllegalArgumentException(
                    "Nombre d'exécutions et poids doivent être positifs");
        }
    }

    /**
     * Retourne le coût de la ligne.
     *
     * @return exécutions x poids unitaire
     */
    public long cost() {
        return (long) executions * unitWeight;
    }
}
