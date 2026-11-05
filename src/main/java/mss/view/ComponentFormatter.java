package mss.view;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import mss.component.Component;
import mss.component.ComponentType;
import mss.component.OutputAction;
import mss.component.OutputManager;
import mss.computer.Computer;

/**
 * Mise en forme des composants et des ordinateurs pour la console, sur le modèle de l'annexe D
 * de la SEL : le nom, puis une ligne par poids.
 */
public final class ComponentFormatter {

    private static final String INDENT = "    ";
    private static final String YES = "oui";
    private static final String NO = "non";

    private ComponentFormatter() {
    }

    /**
     * Décrit un composant : son nom, puis ses poids et fonctionnalités, indentés.
     *
     * @param component composant, non nul
     * @return le texte, sur plusieurs lignes
     */
    public static String describe(Component<?> component) {
        Objects.requireNonNull(component, "component");
        List<String> lines = new ArrayList<>();
        lines.add(component.name());
        for (String detail : details(component)) {
            lines.add(INDENT + detail);
        }
        return String.join(System.lineSeparator(), lines);
    }

    /**
     * Décrit un ordinateur : son nom, puis chacun de ses quatre composants avec ses poids.
     *
     * @param computer ordinateur, non nul
     * @return le texte, sur plusieurs lignes
     */
    public static String describe(Computer computer) {
        Objects.requireNonNull(computer, "computer");
        List<String> lines = new ArrayList<>();
        lines.add(computer.name());
        List<Component<?>> components = List.of(computer.processingUnit(), computer.memory(),
                computer.inputManager(), computer.outputManager());
        for (Component<?> component : components) {
            lines.add(INDENT + "- " + component.name());
            for (String detail : details(component)) {
                lines.add(INDENT + INDENT + detail);
            }
        }
        return String.join(System.lineSeparator(), lines);
    }

    /**
     * Retourne le libellé de l'option de création d'un composant.
     *
     * @param type type de composant, non nul
     * @return par exemple « Créer une nouvelle mémoire »
     */
    public static String creationLabel(ComponentType type) {
        return switch (Objects.requireNonNull(type, "type")) {
            case PROCESSING_UNIT -> "Créer une nouvelle unité de traitement";
            case MEMORY -> "Créer une nouvelle mémoire";
            case INPUT_MANAGER -> "Créer un nouveau gestionnaire de saisie";
            case OUTPUT_MANAGER -> "Créer un nouveau contrôleur de sortie";
        };
    }

    /**
     * Retourne le message affiché après la sélection d'un composant.
     *
     * @param type type de composant, non nul
     * @return par exemple « Mémoire sélectionnée »
     */
    public static String selectionLabel(ComponentType type) {
        return switch (Objects.requireNonNull(type, "type")) {
            case PROCESSING_UNIT -> "Unité de traitement sélectionnée";
            case MEMORY -> "Mémoire sélectionnée";
            case INPUT_MANAGER -> "Gestionnaire de saisie sélectionné";
            case OUTPUT_MANAGER -> "Contrôleur de sortie sélectionné";
        };
    }

    private static List<String> details(Component<?> component) {
        if (component instanceof OutputManager output) {
            return outputDetails(output);
        }
        List<String> lines = new ArrayList<>();
        component.weightsByLabel().forEach((label, weight) -> lines.add(label + " : " + weight));
        return lines;
    }

    private static List<String> outputDetails(OutputManager output) {
        List<String> lines = new ArrayList<>();
        lines.add(weightLine(output, OutputAction.SHOW_LOG));
        boolean display = output.displaysMatricesInLogs();
        lines.add("Affichage des matrices résultats dans les logs de suivi : " + yesNo(display));
        if (display) {
            for (OutputAction action : OutputAction.matrixDisplayActions()) {
                lines.add(weightLine(output, action));
            }
        }
        lines.add("Bilan console : " + YES);
        lines.add("Enregistrement du bilan : " + yesNo(output.exportFormat().isPresent()));
        output.exportFormat().ifPresent(format -> {
            lines.add("Format : " + format);
            lines.add(weightLine(output, OutputAction.EXPORT_REPORT));
        });
        return lines;
    }

    private static String weightLine(OutputManager output, OutputAction action) {
        return action.label() + " : " + output.weights().weightOf(action);
    }

    private static String yesNo(boolean value) {
        return value ? YES : NO;
    }
}
