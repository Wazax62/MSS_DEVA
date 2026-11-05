package mss.view.menu;

import java.util.List;

import mss.component.Component;
import mss.component.ComponentType;
import mss.view.ComponentFormatter;
import mss.view.Context;
import mss.view.Controller;
import mss.view.Option;

/**
 * Liste des composants disponibles, prédéfinis et personnalisés, par type
 * (UML : ComponentListController).
 */
public final class ComponentListController extends Controller {

    /**
     * Crée le contrôleur.
     *
     * @param context état partagé, non nul
     */
    public ComponentListController(Context context) {
        super(context);
    }

    @Override
    public void handleOutput() {
        showComponentList(ComponentType.PROCESSING_UNIT, session().processingUnits().all());
        showComponentList(ComponentType.MEMORY, session().memories().all());
        showComponentList(ComponentType.INPUT_MANAGER, session().inputManagers().all());
        showComponentList(ComponentType.OUTPUT_MANAGER, session().outputManagers().all());
    }

    @Override
    protected List<Option> getOptions() {
        return List.of();
    }

    private void showComponentList(ComponentType type, List<? extends Component<?>> components) {
        io().println("");
        io().println("--- " + type.label() + " ---");
        components.forEach(component -> io().println(ComponentFormatter.describe(component)));
    }
}
