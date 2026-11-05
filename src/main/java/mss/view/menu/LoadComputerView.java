package mss.view.menu;

import mss.view.Context;
import mss.view.View;

/**
 * Sélection de l'ordinateur des traitements (UML : LoadComputerView).
 */
public final class LoadComputerView extends View {

    /**
     * Crée l'écran.
     *
     * @param context état partagé, non nul
     */
    public LoadComputerView(Context context) {
        super("Choix de l'ordinateur", new LoadComputerController(context));
    }
}
