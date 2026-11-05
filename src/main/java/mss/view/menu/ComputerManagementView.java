package mss.view.menu;

import mss.view.Context;
import mss.view.View;

/**
 * Gestion des ordinateurs (UML : ComputerManagementView).
 */
public final class ComputerManagementView extends View {

    /**
     * Crée l'écran.
     *
     * @param context état partagé, non nul
     */
    public ComputerManagementView(Context context) {
        super("Gestion des ordinateurs", new ComputerManagementController(context));
    }
}
