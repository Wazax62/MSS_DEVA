package mss.view;

import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import mss.component.Component;
import mss.component.ComponentAction;
import mss.component.ExportFormat;
import mss.component.InputAction;
import mss.component.InputManager;
import mss.component.Memory;
import mss.component.MemoryAction;
import mss.component.OutputAction;
import mss.component.OutputManager;
import mss.component.ProcessingUnit;
import mss.component.ProcessingUnitAction;
import mss.exception.DuplicateNameException;
import mss.registry.NamedRegistry;
import mss.registry.Session;
import mss.weight.WeightTable;

/**
 * Saisie d'un composant personnalisé (SEL 4.3.4 et 4.3.5) : nom unique dans son type, puis un
 * poids de 1 à 15 pour chaque action. Le composant créé est ajouté au registre de la session.
 * Utilisé depuis la gestion des composants et pendant la création d'un ordinateur (annexe D).
 *
 * <p>Saisir 0 comme nom, ou choisir 0 à une question, annule la création.
 */
public final class ComponentWizard {

    private static final String CANCEL = "0";
    private static final String WEIGHT_RANGE = " (" + WeightTable.MIN_WEIGHT + " à "
            + WeightTable.MAX_WEIGHT + ") : ";
    private static final int YES = 1;
    private static final int NO = 2;

    private final ConsoleIO io;
    private final Session session;

    /**
     * Crée l'assistant.
     *
     * @param io      console, non nulle
     * @param session session dont les registres reçoivent les composants, non nulle
     */
    public ComponentWizard(ConsoleIO io, Session session) {
        this.io = Objects.requireNonNull(io, "io");
        this.session = Objects.requireNonNull(session, "session");
    }

    /**
     * Crée une unité de traitement : les six poids sont demandés.
     *
     * @return l'unité créée, ou vide si le testeur annule
     */
    public Optional<ProcessingUnit> createProcessingUnit() {
        io.title("Création d'une unité de traitement");
        NamedRegistry<ProcessingUnit> registry = session.processingUnits();
        return askName(registry, "Nom de l'unité de traitement")
                .map(name -> session.componentFactory().createProcessingUnit(name,
                        askWeights(ProcessingUnitAction.class)))
                .flatMap(unit -> register(registry, unit));
    }

    /**
     * Crée une mémoire : les sept poids sont demandés.
     *
     * @return la mémoire créée, ou vide si le testeur annule
     */
    public Optional<Memory> createMemory() {
        io.title("Création d'une mémoire");
        NamedRegistry<Memory> registry = session.memories();
        return askName(registry, "Nom de la mémoire")
                .map(name -> session.componentFactory().createMemory(name,
                        askWeights(MemoryAction.class)))
                .flatMap(memory -> register(registry, memory));
    }

    /**
     * Crée un gestionnaire de saisie : les huit poids sont demandés.
     *
     * @return le gestionnaire créé, ou vide si le testeur annule
     */
    public Optional<InputManager> createInputManager() {
        io.title("Création d'un gestionnaire de saisie");
        NamedRegistry<InputManager> registry = session.inputManagers();
        return askName(registry, "Nom du gestionnaire de saisie")
                .map(name -> session.componentFactory().createInputManager(name,
                        askWeights(InputAction.class)))
                .flatMap(input -> register(registry, input));
    }

    /**
     * Crée un contrôleur de sortie : poids du log, puis affichage des matrices et enregistrement
     * du bilan, chacun facultatif (SEL 4.3.4).
     *
     * @return le contrôleur créé, ou vide si le testeur annule
     */
    public Optional<OutputManager> createOutputManager() {
        io.title("Création d'un contrôleur de sortie");
        NamedRegistry<OutputManager> registry = session.outputManagers();
        Optional<String> name = askName(registry, "Nom du contrôleur");
        if (name.isEmpty()) {
            return Optional.empty();
        }
        Map<OutputAction, Integer> weights = new EnumMap<>(OutputAction.class);
        weights.put(OutputAction.SHOW_LOG, askWeight(OutputAction.SHOW_LOG));
        Optional<Boolean> display = askYesNo("Le contrôleur permet-il l'affichage des matrices "
                + "résultats dans les logs de suivi ?");
        if (display.isEmpty()) {
            return Optional.empty();
        }
        if (display.get()) {
            OutputAction.matrixDisplayActions()
                    .forEach(action -> weights.put(action, askWeight(action)));
        }
        Optional<Boolean> export = askYesNo("Le contrôleur permet-il l'enregistrement du bilan "
                + "dans un fichier externe ?");
        if (export.isEmpty()) {
            return Optional.empty();
        }
        ExportFormat format = null;
        if (export.get()) {
            Optional<ExportFormat> chosen = askFormat();
            if (chosen.isEmpty()) {
                return Optional.empty();
            }
            format = chosen.get();
            weights.put(OutputAction.EXPORT_REPORT, askWeight(OutputAction.EXPORT_REPORT));
        }
        return register(registry, session.componentFactory()
                .createOutputManager(name.get(), weights, format));
    }

    private Optional<String> askName(NamedRegistry<?> registry, String label) {
        while (true) {
            String name = io.readLine(label + " (0 pour annuler) : ").trim();
            if (name.equals(CANCEL)) {
                return Optional.empty();
            }
            if (name.isEmpty()) {
                io.error("le nom ne peut pas être vide.");
            } else if (registry.contains(name)) {
                io.error(registry.duplicateMessage(name) + " Choisissez un autre nom.");
            } else {
                return Optional.of(name);
            }
        }
    }

    private <A extends Enum<A> & ComponentAction> Map<A, Integer> askWeights(Class<A> type) {
        Map<A, Integer> weights = new EnumMap<>(type);
        for (A action : type.getEnumConstants()) {
            weights.put(action, askWeight(action));
        }
        return weights;
    }

    private int askWeight(ComponentAction action) {
        return io.readInt("Poids - " + action.label() + WEIGHT_RANGE,
                WeightTable.MIN_WEIGHT, WeightTable.MAX_WEIGHT);
    }

    private Optional<Boolean> askYesNo(String question) {
        io.println(question);
        io.println(YES + ". Oui");
        io.println(NO + ". Non");
        io.println("0. Retour");
        int choice = io.readChoice(NO);
        return choice == 0 ? Optional.empty() : Optional.of(choice == YES);
    }

    private Optional<ExportFormat> askFormat() {
        ExportFormat[] formats = ExportFormat.values();
        io.println("Choisissez le format d'enregistrement :");
        for (int i = 0; i < formats.length; i++) {
            io.println((i + 1) + ". " + formats[i]);
        }
        io.println("0. Retour");
        int choice = io.readChoice(formats.length);
        return choice == 0 ? Optional.empty() : Optional.of(formats[choice - 1]);
    }

    private <C extends Component<?>> Optional<C> register(NamedRegistry<C> registry, C component) {
        try {
            registry.register(component);
        } catch (DuplicateNameException e) {
            io.error(e.getMessage());
            return Optional.empty();
        }
        io.println("");
        io.println("Composant créé (" + component.type().label().toLowerCase(Locale.ROOT) + ") :");
        io.println(ComponentFormatter.describe(component));
        return Optional.of(component);
    }
}
