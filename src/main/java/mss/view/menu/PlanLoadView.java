package mss.view.menu;

import mss.view.Context;
import mss.view.View;

/**
 * Chargement d'un plan de test JSON (SEL 4.12).
 */
public final class PlanLoadView extends View {

    /**
     * Crée l'écran.
     *
     * @param context état partagé, non nul
     */
    public PlanLoadView(Context context) {
        super("Plan de test", new PlanLoadController(context));
    }
}
