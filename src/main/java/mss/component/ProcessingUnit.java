package mss.component;

import java.math.BigInteger;
import java.util.EnumSet;
import java.util.Objects;

import mss.cost.CostTracker;
import mss.model.Block2x2;
import mss.weight.WeightTable;

/**
 * Unité de traitement abstraite (noyau). Elle n'opère que sur des blocs 2x2, au plus deux à la
 * fois, ou sur deux entiers (SEL 4.7).
 *
 * <p>Patron Template Method : chaque méthode publique enregistre son poids puis délègue le
 * calcul à la méthode {@code compute...} de l'implémentation concrète.
 */
public abstract class ProcessingUnit extends Component<ProcessingUnitAction> {

    /**
     * Crée l'unité de traitement.
     *
     * @param name    nom unique, non vide
     * @param weights poids des six actions, toutes obligatoires
     */
    protected ProcessingUnit(String name, WeightTable<ProcessingUnitAction> weights) {
        super(name, requireWeights(name, weights, EnumSet.allOf(ProcessingUnitAction.class)));
    }

    @Override
    public final ComponentType type() {
        return ComponentType.PROCESSING_UNIT;
    }

    /**
     * Additionne deux blocs élément par élément.
     *
     * @param left    premier bloc, non nul
     * @param right   second bloc, non nul
     * @param tracker compteur du traitement, non nul
     * @return la somme
     */
    public final Block2x2 add(Block2x2 left, Block2x2 right, CostTracker tracker) {
        requireBlocks(left, right);
        charge(ProcessingUnitAction.ADD_BLOCKS, tracker);
        return computeAdd(left, right);
    }

    /**
     * Multiplie deux blocs (produit matriciel, l'ordre compte).
     *
     * @param left    bloc de gauche, non nul
     * @param right   bloc de droite, non nul
     * @param tracker compteur du traitement, non nul
     * @return le produit left x right
     */
    public final Block2x2 multiply(Block2x2 left, Block2x2 right, CostTracker tracker) {
        requireBlocks(left, right);
        charge(ProcessingUnitAction.MULTIPLY_BLOCKS, tracker);
        return computeMultiply(left, right);
    }

    /**
     * Fait tourner un bloc de 90° dans le sens horaire.
     *
     * @param block   bloc, non nul
     * @param tracker compteur du traitement, non nul
     * @return le bloc tourné
     */
    public final Block2x2 rotate(Block2x2 block, CostTracker tracker) {
        requireBlocks(block, block);
        charge(ProcessingUnitAction.ROTATE_BLOCK, tracker);
        return computeRotate(block);
    }

    /**
     * Échange les deux colonnes d'un bloc.
     *
     * @param block   bloc, non nul
     * @param tracker compteur du traitement, non nul
     * @return le bloc aux colonnes échangées
     */
    public final Block2x2 swapColumns(Block2x2 block, CostTracker tracker) {
        requireBlocks(block, block);
        charge(ProcessingUnitAction.SWAP_COLUMNS, tracker);
        return computeSwapColumns(block);
    }

    /**
     * Calcule le déterminant d'un bloc.
     *
     * @param block   bloc, non nul
     * @param tracker compteur du traitement, non nul
     * @return le déterminant exact
     */
    public final BigInteger determinant(Block2x2 block, CostTracker tracker) {
        requireBlocks(block, block);
        charge(ProcessingUnitAction.BLOCK_DETERMINANT, tracker);
        return computeDeterminant(block);
    }

    /**
     * Effectue une addition, une soustraction ou une multiplication sur deux entiers, sans
     * limite de taille.
     *
     * @param operator calcul demandé, non nul
     * @param left     opérande de gauche, non nul
     * @param right    opérande de droite, non nul
     * @param tracker  compteur du traitement, non nul
     * @return le résultat exact
     */
    public final BigInteger arithmetic(ArithmeticOperator operator, BigInteger left,
                                       BigInteger right, CostTracker tracker) {
        Objects.requireNonNull(operator, "operator");
        charge(ProcessingUnitAction.INTEGER_ARITHMETIC, tracker);
        return operator.apply(left, right);
    }

    /**
     * Calcule la somme de deux blocs.
     *
     * @param left  premier bloc
     * @param right second bloc
     * @return la somme
     */
    protected abstract Block2x2 computeAdd(Block2x2 left, Block2x2 right);

    /**
     * Calcule le produit de deux blocs.
     *
     * @param left  bloc de gauche
     * @param right bloc de droite
     * @return le produit
     */
    protected abstract Block2x2 computeMultiply(Block2x2 left, Block2x2 right);

    /**
     * Calcule la rotation horaire d'un bloc.
     *
     * @param block bloc
     * @return le bloc tourné
     */
    protected abstract Block2x2 computeRotate(Block2x2 block);

    /**
     * Calcule l'échange des colonnes d'un bloc.
     *
     * @param block bloc
     * @return le bloc modifié
     */
    protected abstract Block2x2 computeSwapColumns(Block2x2 block);

    /**
     * Calcule le déterminant d'un bloc.
     *
     * @param block bloc
     * @return le déterminant exact
     */
    protected abstract BigInteger computeDeterminant(Block2x2 block);

    private static void requireBlocks(Block2x2 left, Block2x2 right) {
        Objects.requireNonNull(left, "left");
        Objects.requireNonNull(right, "right");
    }
}
