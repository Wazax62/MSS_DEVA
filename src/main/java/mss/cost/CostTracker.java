package mss.cost;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Compteur de coût d'un traitement (SEL 4.3 : coût total = somme des poids des actions
 * exécutées). Il garde aussi le détail par étape et par action, nécessaire au bilan (SEL 4.11).
 */
public final class CostTracker {

    private static final String DEFAULT_TITLE = "Actions pondérées";
    private static final char SEPARATOR = '\u0000';

    private final List<Step> steps = new ArrayList<>();
    private int total;

    /**
     * Ouvre une nouvelle étape : les actions enregistrées ensuite lui sont rattachées.
     *
     * @param title titre de l'étape, non nul
     */
    public void startSection(String title) {
        steps.add(new Step(Objects.requireNonNull(title, "title")));
    }

    /**
     * Enregistre une action pondérée dans l'étape courante.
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
        if (steps.isEmpty()) {
            startSection(DEFAULT_TITLE);
        }
        steps.get(steps.size() - 1).add(componentName, action, weight);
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
     * Retourne le détail des étapes, dans l'ordre où elles ont été ouvertes.
     *
     * @return une copie des étapes
     */
    public List<CostSection> sections() {
        return steps.stream().map(Step::toSection).toList();
    }

    /** Étape en cours de construction : les actions identiques sont regroupées. */
    private static final class Step {

        private final String title;
        private final Map<String, Counter> counters = new LinkedHashMap<>();

        Step(String title) {
            this.title = title;
        }

        void add(String component, String action, int weight) {
            counters.computeIfAbsent(component + SEPARATOR + action,
                    key -> new Counter(component, action, weight)).executions++;
        }

        CostSection toSection() {
            List<ActionLine> lines = new ArrayList<>();
            for (Counter counter : counters.values()) {
                lines.add(new ActionLine(counter.component, counter.action, counter.executions,
                        counter.weight));
            }
            return new CostSection(title, lines);
        }
    }

    /** Nombre d'exécutions d'une action d'un composant. */
    private static final class Counter {

        private final String component;
        private final String action;
        private final int weight;
        private int executions;

        Counter(String component, String action, int weight) {
            this.component = component;
            this.action = action;
            this.weight = weight;
        }
    }
}
