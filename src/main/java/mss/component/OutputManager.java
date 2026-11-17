package mss.component;

import java.math.BigInteger;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Optional;

import mss.cost.CostTracker;
import mss.exception.InvalidWeightException;
import mss.model.Matrix;
import mss.model.MatrixSize;
import mss.weight.WeightTable;

/**
 * Contrôleur de sortie abstrait : seul point d'affichage du système (SEL 4.3.4).
 *
 * <p>Fonctionnalités facultatives, indépendantes l'une de l'autre :
 * <ul>
 *   <li>affichage des matrices résultats dans les logs : les cinq poids d'affichage sont tous
 *       présents ou tous absents;</li>
 *   <li>enregistrement du bilan : un format et le poids d'enregistrement, ou aucun des deux.</li>
 * </ul>
 */
public abstract class OutputManager extends Component<OutputAction> {

    private final ExportFormat exportFormat;

    /**
     * Crée le contrôleur de sortie.
     *
     * @param name         nom unique, non vide
     * @param weights      poids des actions prises en charge; le log de suivi est obligatoire
     * @param exportFormat format d'enregistrement du bilan, ou {@code null} si non pris en charge
     * @throws InvalidWeightException si les poids et les fonctionnalités ne concordent pas
     */
    protected OutputManager(String name, WeightTable<OutputAction> weights,
                            ExportFormat exportFormat) {
        super(name, requireWeights(name, weights, EnumSet.of(OutputAction.SHOW_LOG)));
        EnumSet<OutputAction> display = OutputAction.matrixDisplayActions();
        if (weights.supportsAny(display) && !weights.supportsAll(display)) {
            throw new InvalidWeightException(name
                    + " : un poids est requis pour chacune des cinq tailles de matrice");
        }
        boolean exportWithoutFormat = weights.supports(OutputAction.EXPORT_REPORT)
                && exportFormat == null;
        boolean formatWithoutExport = !weights.supports(OutputAction.EXPORT_REPORT)
                && exportFormat != null;
        if (exportWithoutFormat || formatWithoutExport) {
            throw new InvalidWeightException(name
                    + " : l'enregistrement exige à la fois un format et un poids");
        }
        this.exportFormat = exportFormat;
    }

    @Override
    public final ComponentType type() {
        return ComponentType.OUTPUT_MANAGER;
    }

    /**
     * Indique si les matrices résultats sont affichées dans les logs de suivi.
     *
     * @return vrai si la fonctionnalité est prise en charge
     */
    public final boolean displaysMatricesInLogs() {
        return weights().supportsAll(OutputAction.matrixDisplayActions());
    }

    /**
     * Retourne le format d'enregistrement du bilan.
     *
     * @return le format, ou vide si l'enregistrement n'est pas pris en charge
     */
    public final Optional<ExportFormat> exportFormat() {
        return Optional.ofNullable(exportFormat);
    }

    /**
     * Affiche le log de fin d'une opération de haut niveau (SEL 4.10). Les poids du log et, si
     * pris en charge, de la matrice résultat sont ajoutés avant l'affichage, pour que le coût
     * cumulé affiché les inclue.
     *
     * @param message description de l'opération terminée, non nulle
     * @param result  matrice résultat de l'opération, non nulle
     * @param tracker compteur du traitement, non nul
     */
    public final void showLog(String message, Matrix result, CostTracker tracker) {
        Objects.requireNonNull(result, "result");
        if (logAndCharge(message, result.size(), tracker)) {
            doShowLogMatrix(result);
        }
    }

    /**
     * Affiche le log de fin d'une opération dont le résultat est une valeur entière (un
     * déterminant). Si les matrices résultats sont affichées, la valeur l'est comme une matrice
     * 1x1, avec le poids correspondant (SEL 4.6.1).
     *
     * @param message description de l'opération terminée, non nulle
     * @param value   valeur résultat, non nulle
     * @param tracker compteur du traitement, non nul
     */
    public final void showLog(String message, BigInteger value, CostTracker tracker) {
        Objects.requireNonNull(value, "value");
        if (logAndCharge(message, MatrixSize.ONE, tracker)) {
            doShowLogValue(value);
        }
    }

    /**
     * Ajoute au coût le poids de l'enregistrement du bilan dans un fichier externe (SEL 4.3.4).
     * L'écriture du fichier est faite par {@code mss.report.ReportService}.
     *
     * @param tracker compteur du traitement, non nul
     * @throws IllegalStateException si ce contrôleur ne prend pas en charge l'enregistrement
     */
    public final void chargeReportExport(CostTracker tracker) {
        charge(OutputAction.EXPORT_REPORT, tracker);
    }

    /**
     * Affiche un message d'information, sans poids.
     *
     * @param message texte, non nul
     */
    public final void showMessage(String message) {
        doShowMessage(Objects.requireNonNull(message, "message"));
    }

    /**
     * Affiche une matrice avec un titre, sans poids (utilisé par le bilan).
     *
     * @param title  titre, non nul
     * @param matrix matrice, non nulle
     */
    public final void showMatrix(String title, Matrix matrix) {
        doShowMatrix(Objects.requireNonNull(title, "title"),
                Objects.requireNonNull(matrix, "matrix"));
    }

    /**
     * Affiche la ligne de log après avoir ajouté ses poids.
     *
     * @param message    description de l'opération terminée
     * @param resultSize taille du résultat, pour le poids de son affichage
     * @param tracker    compteur du traitement
     * @return vrai si le résultat doit être affiché sous le log
     */
    private boolean logAndCharge(String message, MatrixSize resultSize, CostTracker tracker) {
        Objects.requireNonNull(message, "message");
        charge(OutputAction.SHOW_LOG, tracker);
        boolean withResult = displaysMatricesInLogs();
        if (withResult) {
            charge(OutputAction.showMatrix(resultSize), tracker);
        }
        doShowLog(message + " - Coût cumulé : " + tracker.total());
        return withResult;
    }

    /**
     * Écrit la ligne de log.
     *
     * @param line ligne de log complète
     */
    protected abstract void doShowLog(String line);

    /**
     * Écrit la matrice résultat sous le log.
     *
     * @param matrix matrice résultat
     */
    protected abstract void doShowLogMatrix(Matrix matrix);

    /**
     * Écrit la valeur résultat (matrice 1x1) sous le log.
     *
     * @param value valeur résultat
     */
    protected abstract void doShowLogValue(BigInteger value);

    /**
     * Écrit un message.
     *
     * @param message texte
     */
    protected abstract void doShowMessage(String message);

    /**
     * Écrit une matrice.
     *
     * @param title  titre
     * @param matrix matrice
     */
    protected abstract void doShowMatrix(String title, Matrix matrix);
}
