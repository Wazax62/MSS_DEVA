package mss.computer;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import mss.component.ComponentFactory;
import mss.component.InputManager;
import mss.component.Memory;
import mss.component.OutputManager;
import mss.component.ProcessingUnit;

/**
 * Fabrique d'ordinateurs virtuels (patron Factory, UML : ComputerFactory).
 */
public final class ComputerFactory {

    private static final String PREDEFINED_PREFIX = "Ordinateur";

    /**
     * Assemble un ordinateur. L'unicité du nom parmi les ordinateurs de la session sera vérifiée
     * par le registre de session (DEV V3).
     *
     * @param name           nom, non vide
     * @param processingUnit unité de traitement, non nulle
     * @param memory         mémoire, non nulle
     * @param inputManager   gestionnaire de saisie, non nul
     * @param outputManager  contrôleur de sortie, non nul
     * @return l'ordinateur
     */
    public Computer createComputer(String name, ProcessingUnit processingUnit, Memory memory,
                                   InputManager inputManager, OutputManager outputManager) {
        return new Computer(name, processingUnit, memory, inputManager, outputManager);
    }

    /**
     * Crée Ordinateur1, Ordinateur2 et Ordinateur3 : l'ordinateur N utilise UTN, MémoireN,
     * EntréeN et SortieN (SEL 4.1).
     *
     * @param components fabrique des composants prédéfinis, non nulle
     * @return les trois ordinateurs prédéfinis
     */
    public List<Computer> predefinedComputers(ComponentFactory components) {
        Objects.requireNonNull(components, "components");
        List<ProcessingUnit> units = components.predefinedProcessingUnits();
        List<Memory> memories = components.predefinedMemories();
        List<InputManager> inputs = components.predefinedInputManagers();
        List<OutputManager> outputs = components.predefinedOutputManagers();
        List<Computer> computers = new ArrayList<>();
        for (int i = 0; i < units.size(); i++) {
            computers.add(createComputer(PREDEFINED_PREFIX + (i + 1), units.get(i),
                    memories.get(i), inputs.get(i), outputs.get(i)));
        }
        return List.copyOf(computers);
    }
}
