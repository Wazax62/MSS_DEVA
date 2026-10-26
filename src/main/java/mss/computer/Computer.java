package mss.computer;

import java.util.Objects;

import mss.component.InputManager;
import mss.component.Memory;
import mss.component.OutputManager;
import mss.component.ProcessingUnit;

/**
 * Ordinateur virtuel : exactement un composant de chaque type (SEL 4.1). Immuable; le type de
 * chaque attribut garantit qu'il ne manque aucun composant et qu'aucun n'est en double.
 */
public final class Computer {

    private final String name;
    private final ProcessingUnit processingUnit;
    private final Memory memory;
    private final InputManager inputManager;
    private final OutputManager outputManager;

    Computer(String name, ProcessingUnit processingUnit, Memory memory,
             InputManager inputManager, OutputManager outputManager) {
        Objects.requireNonNull(name, "name");
        if (name.isBlank()) {
            throw new IllegalArgumentException("Le nom d'un ordinateur ne peut pas être vide");
        }
        this.name = name;
        this.processingUnit = Objects.requireNonNull(processingUnit, "processingUnit");
        this.memory = Objects.requireNonNull(memory, "memory");
        this.inputManager = Objects.requireNonNull(inputManager, "inputManager");
        this.outputManager = Objects.requireNonNull(outputManager, "outputManager");
    }

    /**
     * Retourne le nom de l'ordinateur.
     *
     * @return le nom
     */
    public String name() {
        return name;
    }

    /**
     * Retourne l'unité de traitement.
     *
     * @return l'UT
     */
    public ProcessingUnit processingUnit() {
        return processingUnit;
    }

    /**
     * Retourne la mémoire.
     *
     * @return la mémoire
     */
    public Memory memory() {
        return memory;
    }

    /**
     * Retourne le gestionnaire de saisie.
     *
     * @return le gestionnaire de saisie
     */
    public InputManager inputManager() {
        return inputManager;
    }

    /**
     * Retourne le contrôleur de sortie.
     *
     * @return le contrôleur de sortie
     */
    public OutputManager outputManager() {
        return outputManager;
    }

    @Override
    public String toString() {
        return name + " (" + inputManager.name() + ", " + memory.name() + ", "
                + processingUnit.name() + ", " + outputManager.name() + ")";
    }
}
