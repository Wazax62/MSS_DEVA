package mss.operation;

import java.math.BigInteger;
import java.util.Objects;
import java.util.Optional;

import mss.component.BlockAddress;
import mss.component.MemoryBank;
import mss.component.ProcessingUnit;
import mss.computer.Computer;
import mss.cost.CostTracker;
import mss.model.Block2x2;
import mss.model.BlockPosition;
import mss.model.Matrix;
import mss.model.MatrixSize;

/**
 * État d'un traitement en cours sur un ordinateur : l'ordinateur, le contenu de sa mémoire et le
 * compteur de coût. Les raccourcis {@link #loadBlock} et {@link #storeBlock} passent toujours par
 * la mémoire de l'ordinateur, donc leur poids est toujours compté.
 */
public final class ExecutionContext {

    private static final String TEMPORARY_PREFIX = "tmp";

    private final Computer computer;
    private final MemoryBank bank;
    private final CostTracker tracker;
    private int temporaryCount;

    /**
     * Crée le contexte.
     *
     * @param computer ordinateur qui exécute le traitement, non nul
     * @param bank     contenu de la mémoire, non nul
     * @param tracker  compteur de coût, non nul
     */
    public ExecutionContext(Computer computer, MemoryBank bank, CostTracker tracker) {
        this.computer = Objects.requireNonNull(computer, "computer");
        this.bank = Objects.requireNonNull(bank, "bank");
        this.tracker = Objects.requireNonNull(tracker, "tracker");
    }

    /**
     * Retourne l'ordinateur.
     *
     * @return l'ordinateur
     */
    public Computer computer() {
        return computer;
    }

    /**
     * Retourne le compteur de coût.
     *
     * @return le compteur
     */
    public CostTracker tracker() {
        return tracker;
    }

    /**
     * Retourne l'unité de traitement de l'ordinateur.
     *
     * @return l'UT
     */
    public ProcessingUnit processingUnit() {
        return computer.processingUnit();
    }

    /**
     * Réserve un espace mémoire pour un résultat intermédiaire ou final (sans poids).
     *
     * @param size taille du résultat, non nulle
     * @return l'identifiant de l'espace
     */
    public String allocateTemporary(MatrixSize size) {
        temporaryCount++;
        String spaceId = TEMPORARY_PREFIX + temporaryCount;
        bank.allocate(spaceId, size);
        return spaceId;
    }

    /**
     * Réserve un préfixe d'identifiants propre à une opération, pour qu'elle range ses résultats
     * intermédiaires sans conflit avec les autres opérations du traitement (sans poids).
     *
     * @return un préfixe unique, par exemple « tmp3- »
     */
    public String newSpacePrefix() {
        temporaryCount++;
        return TEMPORARY_PREFIX + temporaryCount + "-";
    }

    /**
     * Stocke en mémoire un résultat 1x1 (pondéré comme le stockage d'une matrice 1x1).
     *
     * @param spaceId identifiant libre, non nul
     * @param value   valeur, non nulle
     */
    public void storeValue(String spaceId, BigInteger value) {
        computer.memory().storeValue(bank, spaceId, value, tracker);
    }

    /**
     * Relit un résultat 1x1 déjà stocké (sans poids : la SEL ne pondère que le chargement des
     * blocs 2x2).
     *
     * @param spaceId identifiant, non nul
     * @return la valeur, ou vide si rien n'a été stocké sous cet identifiant
     */
    public Optional<BigInteger> storedValue(String spaceId) {
        return bank.value(spaceId);
    }

    /**
     * Retourne la taille de la matrice d'un espace.
     *
     * @param spaceId identifiant existant
     * @return la taille
     */
    public MatrixSize sizeOf(String spaceId) {
        return bank.sizeOf(spaceId);
    }

    /**
     * Charge un bloc de la mémoire vers l'UT (pondéré).
     *
     * @param spaceId  espace source
     * @param position position du bloc
     * @return le bloc
     */
    public Block2x2 loadBlock(String spaceId, BlockPosition position) {
        return computer.memory().loadBlock(bank, new BlockAddress(spaceId, position), tracker);
    }

    /**
     * Stocke en mémoire un bloc produit par l'UT (pondéré).
     *
     * @param spaceId  espace de destination
     * @param position position du bloc
     * @param block    bloc
     */
    public void storeBlock(String spaceId, BlockPosition position, Block2x2 block) {
        computer.memory().storeBlock(bank, new BlockAddress(spaceId, position), block, tracker);
    }

    /**
     * Lit le contenu d'un espace, une fois le résultat assemblé (sans poids).
     *
     * @param spaceId identifiant existant
     * @return la matrice
     */
    public Matrix read(String spaceId) {
        return bank.read(spaceId);
    }
}
