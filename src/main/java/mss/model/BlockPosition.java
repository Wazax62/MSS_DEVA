package mss.model;

/**
 * Position d'un bloc 2x2 dans une matrice, exprimée en indices de blocs (et non de cellules).
 * Le bloc (1, 0) d'une matrice 4x4 commence donc à la cellule (2, 0).
 *
 * @param blockRow ligne du bloc, à partir de 0
 * @param blockCol colonne du bloc, à partir de 0
 */
public record BlockPosition(int blockRow, int blockCol) {

    /**
     * Vérifie que les indices sont positifs.
     *
     * @throws IllegalArgumentException si un indice est négatif
     */
    public BlockPosition {
        if (blockRow < 0 || blockCol < 0) {
            throw new IllegalArgumentException("Position de bloc négative");
        }
    }

    /**
     * Retourne la première ligne de cellule couverte par le bloc.
     *
     * @return l'indice de ligne de cellule
     */
    public int firstRow() {
        return blockRow * Block2x2.SIZE;
    }

    /**
     * Retourne la première colonne de cellule couverte par le bloc.
     *
     * @return l'indice de colonne de cellule
     */
    public int firstCol() {
        return blockCol * Block2x2.SIZE;
    }

    /**
     * Calcule la position de ce bloc après une rotation de 90° de la matrice, sens horaire.
     *
     * @param blocksPerSide nombre de blocs par côté de la matrice
     * @return la nouvelle position
     */
    public BlockPosition rotatedClockwise(int blocksPerSide) {
        return new BlockPosition(blockCol, blocksPerSide - 1 - blockRow);
    }

    /**
     * Calcule la position de ce bloc après un effet miroir horizontal de la matrice.
     *
     * @param blocksPerSide nombre de blocs par côté de la matrice
     * @return la nouvelle position
     */
    public BlockPosition mirroredHorizontally(int blocksPerSide) {
        return new BlockPosition(blockRow, blocksPerSide - 1 - blockCol);
    }
}
