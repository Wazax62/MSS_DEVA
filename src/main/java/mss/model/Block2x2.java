package mss.model;

/**
 * Bloc 2x2 immuable, unité de travail de l'unité de traitement (SEL 4.7).
 *
 * <pre>
 * | topLeft     topRight    |
 * | bottomLeft  bottomRight |
 * </pre>
 *
 * @param topLeft     valeur en haut à gauche
 * @param topRight    valeur en haut à droite
 * @param bottomLeft  valeur en bas à gauche
 * @param bottomRight valeur en bas à droite
 */
public record Block2x2(int topLeft, int topRight, int bottomLeft, int bottomRight) {

    /** Nombre de lignes et de colonnes d'un bloc. */
    public static final int SIZE = 2;

    /**
     * Retourne la valeur à une position du bloc.
     *
     * @param row ligne, 0 ou 1
     * @param col colonne, 0 ou 1
     * @return la valeur
     * @throws IndexOutOfBoundsException si la position sort du bloc
     */
    public int get(int row, int col) {
        if (row == 0 && col == 0) {
            return topLeft;
        }
        if (row == 0 && col == 1) {
            return topRight;
        }
        if (row == 1 && col == 0) {
            return bottomLeft;
        }
        if (row == 1 && col == 1) {
            return bottomRight;
        }
        throw new IndexOutOfBoundsException("Position hors du bloc : (" + row + ", " + col + ")");
    }
}
