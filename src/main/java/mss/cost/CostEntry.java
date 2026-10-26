package mss.cost;

/**
 * Une action pondérée exécutée par un composant.
 *
 * @param componentName nom du composant, par exemple « UT1 »
 * @param action        libellé de l'action
 * @param weight        poids ajouté au coût
 */
public record CostEntry(String componentName, String action, int weight) {
}
