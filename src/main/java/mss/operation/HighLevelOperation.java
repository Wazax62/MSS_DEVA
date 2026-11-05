package mss.operation;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import mss.component.OutputManager;
import mss.exception.InvalidOperationException;
import mss.model.MatrixSize;

/**
 * Opération de haut niveau demandée par le testeur (SEL 4.6). Elle ne fait qu'orchestrer :
 * tout calcul passe par les opérations de bas niveau de l'UT et par la mémoire.
 *
 * <p>Patron Template Method : {@link #execute} fixe le déroulement (calcul, puis un seul log de
 * suivi); chaque sous-classe fournit {@link #compute}.
 */
public abstract class HighLevelOperation {

    private final List<String> inputIds;

    /**
     * Crée l'opération.
     *
     * @param inputIds identifiants des matrices d'entrée, dans l'ordre de sélection
     */
    protected HighLevelOperation(List<String> inputIds) {
        Objects.requireNonNull(inputIds, "inputIds");
        this.inputIds = List.copyOf(inputIds);
    }

    /**
     * Retourne les identifiants des matrices d'entrée.
     *
     * @return une liste non modifiable, dans l'ordre de sélection
     */
    public final List<String> inputIds() {
        return inputIds;
    }

    /**
     * Vérifie que les matrices référencées existent et que leurs tailles conviennent.
     *
     * @param available tailles des matrices d'entrée disponibles, par identifiant
     * @throws InvalidOperationException si l'opération doit être refusée
     */
    public final void validate(Map<String, MatrixSize> available)
            throws InvalidOperationException {
        Objects.requireNonNull(available, "available");
        List<MatrixSize> sizes = new ArrayList<>();
        for (String id : inputIds) {
            MatrixSize size = available.get(id);
            if (size == null) {
                throw new InvalidOperationException("Matrice d'entrée inconnue : " + id);
            }
            sizes.add(size);
        }
        validateSizes(sizes);
    }

    /**
     * Exécute l'opération puis affiche son log de suivi.
     *
     * @param context traitement en cours, non nul
     * @return le résultat
     */
    public final OperationResult execute(ExecutionContext context) {
        Objects.requireNonNull(context, "context");
        OperationResult result = compute(context);
        OutputManager output = context.computer().outputManager();
        result.matrix().ifPresent(matrix -> output.showLog(logMessage(), matrix,
                context.tracker()));
        result.value().ifPresent(value -> output.showLog(logMessage(), value,
                context.tracker()));
        return result;
    }

    /**
     * Retourne le type de l'opération.
     *
     * @return le type
     */
    public abstract OperationType type();

    /**
     * Décrit l'opération pour les logs et le bilan.
     *
     * @return par exemple « Addition - Matrices A et B »
     */
    public String describe() {
        String matrices = inputIds.size() == 1
                ? "Matrice " + inputIds.get(0)
                : "Matrices " + joinIds();
        return type().label() + " - " + matrices;
    }

    /**
     * Vérifie le nombre et la compatibilité des matrices.
     *
     * @param sizes tailles des matrices d'entrée, dans l'ordre de sélection
     * @throws InvalidOperationException si l'opération doit être refusée
     */
    protected abstract void validateSizes(List<MatrixSize> sizes)
            throws InvalidOperationException;

    /**
     * Calcule le résultat à l'aide de l'UT et de la mémoire du contexte.
     *
     * @param context traitement en cours
     * @return le résultat : une matrice, ou une valeur pour un déterminant
     */
    protected abstract OperationResult compute(ExecutionContext context);

    /**
     * Vérifie que toutes les matrices ont la même taille.
     *
     * @param sizes tailles à comparer
     * @throws InvalidOperationException si les tailles diffèrent
     */
    protected static void requireSameSize(List<MatrixSize> sizes)
            throws InvalidOperationException {
        if (sizes.stream().distinct().count() > 1) {
            throw new InvalidOperationException(
                    "Les matrices doivent toutes avoir la même dimension");
        }
    }

    private String logMessage() {
        return describe() + " - Opération terminée";
    }

    private String joinIds() {
        int last = inputIds.size() - 1;
        return String.join(", ", inputIds.subList(0, last)) + " et " + inputIds.get(last);
    }
}
