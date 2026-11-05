package mss.model;

import java.util.Arrays;
import java.util.Optional;

/**
 * Tailles de matrices reconnues par STPSIV. La taille 1x1 n'existe que comme résultat
 * (déterminant) et n'est jamais acceptée en entrée (SEL 4.4).
 */
public enum MatrixSize {
    ONE(1),
    TWO(2),
    FOUR(4),
    EIGHT(8),
    SIXTEEN(16);

    private final int dimension;

    MatrixSize(int dimension) {
        this.dimension = dimension;
    }

    /**
     * Retourne le nombre de lignes (égal au nombre de colonnes).
     *
     * @return la dimension
     */
    public int dimension() {
        return dimension;
    }

    /**
     * Indique si cette taille n'existe que pour un résultat (refusée en entrée).
     *
     * @return vrai pour 1x1 seulement
     */
    public boolean isResultOnly() {
        return this == ONE;
    }

    /**
     * Retourne le nombre de blocs 2x2 par côté.
     *
     * @return dimension / 2
     * @throws IllegalStateException pour la taille 1x1, qui ne se décompose pas
     */
    public int blocksPerSide() {
        if (this == ONE) {
            throw new IllegalStateException("Une matrice 1x1 ne se décompose pas en blocs");
        }
        return dimension / Block2x2.SIZE;
    }

    /**
     * Retourne le libellé affichable, par exemple « 4x4 ».
     *
     * @return le libellé
     */
    public String label() {
        return dimension + "x" + dimension;
    }

    /**
     * Retrouve la taille correspondant à une dimension.
     *
     * @param dimension nombre de lignes
     * @return la taille, ou vide si la dimension n'est pas reconnue
     */
    public static Optional<MatrixSize> fromDimension(int dimension) {
        return Arrays.stream(values())
                .filter(size -> size.dimension == dimension)
                .findFirst();
    }
}
