package mss.weight;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

import mss.exception.InvalidWeightException;

/**
 * Table immuable des poids d'un composant : une valeur entière de 1 à 15 par action prise en
 * charge (SEL 4.3). Une action absente de la table n'est pas prise en charge.
 *
 * @param <A> type énuméré des actions du composant
 */
public final class WeightTable<A extends Enum<A>> {

    /** Poids minimal autorisé. */
    public static final int MIN_WEIGHT = 1;

    /** Poids maximal autorisé. */
    public static final int MAX_WEIGHT = 15;

    private final Map<A, Integer> weights;

    /**
     * Crée la table.
     *
     * @param weights poids par action, non nul; la table est copiée
     * @throws InvalidWeightException si un poids est nul ou hors de l'intervalle [1, 15]
     */
    public WeightTable(Map<A, Integer> weights) {
        Objects.requireNonNull(weights, "weights");
        for (Map.Entry<A, Integer> entry : weights.entrySet()) {
            Objects.requireNonNull(entry.getKey(), "action");
            if (entry.getValue() == null || !isValidWeight(entry.getValue())) {
                throw new InvalidWeightException("Poids invalide pour " + entry.getKey()
                        + " : un entier de " + MIN_WEIGHT + " à " + MAX_WEIGHT + " est attendu");
            }
        }
        this.weights = Collections.unmodifiableMap(new TreeMap<>(weights));
    }

    /**
     * Indique si un poids respecte l'intervalle autorisé.
     *
     * @param weight valeur à vérifier
     * @return vrai si 1 &lt;= weight &lt;= 15
     */
    public static boolean isValidWeight(int weight) {
        return weight >= MIN_WEIGHT && weight <= MAX_WEIGHT;
    }

    /**
     * Indique si l'action est prise en charge.
     *
     * @param action action, non nulle
     * @return vrai si un poids est défini pour elle
     */
    public boolean supports(A action) {
        return weights.containsKey(Objects.requireNonNull(action, "action"));
    }

    /**
     * Indique si toutes les actions sont prises en charge.
     *
     * @param actions actions à vérifier, non nulles
     * @return vrai si chacune a un poids
     */
    public boolean supportsAll(Collection<A> actions) {
        return weights.keySet().containsAll(actions);
    }

    /**
     * Indique si au moins une des actions est prise en charge.
     *
     * @param actions actions à vérifier, non nulles
     * @return vrai si l'une d'elles a un poids
     */
    public boolean supportsAny(Collection<A> actions) {
        return actions.stream().anyMatch(weights::containsKey);
    }

    /**
     * Retourne le poids d'une action.
     *
     * @param action action, non nulle
     * @return le poids
     * @throws IllegalStateException si l'action n'est pas prise en charge
     */
    public int weightOf(A action) {
        Integer weight = weights.get(Objects.requireNonNull(action, "action"));
        if (weight == null) {
            throw new IllegalStateException("Action non prise en charge : " + action);
        }
        return weight;
    }

    /**
     * Retourne les poids, triés dans l'ordre de déclaration des actions.
     *
     * @return une vue non modifiable
     */
    public Map<A, Integer> asMap() {
        return weights;
    }
}
