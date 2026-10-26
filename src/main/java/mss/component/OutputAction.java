package mss.component;

import java.util.EnumSet;
import java.util.Objects;

import mss.model.MatrixSize;

/**
 * Actions pondérées du contrôleur de sortie (SEL 4.3.4). L'affichage du bilan en console n'a
 * pas de poids et n'apparaît donc pas ici.
 */
public enum OutputAction implements ComponentAction {
    SHOW_LOG("Affichage d'un log de suivi"),
    SHOW_MATRIX_1("Afficher une matrice résultat 1x1"),
    SHOW_MATRIX_2("Afficher une matrice résultat 2x2"),
    SHOW_MATRIX_4("Afficher une matrice résultat 4x4"),
    SHOW_MATRIX_8("Afficher une matrice résultat 8x8"),
    SHOW_MATRIX_16("Afficher une matrice résultat 16x16"),
    EXPORT_REPORT("Enregistrer le bilan dans un fichier");

    private final String label;

    OutputAction(String label) {
        this.label = label;
    }

    @Override
    public String label() {
        return label;
    }

    /**
     * Retourne les cinq actions d'affichage de matrice résultat.
     *
     * @return un nouvel ensemble
     */
    public static EnumSet<OutputAction> matrixDisplayActions() {
        return EnumSet.range(SHOW_MATRIX_1, SHOW_MATRIX_16);
    }

    /**
     * Retourne l'action d'affichage d'une matrice résultat de la taille donnée.
     *
     * @param size taille de la matrice, non nulle
     * @return l'action correspondante
     */
    public static OutputAction showMatrix(MatrixSize size) {
        switch (Objects.requireNonNull(size, "size")) {
            case ONE:
                return SHOW_MATRIX_1;
            case TWO:
                return SHOW_MATRIX_2;
            case FOUR:
                return SHOW_MATRIX_4;
            case EIGHT:
                return SHOW_MATRIX_8;
            case SIXTEEN:
                return SHOW_MATRIX_16;
            default:
                throw new IllegalStateException("Taille inconnue : " + size);
        }
    }
}
