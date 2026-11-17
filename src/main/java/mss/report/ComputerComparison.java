package mss.report;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import mss.computer.Computer;
import mss.treatment.TreatmentResult;

/**
 * Tableau comparatif des ordinateurs qui ont exécuté un même plan de test (SEL 4.13) : une ligne
 * par ordinateur, par ordre croissant de coût total, sans interprétation.
 */
public final class ComputerComparison {

    private ComputerComparison() {
    }

    /**
     * Met le tableau en forme.
     *
     * @param results un résultat par ordinateur, dans l'ordre d'exécution, non nul
     * @return le texte, lignes séparées par le séparateur de la plate-forme, sans retour final
     */
    public static String render(List<TreatmentResult> results) {
        List<TreatmentResult> sorted = new ArrayList<>(results);
        sorted.sort(Comparator.comparingInt(TreatmentResult::totalCost));
        TextTable table = new TextTable(List.of("Ordinateur", "Unité de traitement", "Mémoire",
                "Gestionnaire de saisie", "Contrôleur de sortie", "Coût total"),
                false, false, false, false, false, true);
        for (TreatmentResult result : sorted) {
            Computer computer = result.computer();
            table.addRow(computer.name(), computer.processingUnit().name(),
                    computer.memory().name(), computer.inputManager().name(),
                    computer.outputManager().name(), String.valueOf(result.totalCost()));
        }
        List<String> lines = new ArrayList<>();
        lines.add("COMPARAISON DES ORDINATEURS");
        lines.addAll(table.render());
        return String.join(System.lineSeparator(), lines);
    }
}
