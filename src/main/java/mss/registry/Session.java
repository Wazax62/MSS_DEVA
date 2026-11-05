package mss.registry;

import java.util.Objects;

import mss.component.Component;
import mss.component.ComponentFactory;
import mss.component.InputManager;
import mss.component.Memory;
import mss.component.OutputManager;
import mss.component.ProcessingUnit;
import mss.computer.Computer;
import mss.computer.ComputerFactory;

/**
 * Données conservées pendant une session de STPSIV : un registre par type de composant et le
 * registre des ordinateurs (SEL 4.14). Les éléments prédéfinis y sont chargés au lancement; les
 * éléments personnalisés y sont ajoutés au fil de la session et ne sont jamais sauvegardés.
 */
public final class Session {

    private final ComponentFactory componentFactory;
    private final ComputerFactory computerFactory;
    private final NamedRegistry<ProcessingUnit> processingUnits;
    private final NamedRegistry<Memory> memories;
    private final NamedRegistry<InputManager> inputManagers;
    private final NamedRegistry<OutputManager> outputManagers;
    private final NamedRegistry<Computer> computers;

    /**
     * Ouvre une session avec les 12 composants et les 3 ordinateurs prédéfinis.
     *
     * @param componentFactory fabrique des composants, non nulle
     * @param computerFactory  fabrique des ordinateurs, non nulle
     */
    public Session(ComponentFactory componentFactory, ComputerFactory computerFactory) {
        this.componentFactory = Objects.requireNonNull(componentFactory, "componentFactory");
        this.computerFactory = Objects.requireNonNull(computerFactory, "computerFactory");
        this.processingUnits = new NamedRegistry<>("Une unité de traitement nommée",
                Component::name, componentFactory.predefinedProcessingUnits());
        this.memories = new NamedRegistry<>("Une mémoire nommée",
                Component::name, componentFactory.predefinedMemories());
        this.inputManagers = new NamedRegistry<>("Un gestionnaire de saisie nommé",
                Component::name, componentFactory.predefinedInputManagers());
        this.outputManagers = new NamedRegistry<>("Un contrôleur de sortie nommé",
                Component::name, componentFactory.predefinedOutputManagers());
        this.computers = new NamedRegistry<>("Un ordinateur nommé", Computer::name,
                computerFactory.createPredefinedComputers(processingUnits.all(), memories.all(),
                        inputManagers.all(), outputManagers.all()));
    }

    /**
     * Retourne la fabrique des composants.
     *
     * @return la fabrique
     */
    public ComponentFactory componentFactory() {
        return componentFactory;
    }

    /**
     * Retourne la fabrique des ordinateurs.
     *
     * @return la fabrique
     */
    public ComputerFactory computerFactory() {
        return computerFactory;
    }

    /**
     * Retourne le registre des unités de traitement.
     *
     * @return le registre
     */
    public NamedRegistry<ProcessingUnit> processingUnits() {
        return processingUnits;
    }

    /**
     * Retourne le registre des mémoires.
     *
     * @return le registre
     */
    public NamedRegistry<Memory> memories() {
        return memories;
    }

    /**
     * Retourne le registre des gestionnaires de saisie.
     *
     * @return le registre
     */
    public NamedRegistry<InputManager> inputManagers() {
        return inputManagers;
    }

    /**
     * Retourne le registre des contrôleurs de sortie.
     *
     * @return le registre
     */
    public NamedRegistry<OutputManager> outputManagers() {
        return outputManagers;
    }

    /**
     * Retourne le registre des ordinateurs.
     *
     * @return le registre
     */
    public NamedRegistry<Computer> computers() {
        return computers;
    }
}
