package mss.view.menu;

import mss.view.Context;
import mss.view.View;

/**
 * Liste des composants par type (UML : ComponentListView).
 */
public final class ComponentListView extends View {

    /**
     * Crée l'écran.
     *
     * @param context état partagé, non nul
     */
    public ComponentListView(Context context) {
        super("Composants disponibles", new ComponentListController(context));
    }
}
