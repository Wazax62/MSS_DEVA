package mss.view.menu;

import mss.view.Context;
import mss.view.View;

/**
 * Préparation d'un traitement manuel (UML : OperationView).
 */
public final class OperationView extends View {

    /**
     * Crée l'écran.
     *
     * @param context état partagé, non nul
     */
    public OperationView(Context context) {
        super("Traitement manuel", new OperationController(context));
    }
}
