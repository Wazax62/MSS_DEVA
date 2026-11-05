package mss.view.menu;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

import mss.component.Component;
import mss.component.ComponentType;
import mss.component.InputManager;
import mss.component.Memory;
import mss.component.OutputManager;
import mss.component.ProcessingUnit;
import mss.computer.Computer;
import mss.exception.DuplicateNameException;
import mss.registry.NamedRegistry;
import mss.view.ComponentFormatter;
import mss.view.ComponentWizard;
import mss.view.Context;
import mss.view.Controller;
import mss.view.Option;

/**
 * Création d'un ordinateur personnalisé (UML : ComputerCreationController, SEL 4.1, annexe D).
 *
 * <p>Déroulement : nom unique, puis un composant de chaque type dans l'ordre UT, mémoire,
 * gestionnaire de saisie, contrôleur de sortie. À chaque étape, le testeur choisit un composant
 * existant ou en crée un; l'option 0 revient à l'étape précédente. Un récapitulatif permet
 * ensuite de confirmer, de modifier un composant ou d'annuler.
 */
public final class ComputerCreationController extends Controller {

    private static final String CANCEL = "0";
    private static final int STEP_COUNT = 4;
    private static final int CONFIRM = 1;
    private static final int MODIFY = 2;
    private static final int YES = 1;
    private static final int NO = 2;

    private final ComponentWizard wizard;
    private String computerName;
    private ProcessingUnit processingUnit;
    private Memory memory;
    private InputManager inputManager;
    private OutputManager outputManager;

    /**
     * Crée le contrôleur.
     *
     * @param context état partagé, non nul
     */
    public ComputerCreationController(Context context) {
        super(context);
        this.wizard = new ComponentWizard(context.io(), context.session());
    }

    @Override
    public void handleInput() {
        boolean componentsChosen = false;
        while (!componentsChosen && askComputerName()) {
            componentsChosen = askAllComponents();
        }
        if (componentsChosen) {
            askForConfirmation();
        } else {
            io().println("Création de l'ordinateur annulée.");
        }
        views().rollback();
    }

    @Override
    protected List<Option> getOptions() {
        return List.of();
    }

    private boolean askComputerName() {
        NamedRegistry<Computer> computers = session().computers();
        while (true) {
            String name = io().readLine("Nom de l'ordinateur (0 pour annuler) : ").trim();
            if (name.equals(CANCEL)) {
                return false;
            }
            if (name.isEmpty()) {
                io().error("le nom ne peut pas être vide.");
            } else if (computers.contains(name)) {
                io().error(computers.duplicateMessage(name) + " Choisissez un autre nom.");
            } else {
                computerName = name;
                return true;
            }
        }
    }

    private boolean askAllComponents() {
        int step = 0;
        while (step < STEP_COUNT) {
            if (askStep(step)) {
                step++;
            } else if (step == 0) {
                return false;
            } else {
                step--;
            }
        }
        return true;
    }

    private boolean askStep(int step) {
        return switch (step) {
            case 0 -> askProcessingUnit();
            case 1 -> askMemory();
            case 2 -> askInputManager();
            default -> askOutputManager();
        };
    }

    private boolean askProcessingUnit() {
        Optional<ProcessingUnit> chosen = showComponentList(ComponentType.PROCESSING_UNIT,
                session().processingUnits(), wizard::createProcessingUnit);
        chosen.ifPresent(unit -> processingUnit = unit);
        return chosen.isPresent();
    }

    private boolean askMemory() {
        Optional<Memory> chosen = showComponentList(ComponentType.MEMORY,
                session().memories(), wizard::createMemory);
        chosen.ifPresent(selected -> memory = selected);
        return chosen.isPresent();
    }

    private boolean askInputManager() {
        Optional<InputManager> chosen = showComponentList(ComponentType.INPUT_MANAGER,
                session().inputManagers(), wizard::createInputManager);
        chosen.ifPresent(input -> inputManager = input);
        return chosen.isPresent();
    }

    private boolean askOutputManager() {
        Optional<OutputManager> chosen = showComponentList(ComponentType.OUTPUT_MANAGER,
                session().outputManagers(), wizard::createOutputManager);
        chosen.ifPresent(output -> outputManager = output);
        return chosen.isPresent();
    }

    private <C extends Component<?>> Optional<C> showComponentList(
            ComponentType type, NamedRegistry<C> registry, Supplier<Optional<C>> creator) {
        while (true) {
            io().title("Choix - " + type.label());
            List<C> available = registry.all();
            for (int i = 0; i < available.size(); i++) {
                io().println((i + 1) + ". " + ComponentFormatter.describe(available.get(i)));
            }
            io().println((available.size() + 1) + ". " + ComponentFormatter.creationLabel(type));
            io().println("0. Retour");
            int choice = io().readChoice(available.size() + 1);
            if (choice == 0) {
                return Optional.empty();
            }
            Optional<C> selected = choice <= available.size()
                    ? Optional.of(available.get(choice - 1))
                    : creator.get().filter(created -> askToUseComponent());
            if (selected.isPresent()) {
                io().println(ComponentFormatter.selectionLabel(type) + " : "
                        + selected.get().name());
                return selected;
            }
        }
    }

    private boolean askToUseComponent() {
        io().println("Utiliser ce composant ?");
        io().println(YES + ". Oui");
        io().println(NO + ". Non");
        io().println("0. Retour");
        return io().readChoice(NO) == YES;
    }

    private void askForConfirmation() {
        while (true) {
            showComputerCreationSummary();
            io().println(CONFIRM + ". Confirmer la création");
            io().println(MODIFY + ". Modifier un composant");
            io().println("0. Annuler");
            int choice = io().readChoice(MODIFY);
            if (choice == CONFIRM) {
                createComputer();
                return;
            }
            if (choice == 0) {
                io().println("Création de l'ordinateur annulée.");
                return;
            }
            askComponentToModify();
        }
    }

    private void showComputerCreationSummary() {
        io().title("Récapitulatif de l'ordinateur");
        io().println("Nom : " + computerName);
        io().println(ComponentType.PROCESSING_UNIT.label() + " : " + processingUnit.name());
        io().println(ComponentType.MEMORY.label() + " : " + memory.name());
        io().println(ComponentType.INPUT_MANAGER.label() + " : " + inputManager.name());
        io().println(ComponentType.OUTPUT_MANAGER.label() + " : " + outputManager.name());
    }

    private void askComponentToModify() {
        ComponentType[] types = ComponentType.values();
        io().println("Quel composant souhaitez-vous modifier ?");
        for (int i = 0; i < types.length; i++) {
            io().println((i + 1) + ". " + types[i].label());
        }
        io().println("0. Retour");
        int choice = io().readChoice(types.length);
        if (choice > 0) {
            askStep(choice - 1);
        }
    }

    private void createComputer() {
        Computer computer = session().computerFactory().createComputer(computerName,
                processingUnit, memory, inputManager, outputManager);
        try {
            session().computers().register(computer);
        } catch (DuplicateNameException e) {
            io().error(e.getMessage());
            return;
        }
        io().println("Ordinateur \"" + computerName + "\" créé avec succès. Il est maintenant "
                + "disponible pour les traitements effectués pendant la session.");
    }
}
