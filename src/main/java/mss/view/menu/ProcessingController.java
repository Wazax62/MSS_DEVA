package mss.view.menu;

import java.util.List;

import mss.component.OutputManager;
import mss.computer.Computer;
import mss.exception.InvalidOperationException;
import mss.operation.OperationResult;
import mss.treatment.InputMatrix;
import mss.treatment.OperationBuilder;
import mss.treatment.TreatmentResult;
import mss.view.Context;
import mss.view.Controller;
import mss.view.Option;

/**
 * Exécution du traitement préparé (UML : ProcessingController). Les logs de suivi et les
 * résultats sont affichés par le contrôleur de sortie de l'ordinateur. Les matrices sont
 * ensuite supprimées et le testeur revient au menu principal (SEL 4.14).
 *
 * <p>Le bilan complet (SEL 4.11) et son enregistrement dans un fichier arrivent en DEV V4.
 */
public final class ProcessingController extends Controller {

    private boolean executed;

    /**
     * Crée le contrôleur.
     *
     * @param context état partagé, non nul
     */
    public ProcessingController(Context context) {
        super(context);
    }

    @Override
    public void handleOutput() {
        if (!executed) {
            executed = true;
            executeOperation();
        }
    }

    @Override
    protected List<Option> getOptions() {
        return List.of();
    }

    @Override
    protected String backLabel() {
        return "Retour au menu principal";
    }

    @Override
    protected void goBack() {
        views().returnToMainMenu();
    }

    private void executeOperation() {
        OperationBuilder builder = context().currentOperationBuilder();
        Computer computer = context().computer().orElseThrow();
        try {
            TreatmentResult result = builder.build().runOn(computer);
            showResults(result);
        } catch (InvalidOperationException e) {
            io().error("traitement refusé. " + e.getMessage());
        } catch (ArithmeticException e) {
            io().error("traitement interrompu. " + e.getMessage());
        } finally {
            builder.clear();
        }
    }

    private static void showResults(TreatmentResult result) {
        OutputManager output = result.computer().outputManager();
        output.showMessage("");
        output.showMessage("Résultats sur " + result.computer());
        for (InputMatrix input : result.inputs()) {
            output.showMatrix("Matrice " + input.id() + " (" + input.mode().label() + ")",
                    input.matrix());
        }
        for (OperationResult operation : result.results()) {
            String title = "Résultat - " + operation.operation().describe();
            operation.matrix().ifPresent(matrix -> output.showMatrix(title, matrix));
            operation.value().ifPresent(value -> output.showMessage(title + " : " + value));
        }
        output.showMessage("Coût total : " + result.totalCost());
    }
}
