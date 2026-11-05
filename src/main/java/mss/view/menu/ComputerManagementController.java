package mss.view.menu;

import java.util.List;

import mss.view.Context;
import mss.view.Controller;
import mss.view.Option;

/**
 * Gestion des ordinateurs (UML : ComputerManagementController, SEL CU2 et CU3).
 */
public final class ComputerManagementController extends Controller {

    /**
     * Crée le contrôleur.
     *
     * @param context état partagé, non nul
     */
    public ComputerManagementController(Context context) {
        super(context);
    }

    @Override
    protected List<Option> getOptions() {
        return List.of(
                new Option("Afficher les ordinateurs disponibles",
                        this::openShowComputerListView),
                new Option("Créer un ordinateur personnalisé", this::openComputerCreationView),
                new Option("Sélectionner l'ordinateur des traitements",
                        this::openLoadComputerView));
    }

    private void openShowComputerListView() {
        views().showView(new ComputerListView(context()));
    }

    private void openComputerCreationView() {
        views().showView(new ComputerCreationView(context()));
    }

    private void openLoadComputerView() {
        views().showView(new LoadComputerView(context()));
    }
}
