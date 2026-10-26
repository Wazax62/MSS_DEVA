package mss.component;

import java.util.Objects;

import mss.model.MatrixSize;

/**
 * Actions pondérées de la mémoire (SEL 4.3.2).
 */
public enum MemoryAction implements ComponentAction {
    LOAD_BLOCK("Charger un bloc 2x2 vers l'UT"),
    STORE_BLOCK("Stocker un bloc 2x2 provenant de l'UT"),
    STORE_MATRIX_1("Stocker une matrice 1x1"),
    STORE_MATRIX_2("Stocker une matrice 2x2"),
    STORE_MATRIX_4("Stocker une matrice 4x4"),
    STORE_MATRIX_8("Stocker une matrice 8x8"),
    STORE_MATRIX_16("Stocker une matrice 16x16");

    private final String label;

    MemoryAction(String label) {
        this.label = label;
    }

    @Override
    public String label() {
        return label;
    }

    /**
     * Retourne l'action de stockage d'une matrice de la taille donnée.
     *
     * @param size taille de la matrice, non nulle
     * @return l'action correspondante
     */
    public static MemoryAction storeMatrix(MatrixSize size) {
        switch (Objects.requireNonNull(size, "size")) {
            case ONE:
                return STORE_MATRIX_1;
            case TWO:
                return STORE_MATRIX_2;
            case FOUR:
                return STORE_MATRIX_4;
            case EIGHT:
                return STORE_MATRIX_8;
            case SIXTEEN:
                return STORE_MATRIX_16;
            default:
                throw new IllegalStateException("Taille inconnue : " + size);
        }
    }
}
