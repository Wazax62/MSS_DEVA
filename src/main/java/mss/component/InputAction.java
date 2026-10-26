package mss.component;

import java.util.Objects;

import mss.model.MatrixSize;

/**
 * Actions pondérées du gestionnaire de saisie (SEL 4.3.3).
 */
public enum InputAction implements ComponentAction {
    LOAD_CSV_2("Charger un CSV 2x2"),
    LOAD_CSV_4("Charger un CSV 4x4"),
    LOAD_CSV_8("Charger un CSV 8x8"),
    LOAD_CSV_16("Charger un CSV 16x16"),
    GENERATE_2("Générer une matrice 2x2"),
    GENERATE_4("Générer une matrice 4x4"),
    GENERATE_8("Générer une matrice 8x8"),
    GENERATE_16("Générer une matrice 16x16");

    private final String label;

    InputAction(String label) {
        this.label = label;
    }

    @Override
    public String label() {
        return label;
    }

    /**
     * Retourne l'action d'acquisition correspondant à un mode et à une taille.
     *
     * @param mode origine de la matrice, non nulle
     * @param size taille d'entrée (pas 1x1), non nulle
     * @return l'action
     */
    public static InputAction acquisition(InputMode mode, MatrixSize size) {
        Objects.requireNonNull(mode, "mode");
        Objects.requireNonNull(size, "size");
        boolean csv = mode == InputMode.CSV;
        switch (size) {
            case TWO:
                return csv ? LOAD_CSV_2 : GENERATE_2;
            case FOUR:
                return csv ? LOAD_CSV_4 : GENERATE_4;
            case EIGHT:
                return csv ? LOAD_CSV_8 : GENERATE_8;
            case SIXTEEN:
                return csv ? LOAD_CSV_16 : GENERATE_16;
            default:
                throw new IllegalArgumentException("Taille d'entrée non autorisée : " + size);
        }
    }
}
