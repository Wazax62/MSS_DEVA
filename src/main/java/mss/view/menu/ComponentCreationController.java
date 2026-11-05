package mss.view.menu;

import java.util.List;

import mss.component.ComponentType;
import mss.view.ComponentWizard;
import mss.view.Context;
import mss.view.Controller;
import mss.view.Option;

/**
 * Création d'un composant personnalisé de l'un des quatre types
 * (UML : ComponentCreationController, SEL 4.3.5). Le testeur peut en créer plusieurs de suite.
 */
public final class ComponentCreationController extends Controller {

    private final ComponentWizard wizard;

    /**
     * Crée le contrôleur.
     *
     * @param context état partagé, non nul
     */
    public ComponentCreationController(Context context) {
        super(context);
        this.wizard = new ComponentWizard(context.io(), context.session());
    }

    @Override
    public void handleOutput() {
        io().println("Quel type de composant souhaitez-vous créer ?");
    }

    @Override
    protected List<Option> getOptions() {
        return List.of(
                new Option(ComponentType.PROCESSING_UNIT.label(), wizard::createProcessingUnit),
                new Option(ComponentType.MEMORY.label(), wizard::createMemory),
                new Option(ComponentType.INPUT_MANAGER.label(), wizard::createInputManager),
                new Option(ComponentType.OUTPUT_MANAGER.label(), wizard::createOutputManager));
    }
}
