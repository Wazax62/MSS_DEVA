package mss.treatment;

import java.util.Objects;

/**
 * Plan de test validé (SEL 4.12) : un nom et le traitement qu'il décrit. Le plan ne contient
 * aucun ordinateur : le testeur les choisit après la validation.
 *
 * @param name      nom du plan, non vide
 * @param treatment matrices d'entrée et séquence d'opérations
 */
public record TestPlan(String name, Treatment treatment) {

    /**
     * Vérifie les deux parties.
     */
    public TestPlan {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(treatment, "treatment");
    }
}
