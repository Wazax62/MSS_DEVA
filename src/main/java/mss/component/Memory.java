package mss.component;

import java.math.BigInteger;
import java.util.EnumSet;
import java.util.Objects;

import mss.cost.CostTracker;
import mss.model.Block2x2;
import mss.model.Matrix;
import mss.weight.WeightTable;

/**
 * Mémoire abstraite : stockage des matrices et transferts de blocs 2x2 avec l'UT (SEL 4.3.2).
 * Chaque méthode publique enregistre son poids puis délègue à l'implémentation concrète.
 */
public abstract class Memory extends Component<MemoryAction> {

    /**
     * Crée la mémoire.
     *
     * @param name    nom unique, non vide
     * @param weights poids des sept actions, toutes obligatoires
     */
    protected Memory(String name, WeightTable<MemoryAction> weights) {
        super(name, requireWeights(name, weights, EnumSet.allOf(MemoryAction.class)));
    }

    @Override
    public final ComponentType type() {
        return ComponentType.MEMORY;
    }

    /**
     * Stocke une matrice complète; le poids dépend de sa taille.
     *
     * @param bank    contenu de la mémoire du traitement, non nul
     * @param spaceId identifiant libre, non nul
     * @param matrix  matrice, non nulle
     * @param tracker compteur du traitement, non nul
     */
    public final void storeMatrix(MemoryBank bank, String spaceId, Matrix matrix,
                                  CostTracker tracker) {
        Objects.requireNonNull(bank, "bank");
        Objects.requireNonNull(matrix, "matrix");
        charge(MemoryAction.storeMatrix(matrix.size()), tracker);
        doStoreMatrix(bank, spaceId, matrix);
    }

    /**
     * Charge un bloc de la mémoire vers l'UT.
     *
     * @param bank    contenu de la mémoire du traitement, non nul
     * @param address adresse du bloc, non nulle
     * @param tracker compteur du traitement, non nul
     * @return le bloc chargé
     */
    public final Block2x2 loadBlock(MemoryBank bank, BlockAddress address, CostTracker tracker) {
        Objects.requireNonNull(bank, "bank");
        Objects.requireNonNull(address, "address");
        charge(MemoryAction.LOAD_BLOCK, tracker);
        return doLoadBlock(bank, address);
    }

    /**
     * Stocke en mémoire un bloc provenant de l'UT. Le retrait du bloc de l'UT n'a pas de poids
     * supplémentaire.
     *
     * @param bank    contenu de la mémoire du traitement, non nul
     * @param address adresse de destination, non nulle
     * @param block   bloc à stocker, non nul
     * @param tracker compteur du traitement, non nul
     */
    public final void storeBlock(MemoryBank bank, BlockAddress address, Block2x2 block,
                                 CostTracker tracker) {
        Objects.requireNonNull(bank, "bank");
        Objects.requireNonNull(address, "address");
        Objects.requireNonNull(block, "block");
        charge(MemoryAction.STORE_BLOCK, tracker);
        doStoreBlock(bank, address, block);
    }

    /**
     * Stocke un résultat 1x1, par exemple un déterminant ou un sous-déterminant; le poids est
     * celui du stockage d'une matrice 1x1.
     *
     * @param bank    contenu de la mémoire du traitement, non nul
     * @param spaceId identifiant libre, non nul
     * @param value   valeur, non nulle
     * @param tracker compteur du traitement, non nul
     */
    public final void storeValue(MemoryBank bank, String spaceId, BigInteger value,
                                 CostTracker tracker) {
        Objects.requireNonNull(bank, "bank");
        Objects.requireNonNull(value, "value");
        charge(MemoryAction.STORE_MATRIX_1, tracker);
        doStoreValue(bank, spaceId, value);
    }

    /**
     * Range la matrice dans la banque.
     *
     * @param bank    contenu de la mémoire
     * @param spaceId identifiant libre
     * @param matrix  matrice
     */
    protected abstract void doStoreMatrix(MemoryBank bank, String spaceId, Matrix matrix);

    /**
     * Lit le bloc dans la banque.
     *
     * @param bank    contenu de la mémoire
     * @param address adresse du bloc
     * @return le bloc
     */
    protected abstract Block2x2 doLoadBlock(MemoryBank bank, BlockAddress address);

    /**
     * Écrit le bloc dans la banque.
     *
     * @param bank    contenu de la mémoire
     * @param address adresse de destination
     * @param block   bloc
     */
    protected abstract void doStoreBlock(MemoryBank bank, BlockAddress address, Block2x2 block);

    /**
     * Range le résultat 1x1 dans la banque.
     *
     * @param bank    contenu de la mémoire
     * @param spaceId identifiant libre
     * @param value   valeur
     */
    protected abstract void doStoreValue(MemoryBank bank, String spaceId, BigInteger value);
}
