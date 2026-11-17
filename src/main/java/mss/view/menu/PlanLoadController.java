package mss.view.menu;

import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.List;

import mss.exception.InvalidPlanException;
import mss.operation.HighLevelOperation;
import mss.treatment.TestPlan;
import mss.treatment.TestPlanReader;
import mss.view.Context;
import mss.view.Controller;
import mss.view.Option;

/**
 * Chargement d'un plan de test (SEL 4.12). Le plan est validé en entier : au premier défaut il est
 * refusé avec la raison et le testeur peut choisir un autre fichier. Les ordinateurs ne sont
 * proposés qu'une fois le plan accepté.
 */
public final class PlanLoadController extends Controller {

    private static final String CANCEL = "0";
    private static final String QUOTE = "\"";

    /**
     * Crée le contrôleur.
     *
     * @param context état partagé, non nul
     */
    public PlanLoadController(Context context) {
        super(context);
    }

    @Override
    public void handleOutput() {
        io().println("Un plan de test est un fichier JSON créé hors de STPSIV "
                + "(modèle : donnees/plans/plan_modele.json).");
    }

    @Override
    protected List<Option> getOptions() {
        return List.of(new Option("Choisir le fichier du plan de test", this::askPlanFile));
    }

    private void askPlanFile() {
        String path = io().readLine("Chemin du fichier JSON (0 pour annuler) : ").trim();
        if (path.startsWith(QUOTE) && path.endsWith(QUOTE) && path.length() > 1) {
            path = path.substring(1, path.length() - 1);
        }
        if (path.equals(CANCEL)) {
            return;
        }
        try {
            TestPlan plan = TestPlanReader.read(Path.of(path));
            showPlan(plan);
            views().showView(new PlanComputersView(context(), plan));
        } catch (InvalidPlanException e) {
            io().error("plan refusé. " + e.getMessage());
        } catch (InvalidPathException e) {
            io().error("chemin invalide : " + path);
        }
    }

    private void showPlan(TestPlan plan) {
        io().println("Plan « " + plan.name() + " » valide : "
                + plan.treatment().inputs().size() + " matrice(s), "
                + plan.treatment().operations().size() + " opération(s).");
        List<HighLevelOperation> operations = plan.treatment().operations();
        for (int i = 0; i < operations.size(); i++) {
            io().println("  " + (i + 1) + ". " + operations.get(i).describe());
        }
    }
}
