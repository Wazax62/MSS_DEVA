package mss.component;

import java.util.Objects;

import mss.model.BlockPosition;

/**
 * Adresse d'un bloc 2x2 en mémoire : l'espace (la matrice) et la position du bloc.
 *
 * @param spaceId  identifiant de l'espace mémoire
 * @param position position du bloc dans la matrice
 */
public record BlockAddress(String spaceId, BlockPosition position) {

    /**
     * Vérifie que les deux parties de l'adresse sont présentes.
     */
    public BlockAddress {
        Objects.requireNonNull(spaceId, "spaceId");
        Objects.requireNonNull(position, "position");
    }
}
