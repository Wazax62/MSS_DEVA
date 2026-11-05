package mss.operation;

import java.math.BigInteger;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import mss.component.ArithmeticOperator;
import mss.model.Block2x2;
import mss.model.BlockPosition;
import mss.model.MatrixSize;

/**
 * Déterminant d'une matrice 2x2, 4x4, 8x8 ou 16x16 (SEL 4.6.1). Le résultat est une valeur
 * entière exacte, présentée comme une matrice 1x1.
 *
 * <p>Méthode retenue : développement de Laplace selon les lignes, de haut en bas. Chaque
 * sous-déterminant est identifié par l'ensemble des colonnes restantes; il est calculé une seule
 * fois, stocké en mémoire (matrice 1x1), puis relu quand il resservira. Sans cette réutilisation,
 * le 16x16 exigerait des milliers de milliards de calculs.
 *
 * <p>Les calculs se font sur des entiers de taille illimitée ({@link BigInteger}) : le
 * déterminant d'une matrice 8x8 ou 16x16 dépasse souvent la capacité d'un int ou d'un long, et
 * la SEL exige un résultat correct pour toutes les tailles.
 *
 * <p>Règles de coût :
 * <ul>
 *   <li>un coefficient de la ligne développée est lu en chargeant le bloc 2x2 qui le contient;</li>
 *   <li>les deux dernières lignes forment un mineur 2x2, assemblé à partir d'au plus deux blocs
 *       chargés, puis son déterminant est calculé par l'UT;</li>
 *   <li>chaque produit coefficient x sous-déterminant et chaque addition ou soustraction pour les
 *       combiner est une opération arithmétique de l'UT;</li>
 *   <li>chaque sous-déterminant et le résultat final sont stockés comme matrice 1x1;</li>
 *   <li>relire un sous-déterminant déjà stocké n'ajoute aucun poids : la SEL ne définit de
 *       chargement pondéré que pour les blocs 2x2, pas pour les matrices 1x1.</li>
 * </ul>
 * L'UT ne tient donc jamais plus de deux blocs.
 */
public final class Determinant extends HighLevelOperation {

    private static final int MINOR_SIZE = 2;

    /**
     * Crée le déterminant.
     *
     * @param inputId identifiant de la matrice, non nul
     */
    public Determinant(String inputId) {
        super(List.of(Objects.requireNonNull(inputId, "inputId")));
    }

    @Override
    public OperationType type() {
        return OperationType.DETERMINANT;
    }

    @Override
    protected void validateSizes(List<MatrixSize> sizes) {
        // Toutes les tailles d'entrée sont acceptées.
    }

    @Override
    protected OperationResult compute(ExecutionContext context) {
        String sourceId = inputIds().get(0);
        int dimension = context.sizeOf(sourceId).dimension();
        Expansion expansion = new Expansion(context, sourceId, dimension,
                context.newSpacePrefix());
        int allColumns = (1 << dimension) - 1;
        return OperationResult.ofValue(this, subDeterminant(expansion, allColumns));
    }

    private static BigInteger subDeterminant(Expansion expansion, int columns) {
        String spaceId = expansion.prefix() + columns;
        Optional<BigInteger> stored = expansion.context().storedValue(spaceId);
        if (stored.isPresent()) {
            return stored.get();
        }
        BigInteger value = Integer.bitCount(columns) == MINOR_SIZE
                ? minorDeterminant(expansion, columns)
                : expand(expansion, columns);
        expansion.context().storeValue(spaceId, value);
        return value;
    }

    private static BigInteger expand(Expansion expansion, int columns) {
        ExecutionContext context = expansion.context();
        int row = expansion.dimension() - Integer.bitCount(columns);
        BigInteger sum = BigInteger.ZERO;
        int position = 0;
        for (int col = 0; col < expansion.dimension(); col++) {
            if ((columns & (1 << col)) == 0) {
                continue;
            }
            int coefficient = context.loadBlock(expansion.sourceId(), blockOf(row, col))
                    .get(row % Block2x2.SIZE, col % Block2x2.SIZE);
            BigInteger sub = subDeterminant(expansion, columns & ~(1 << col));
            BigInteger term = context.processingUnit().arithmetic(ArithmeticOperator.MULTIPLY,
                    BigInteger.valueOf(coefficient), sub, context.tracker());
            if (position == 0) {
                sum = term;
            } else {
                ArithmeticOperator sign = position % 2 == 0
                        ? ArithmeticOperator.ADD : ArithmeticOperator.SUBTRACT;
                sum = context.processingUnit().arithmetic(sign, sum, term, context.tracker());
            }
            position++;
        }
        return sum;
    }

    private static BigInteger minorDeterminant(Expansion expansion, int columns) {
        ExecutionContext context = expansion.context();
        int row = expansion.dimension() - MINOR_SIZE;
        int first = Integer.numberOfTrailingZeros(columns);
        int second = Integer.SIZE - 1 - Integer.numberOfLeadingZeros(columns);
        Block2x2 left = context.loadBlock(expansion.sourceId(), blockOf(row, first));
        Block2x2 minor = left;
        if (first / Block2x2.SIZE != second / Block2x2.SIZE) {
            Block2x2 right = context.loadBlock(expansion.sourceId(), blockOf(row, second));
            int firstCol = first % Block2x2.SIZE;
            int secondCol = second % Block2x2.SIZE;
            minor = new Block2x2(left.get(0, firstCol), right.get(0, secondCol),
                    left.get(1, firstCol), right.get(1, secondCol));
        }
        return context.processingUnit().determinant(minor, context.tracker());
    }

    private static BlockPosition blockOf(int row, int col) {
        return new BlockPosition(row / Block2x2.SIZE, col / Block2x2.SIZE);
    }

    /**
     * Paramètres d'un calcul de déterminant en cours.
     *
     * @param context   traitement en cours
     * @param sourceId  identifiant de la matrice
     * @param dimension nombre de lignes de la matrice
     * @param prefix    préfixe des espaces mémoire des sous-déterminants
     */
    private record Expansion(ExecutionContext context, String sourceId, int dimension,
                             String prefix) {
    }
}
