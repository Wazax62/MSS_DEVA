package mss.view.menu;

import java.util.List;

import mss.view.Context;
import mss.view.Controller;
import mss.view.Option;

/**
 * Gestion des composants (UML : ComponentManagementController, SEL CU1).
 */
public final class ComponentManagementController extends Controller {

    /**
     * Crée le contrôleur.
     *
     * @param context état partagé, non nul
     */
    public ComponentManagementController(Context context) {
        super(context);
    }

    @Override
    protected List<Option> getOptions() {
        return List.of(
                new Option("Afficher les composants disponibles",
                        this::openShowComponentListView),
                new Option("Créer un composant personnalisé", this::openComponentCreationView));
    }

    private void openShowComponentListView() {
        views().showView(new ComponentListView(context()));
    }

    private void openComponentCreationView() {
        views().showView(new ComponentCreationView(context()));
    }
}
