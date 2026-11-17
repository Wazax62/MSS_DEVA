package mss.cost;

import java.util.List;
import java.util.Objects;

/**
 * Actions pondérées d'une étape du traitement : l'acquisition des matrices, une opération de
 * haut niveau ou l'enregistrement du bilan.
 *
 * @param title titre de l'étape
 * @param lines actions de l'étape, dans l'ordre de première exécution
 */
public record CostSection(String title, List<ActionLine> lines) {

    /**
     * Vérifie les parties et copie la liste.
     */
    public CostSection {
        Objects.requireNonNull(title, "title");
        lines = List.copyOf(lines);
    }

    /**
     * Retourne le coût de l'étape.
     *
     * @return la somme des coûts de ses actions
     */
    public long total() {
        return lines.stream().mapToLong(ActionLine::cost).sum();
    }
}
