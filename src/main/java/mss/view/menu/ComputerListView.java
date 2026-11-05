package mss.view.menu;

import mss.view.Context;
import mss.view.View;

/**
 * Liste des ordinateurs disponibles (UML : ComputerListView).
 */
public final class ComputerListView extends View {

    /**
     * Crée l'écran.
     *
     * @param context état partagé, non nul
     */
    public ComputerListView(Context context) {
        super("Ordinateurs disponibles", new ComputerListController(context));
    }
}
