package mss.view.menu;

import mss.treatment.TestPlan;
import mss.view.Context;
import mss.view.View;

/**
 * Choix des ordinateurs qui exécutent un plan de test (SEL 4.12).
 */
public final class PlanComputersView extends View {

    /**
     * Crée l'écran.
     *
     * @param context état partagé, non nul
     * @param plan    plan validé, non nul
     */
    public PlanComputersView(Context context, TestPlan plan) {
        super("Choix des ordinateurs", new PlanComputersController(context, plan));
    }
}
