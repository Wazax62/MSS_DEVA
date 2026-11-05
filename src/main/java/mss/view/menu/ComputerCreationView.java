package mss.view.menu;

import mss.view.Context;
import mss.view.View;

/**
 * Création d'un ordinateur personnalisé (UML : ComputerCreationView, SEL annexe D).
 */
public final class ComputerCreationView extends View {

    /**
     * Crée l'écran.
     *
     * @param context état partagé, non nul
     */
    public ComputerCreationView(Context context) {
        super("Création d'un ordinateur", new ComputerCreationController(context));
    }
}
