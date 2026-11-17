package mss.view.menu;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import mss.computer.Computer;
import mss.report.ComputerComparison;
import mss.treatment.TestPlan;
import mss.treatment.TreatmentResult;
import mss.view.Context;
import mss.view.Controller;
import mss.view.Option;

/**
 * Sélection d'un ou plusieurs ordinateurs, puis exécution d'un plan de test (SEL 4.12 et 4.13).
 * Chaque ordinateur exécute le plan en entier et indépendamment, et produit son propre bilan. Si
 * au moins deux ordinateurs ont terminé, un tableau comparatif est affiché. Comme dans l'annexe D,
 * un ordinateur personnalisé peut être créé depuis cet écran.
 */
public final class PlanComputersController extends Controller {

    private final TestPlan plan;
    private final Set<Computer> selected = new LinkedHashSet<>();

    /**
     * Crée le contrôleur.
     *
     * @param context état partagé, non nul
     * @param plan    plan validé, non nul
     */
    public PlanComputersController(Context context, TestPlan plan) {
        super(context);
        this.plan = Objects.requireNonNull(plan, "plan");
    }

    @Override
    public void handleOutput() {
        io().println("Plan : " + plan.name());
        io().println("Choisissez un ou plusieurs ordinateurs (un second choix retire la "
                + "sélection) :");
    }

    @Override
    protected List<Option> getOptions() {
        List<Option> options = new ArrayList<>();
        for (Computer computer : session().computers().all()) {
            String mark = selected.contains(computer) ? "[x] " : "[ ] ";
            options.add(new Option(mark + computer, () -> toggle(computer)));
        }
        options.add(new Option("Créer un nouvel ordinateur personnalisé",
                () -> views().showView(new ComputerCreationView(context()))));
        options.add(new Option("Exécuter le plan sur les ordinateurs sélectionnés ("
                + selected.size() + ")", this::runPlan));
        return options;
    }

    @Override
    protected String backLabel() {
        return "Retour";
    }

    private void toggle(Computer computer) {
        if (!selected.remove(computer)) {
            selected.add(computer);
        }
    }

    private void runPlan() {
        if (selected.isEmpty()) {
            io().error("sélectionnez au moins un ordinateur.");
            return;
        }
        List<TreatmentResult> results = new ArrayList<>();
        for (Computer computer : session().computers().all()) {
            if (selected.contains(computer)) {
                runOn(computer).ifPresent(results::add);
            }
        }
        if (results.size() >= 2) {
            io().println("");
            io().println(ComputerComparison.render(results));
        }
        views().returnToMainMenu();
    }

    private Optional<TreatmentResult> runOn(Computer computer) {
        io().println("");
        io().println("Exécution du plan « " + plan.name() + " » sur " + computer.name());
        try {
            TreatmentResult result = plan.treatment().runOn(computer);
            context().reportService().publish(result);
            return Optional.of(result);
        } catch (ArithmeticException e) {
            io().error("traitement interrompu sur " + computer.name() + ". " + e.getMessage());
            return Optional.empty();
        }
    }
}
