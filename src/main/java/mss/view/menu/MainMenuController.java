package mss.view.menu;

import java.util.List;

import mss.view.Context;
import mss.view.Controller;
import mss.view.Option;

/**
 * Menu principal (UML : MainMenuController). L'option 0 quitte STPSIV : les composants et
 * ordinateurs personnalisés sont alors perdus (SEL 4.14).
 */
public final class MainMenuController extends Controller {

    /**
     * Crée le contrôleur.
     *
     * @param context état partagé, non nul
     */
    public MainMenuController(Context context) {
        super(context);
    }

    @Override
    public void handleOutput() {
        io().println(context().computer()
                .map(computer -> "Ordinateur sélectionné : " + computer)
                .orElse("Aucun ordinateur sélectionné"));
        io().println("Que souhaitez-vous faire ?");
    }

    @Override
    protected List<Option> getOptions() {
        return List.of(
                new Option("Gérer les composants", this::openComponentManagementView),
                new Option("Gérer les ordinateurs", this::openComputerManagementView),
                new Option("Effectuer un traitement manuel", this::openOperationView),
                new Option("Charger un plan de test", this::openPlanView));
    }

    @Override
    protected String backLabel() {
        return "Quitter";
    }

    @Override
    protected void goBack() {
        io().println("Fin de la session. Les composants et ordinateurs personnalisés "
                + "ne sont pas conservés.");
        views().quit();
    }

    private void openComponentManagementView() {
        views().showView(new ComponentManagementView(context()));
    }

    private void openComputerManagementView() {
        views().showView(new ComputerManagementView(context()));
    }

    private void openPlanView() {
        views().showView(new PlanLoadView(context()));
    }

    private void openOperationView() {
        views().showView(new OperationView(context()));
        if (context().computer().isEmpty()) {
            views().showView(new LoadComputerView(context()));
        }
    }
}
