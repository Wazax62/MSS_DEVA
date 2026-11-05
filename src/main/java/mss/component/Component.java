package mss.component;

import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

import mss.cost.CostTracker;
import mss.exception.InvalidWeightException;
import mss.weight.WeightTable;

/**
 * Composant d'un ordinateur virtuel : un nom et une table de poids (SEL 4.2).
 * Chaque action publique d'un composant enregistre son poids avant de s'exécuter.
 *
 * @param <A> actions pondérées du composant
 */
public abstract class Component<A extends Enum<A> & ComponentAction> {

    private final String name;
    private final WeightTable<A> weights;

    /**
     * Crée le composant.
     *
     * @param name    nom unique parmi les composants de son type, non vide
     * @param weights poids des actions prises en charge, non nul
     */
    protected Component(String name, WeightTable<A> weights) {
        Objects.requireNonNull(name, "name");
        if (name.isBlank()) {
            throw new IllegalArgumentException("Le nom d'un composant ne peut pas être vide");
        }
        this.name = name;
        this.weights = Objects.requireNonNull(weights, "weights");
    }

    /**
     * Retourne le nom du composant.
     *
     * @return le nom
     */
    public String name() {
        return name;
    }

    /**
     * Retourne la table de poids.
     *
     * @return la table
     */
    public WeightTable<A> weights() {
        return weights;
    }

    /**
     * Retourne les poids des actions prises en charge, par libellé, dans l'ordre des actions.
     *
     * @return une nouvelle table libellé vers poids
     */
    public final Map<String, Integer> weightsByLabel() {
        Map<String, Integer> labels = new LinkedHashMap<>();
        weights.asMap().forEach((action, weight) -> labels.put(action.label(), weight));
        return labels;
    }

    /**
     * Retourne le type du composant.
     *
     * @return le type
     */
    public abstract ComponentType type();

    /**
     * Ajoute au coût le poids d'une action de ce composant.
     *
     * @param action  action exécutée, prise en charge par le composant
     * @param tracker compteur du traitement en cours, non nul
     */
    protected final void charge(A action, CostTracker tracker) {
        Objects.requireNonNull(tracker, "tracker");
        tracker.record(name, action.label(), weights.weightOf(action));
    }

    /**
     * Vérifie qu'une table définit un poids pour chacune des actions demandées. Statique pour
     * pouvoir être appelée dans l'appel au constructeur parent.
     *
     * @param <A>      actions du composant
     * @param name     nom du composant, pour le message d'erreur
     * @param weights  table à vérifier, non nulle
     * @param required actions obligatoires pour ce type de composant
     * @return la table, inchangée
     * @throws InvalidWeightException si une action n'a pas de poids
     */
    protected static <A extends Enum<A>> WeightTable<A> requireWeights(
            String name, WeightTable<A> weights, EnumSet<A> required) {
        Objects.requireNonNull(weights, "weights");
        if (!weights.supportsAll(required)) {
            EnumSet<A> missing = EnumSet.copyOf(required);
            missing.removeAll(weights.asMap().keySet());
            throw new InvalidWeightException("Poids manquants pour " + name + " : " + missing);
        }
        return weights;
    }

    @Override
    public String toString() {
        return name;
    }
}
