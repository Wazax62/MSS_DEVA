package mss.view.menu;

import mss.view.Context;
import mss.view.View;

/**
 * Création d'un composant personnalisé (UML : ComponentCreationView).
 */
public final class ComponentCreationView extends View {

    /**
     * Crée l'écran.
     *
     * @param context état partagé, non nul
     */
    public ComponentCreationView(Context context) {
        super("Création d'un composant personnalisé", new ComponentCreationController(context));
    }
}
