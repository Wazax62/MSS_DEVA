package mss.view.menu;

import mss.view.Context;
import mss.view.View;

/**
 * Gestion des composants (UML : ComponentManagementView).
 */
public final class ComponentManagementView extends View {

    /**
     * Crée l'écran.
     *
     * @param context état partagé, non nul
     */
    public ComponentManagementView(Context context) {
        super("Gestion des composants", new ComponentManagementController(context));
    }
}
