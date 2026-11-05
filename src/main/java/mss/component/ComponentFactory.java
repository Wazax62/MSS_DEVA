package mss.component;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.function.IntFunction;

import mss.weight.WeightTable;

/**
 * Fabrique de composants (patron Factory, UML : ComponentFactory). Crée les douze composants
 * prédéfinis et, à partir de DEV V3, les composants personnalisés saisis par le testeur.
 */
public final class ComponentFactory {

    private static final String PROCESSING_UNIT_PREFIX = "UT";
    private static final String MEMORY_PREFIX = "Mémoire";
    private static final String INPUT_PREFIX = "Entrée";
    private static final String OUTPUT_PREFIX = "Sortie";

    private final Random random;
    private final PrintStream out;

    /**
     * Crée la fabrique; les contrôleurs de sortie écrivent sur la sortie standard.
     *
     * @param random générateur partagé par les gestionnaires de saisie, non nul
     */
    public ComponentFactory(Random random) {
        this(random, System.out);
    }

    /**
     * Crée la fabrique avec le flux d'affichage des contrôleurs de sortie.
     *
     * @param random générateur partagé par les gestionnaires de saisie, non nul
     * @param out    flux sur lequel les contrôleurs de sortie écrivent, non nul
     */
    public ComponentFactory(Random random, PrintStream out) {
        this.random = Objects.requireNonNull(random, "random");
        this.out = Objects.requireNonNull(out, "out");
    }

    /**
     * Crée une unité de traitement.
     *
     * @param name    nom, non vide
     * @param weights poids des six actions
     * @return l'unité de traitement
     */
    public ProcessingUnit createProcessingUnit(String name,
                                               Map<ProcessingUnitAction, Integer> weights) {
        return new StandardProcessingUnit(name, new WeightTable<>(weights));
    }

    /**
     * Crée une mémoire.
     *
     * @param name    nom, non vide
     * @param weights poids des sept actions
     * @return la mémoire
     */
    public Memory createMemory(String name, Map<MemoryAction, Integer> weights) {
        return new StandardMemory(name, new WeightTable<>(weights));
    }

    /**
     * Crée un gestionnaire de saisie.
     *
     * @param name    nom, non vide
     * @param weights poids des huit actions
     * @return le gestionnaire de saisie
     */
    public InputManager createInputManager(String name, Map<InputAction, Integer> weights) {
        return new StandardInputManager(name, new WeightTable<>(weights), random);
    }

    /**
     * Crée un contrôleur de sortie en console.
     *
     * @param name         nom, non vide
     * @param weights      poids des actions prises en charge
     * @param exportFormat format d'enregistrement du bilan, ou {@code null}
     * @return le contrôleur de sortie
     */
    public OutputManager createOutputManager(String name, Map<OutputAction, Integer> weights,
                                             ExportFormat exportFormat) {
        return new ConsoleOutputManager(name, new WeightTable<>(weights), exportFormat, out);
    }

    /**
     * Crée UT1, UT2 et UT3.
     *
     * @return les trois unités de traitement prédéfinies
     */
    public List<ProcessingUnit> predefinedProcessingUnits() {
        return predefined(i -> createProcessingUnit(PROCESSING_UNIT_PREFIX + (i + 1),
                PredefinedWeights.processingUnit(i)));
    }

    /**
     * Crée Mémoire1, Mémoire2 et Mémoire3.
     *
     * @return les trois mémoires prédéfinies
     */
    public List<Memory> predefinedMemories() {
        return predefined(i -> createMemory(MEMORY_PREFIX + (i + 1), PredefinedWeights.memory(i)));
    }

    /**
     * Crée Entrée1, Entrée2 et Entrée3.
     *
     * @return les trois gestionnaires de saisie prédéfinis
     */
    public List<InputManager> predefinedInputManagers() {
        return predefined(i -> createInputManager(INPUT_PREFIX + (i + 1),
                PredefinedWeights.input(i)));
    }

    /**
     * Crée Sortie1, Sortie2 et Sortie3.
     *
     * @return les trois contrôleurs de sortie prédéfinis
     */
    public List<OutputManager> predefinedOutputManagers() {
        return predefined(i -> createOutputManager(OUTPUT_PREFIX + (i + 1),
                PredefinedWeights.output(i), PredefinedWeights.outputFormat(i)));
    }

    private static <C> List<C> predefined(IntFunction<C> creator) {
        List<C> components = new ArrayList<>();
        for (int i = 0; i < PredefinedWeights.PREDEFINED_COUNT; i++) {
            components.add(creator.apply(i));
        }
        return List.copyOf(components);
    }
}
