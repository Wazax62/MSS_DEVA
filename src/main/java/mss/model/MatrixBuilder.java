package mss.model;

import java.util.Objects;

import mss.exception.InvalidMatrixException;

/**
 * Espace de travail modifiable dans lequel la mémoire assemble une matrice bloc par bloc.
 * La reconstruction logique d'un résultat n'a aucun poids (SEL 4.8).
 */
public final class MatrixBuilder {

    private final int[][] values;

    /**
     * Crée un espace vide (rempli de zéros).
     *
     * @param size taille de la matrice à construire, non nulle
     */
    public MatrixBuilder(MatrixSize size) {
        Objects.requireNonNull(size, "size");
        this.values = new int[size.dimension()][size.dimension()];
    }

    /**
     * Crée un espace initialisé avec une matrice existante.
     *
     * @param source matrice copiée, non nulle
     */
    public MatrixBuilder(Matrix source) {
        Objects.requireNonNull(source, "source");
        this.values = source.toArray();
    }

    /**
     * Retourne la taille de la matrice en construction.
     *
     * @return la taille
     */
    public MatrixSize size() {
        return MatrixSize.fromDimension(values.length).orElseThrow();
    }

    /**
     * Lit un bloc 2x2.
     *
     * @param position position du bloc, non nulle
     * @return le bloc
     */
    public Block2x2 blockAt(BlockPosition position) {
        return build().blockAt(position);
    }

    /**
     * Écrit un bloc 2x2.
     *
     * @param position position du bloc, non nulle
     * @param block    bloc à écrire, non nul
     */
    public void setBlock(BlockPosition position, Block2x2 block) {
        Objects.requireNonNull(position, "position");
        Objects.requireNonNull(block, "block");
        int row = position.firstRow();
        int col = position.firstCol();
        values[row][col] = block.topLeft();
        values[row][col + 1] = block.topRight();
        values[row + 1][col] = block.bottomLeft();
        values[row + 1][col + 1] = block.bottomRight();
    }

    /**
     * Produit la matrice immuable correspondant au contenu actuel.
     *
     * @return la matrice
     */
    public Matrix build() {
        try {
            return Matrix.of(values);
        } catch (InvalidMatrixException e) {
            throw new IllegalStateException("Espace de travail incohérent", e);
        }
    }
}
