package mss.view.menu;

import java.util.List;

import mss.computer.Computer;
import mss.exception.InvalidOperationException;
import mss.treatment.OperationBuilder;
import mss.treatment.TreatmentResult;
import mss.view.Context;
import mss.view.Controller;
import mss.view.Option;

/**
 * Exécution du traitement préparé (UML : ProcessingController). Les logs de suivi sont affichés
 * par le contrôleur de sortie de l'ordinateur pendant l'exécution; le bilan complet est ensuite
 * affiché et, si le contrôleur le permet, enregistré dans un fichier (SEL 4.11). Les matrices
 * sont supprimées à la fin et le testeur revient au menu principal (SEL 4.14).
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
            context().reportService().publish(result);
        } catch (InvalidOperationException e) {
            io().error("traitement refusé. " + e.getMessage());
        } catch (ArithmeticException e) {
            io().error("traitement interrompu. " + e.getMessage());
        } finally {
            builder.clear();
        }
    }
}
