package mss.component;

import java.math.BigInteger;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import mss.model.Block2x2;
import mss.model.BlockPosition;
import mss.model.Matrix;
import mss.model.MatrixBuilder;
import mss.model.MatrixSize;

/**
 * Contenu de la mémoire pendant un traitement : un espace par matrice (entrée, résultat
 * intermédiaire ou résultat final). Une banque est créée pour chaque traitement et vidée à la fin
 * (SEL 4.14). Les poids sont gérés par {@link Memory}, pas ici.
 */
public final class MemoryBank {

    private final Map<String, MatrixBuilder> spaces = new LinkedHashMap<>();
    private final Map<String, BigInteger> values = new LinkedHashMap<>();

    /**
     * Range une matrice complète dans un nouvel espace.
     *
     * @param spaceId identifiant libre, non nul
     * @param matrix  matrice, non nulle
     */
    public void put(String spaceId, Matrix matrix) {
        Objects.requireNonNull(matrix, "matrix");
        requireFree(spaceId);
        spaces.put(spaceId, new MatrixBuilder(matrix));
    }

    /**
     * Réserve un espace vide pour construire un résultat bloc par bloc.
     *
     * @param spaceId identifiant libre, non nul
     * @param size    taille de la matrice à construire, non nulle
     */
    public void allocate(String spaceId, MatrixSize size) {
        requireFree(spaceId);
        spaces.put(spaceId, new MatrixBuilder(size));
    }

    /**
     * Indique si un espace existe.
     *
     * @param spaceId identifiant, non nul
     * @return vrai s'il existe
     */
    public boolean contains(String spaceId) {
        Objects.requireNonNull(spaceId, "spaceId");
        return spaces.containsKey(spaceId) || values.containsKey(spaceId);
    }

    /**
     * Retourne la taille de la matrice d'un espace.
     *
     * @param spaceId identifiant existant
     * @return la taille
     */
    public MatrixSize sizeOf(String spaceId) {
        return space(spaceId).size();
    }

    /**
     * Lit un bloc.
     *
     * @param spaceId  identifiant existant
     * @param position position du bloc, non nulle
     * @return le bloc
     */
    public Block2x2 readBlock(String spaceId, BlockPosition position) {
        return space(spaceId).blockAt(position);
    }

    /**
     * Écrit un bloc.
     *
     * @param spaceId  identifiant existant
     * @param position position du bloc, non nulle
     * @param block    bloc à écrire, non nul
     */
    public void writeBlock(String spaceId, BlockPosition position, Block2x2 block) {
        space(spaceId).setBlock(position, block);
    }

    /**
     * Retourne le contenu d'un espace.
     *
     * @param spaceId identifiant existant
     * @return la matrice
     */
    public Matrix read(String spaceId) {
        return space(spaceId).build();
    }

    /**
     * Libère tous les espaces, à la fin d'un traitement.
     */
    public void clear() {
        spaces.clear();
        values.clear();
    }

    /**
     * Range un résultat 1x1 (une valeur entière, par exemple un déterminant) dans un nouvel
     * espace. La valeur n'a pas de limite de taille.
     *
     * @param spaceId identifiant libre, non nul
     * @param value   valeur, non nulle
     */
    public void putValue(String spaceId, BigInteger value) {
        Objects.requireNonNull(value, "value");
        requireFree(spaceId);
        values.put(spaceId, value);
    }

    /**
     * Lit un résultat 1x1 déjà rangé.
     *
     * @param spaceId identifiant, non nul
     * @return la valeur, ou vide si aucun résultat 1x1 ne porte cet identifiant
     */
    public Optional<BigInteger> value(String spaceId) {
        return Optional.ofNullable(values.get(Objects.requireNonNull(spaceId, "spaceId")));
    }

    private MatrixBuilder space(String spaceId) {
        MatrixBuilder space = spaces.get(Objects.requireNonNull(spaceId, "spaceId"));
        if (space == null) {
            throw new IllegalArgumentException("Espace mémoire inconnu : " + spaceId);
        }
        return space;
    }

    private void requireFree(String spaceId) {
        if (contains(spaceId)) {
            throw new IllegalArgumentException("Espace mémoire déjà utilisé : " + spaceId);
        }
    }
}
