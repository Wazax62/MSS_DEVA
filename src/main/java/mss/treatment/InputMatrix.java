package mss.treatment;

import java.util.Objects;

import mss.component.InputMode;
import mss.model.Matrix;

/**
 * Matrice d'entrée d'un traitement, déjà validée, avec son origine. L'origine sert à appliquer
 * le poids du gestionnaire de saisie à chaque exécution (SEL 4.12).
 *
 * @param id     identifiant unique dans le traitement
 * @param matrix matrice d'entrée (2x2 à 16x16)
 * @param mode   origine : CSV ou aléatoire
 */
public record InputMatrix(String id, Matrix matrix, InputMode mode) {

    /**
     * Vérifie les trois parties et la taille d'entrée.
     */
    public InputMatrix {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(matrix, "matrix");
        Objects.requireNonNull(mode, "mode");
        if (id.isBlank()) {
            throw new IllegalArgumentException("L'identifiant d'une matrice ne peut pas être vide");
        }
        if (!matrix.size().isInputSize()) {
            throw new IllegalArgumentException("Une matrice 1x1 ne peut pas être une entrée");
        }
    }
}
