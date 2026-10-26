package mss.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Décompose récursivement une matrice en quatre quadrants jusqu'aux blocs 2x2 (SEL 4.8).
 * La décomposition ne fait que calculer des positions : elle n'a aucun poids.
 */
public final class BlockDecomposer {

    private BlockDecomposer() {
    }

    /**
     * Retourne les positions de tous les blocs 2x2, dans l'ordre des quadrants : haut-gauche,
     * haut-droite, bas-gauche, bas-droite, appliqué récursivement.
     *
     * @param size taille de la matrice, différente de 1x1
     * @return les positions, dans l'ordre de traitement
     */
    public static List<BlockPosition> blocksOf(MatrixSize size) {
        Objects.requireNonNull(size, "size");
        List<BlockPosition> positions = new ArrayList<>();
        collect(size.blocksPerSide(), 0, 0, positions);
        return List.copyOf(positions);
    }

    private static void collect(int blocksPerSide, int originRow, int originCol,
                                List<BlockPosition> positions) {
        if (blocksPerSide == 1) {
            positions.add(new BlockPosition(originRow, originCol));
            return;
        }
        int half = blocksPerSide / 2;
        collect(half, originRow, originCol, positions);
        collect(half, originRow, originCol + half, positions);
        collect(half, originRow + half, originCol, positions);
        collect(half, originRow + half, originCol + half, positions);
    }
}
