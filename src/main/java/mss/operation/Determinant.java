package mss.operation;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import mss.component.ArithmeticOperator;
import mss.model.Block2x2;
import mss.model.BlockPosition;
import mss.model.Matrix;
import mss.model.MatrixSize;

/**
 * Déterminant d'une matrice 2x2, 4x4, 8x8 ou 16x16 (SEL 4.6.1). Le résultat est une matrice 1x1.
 *
 * <p>Méthode retenue : développement de Laplace selon les lignes, de haut en bas. Chaque
 * sous-déterminant est identifié par l'ensemble des colonnes restantes; il est calculé une seule
 * fois, stocké en mémoire (matrice 1x1) et réutilisé. Sans cette réutilisation, le 16x16 exigerait
 * des milliards de calculs.
 *
 * <p>Règles de coût :
 * <ul>
 *   <li>un coefficient de la ligne développée est lu en chargeant le bloc 2x2 qui le contient;</li>
 *   <li>les deux dernières lignes forment un mineur 2x2, assemblé à partir d'au plus deux blocs
 *       chargés, puis son déterminant est calculé par l'UT;</li>
 *   <li>chaque produit coefficient x sous-déterminant et chaque addition ou soustraction pour les
 *       combiner est une opération arithmétique de l'UT;</li>
 *   <li>chaque sous-déterminant et le résultat final sont stockés comme matrice 1x1.</li>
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

    /**
     * {@inheritDoc}
     *
     * @throws ArithmeticException si un calcul intermédiaire dépasse la capacité d'un entier
     */
    @Override
    protected Matrix compute(ExecutionContext context) {
        String sourceId = inputIds().get(0);
        int dimension = context.sizeOf(sourceId).dimension();
        int allColumns = (1 << dimension) - 1;
        int value;
        try {
            value = dimension == MINOR_SIZE
                    ? minorDeterminant(context, sourceId, dimension, allColumns)
                    : expand(context, sourceId, dimension, allColumns, new HashMap<>());
        } catch (ArithmeticException e) {
            throw new ArithmeticException(
                    "Le déterminant dépasse la capacité d'un entier : " + e.getMessage());
        }
        return context.read(context.storeNewMatrix(Matrix.single(value)));
    }

    private static int subDeterminant(ExecutionContext context, String sourceId, int dimension,
                                      int columns, Map<Integer, Integer> known) {
        Integer cached = known.get(columns);
        if (cached != null) {
            return cached;
        }
        int value = Integer.bitCount(columns) == MINOR_SIZE
                ? minorDeterminant(context, sourceId, dimension, columns)
                : expand(context, sourceId, dimension, columns, known);
        context.storeNewMatrix(Matrix.single(value));
        known.put(columns, value);
        return value;
    }

    private static int expand(ExecutionContext context, String sourceId, int dimension,
                              int columns, Map<Integer, Integer> known) {
        int row = dimension - Integer.bitCount(columns);
        int sum = 0;
        int position = 0;
        for (int col = 0; col < dimension; col++) {
            if ((columns & (1 << col)) == 0) {
                continue;
            }
            int coefficient = context.loadBlock(sourceId, blockOf(row, col))
                    .get(row % Block2x2.SIZE, col % Block2x2.SIZE);
            int sub = subDeterminant(context, sourceId, dimension, columns & ~(1 << col), known);
            int term = context.processingUnit().arithmetic(
                    ArithmeticOperator.MULTIPLY, coefficient, sub, context.tracker());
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

    private static int minorDeterminant(ExecutionContext context, String sourceId,
                                        int dimension, int columns) {
        int row = dimension - MINOR_SIZE;
        int first = Integer.numberOfTrailingZeros(columns);
        int second = 31 - Integer.numberOfLeadingZeros(columns);
        Block2x2 left = context.loadBlock(sourceId, blockOf(row, first));
        Block2x2 minor = left;
        if (first / Block2x2.SIZE != second / Block2x2.SIZE) {
            Block2x2 right = context.loadBlock(sourceId, blockOf(row, second));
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
}
