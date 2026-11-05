package mss.view.menu;

import mss.view.Context;
import mss.view.View;

/**
 * Exécution d'un traitement et affichage des résultats (UML : ProcessingView).
 */
public final class ProcessingView extends View {

    /**
     * Crée l'écran.
     *
     * @param context état partagé, non nul
     */
    public ProcessingView(Context context) {
        super("Exécution du traitement", new ProcessingController(context));
    }
}
