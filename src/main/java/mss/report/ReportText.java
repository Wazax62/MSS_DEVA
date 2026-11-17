package mss.report;

import java.util.ArrayList;
import java.util.List;

import mss.cost.ActionLine;
import mss.cost.CostSection;
import mss.model.Matrix;
import mss.treatment.InputMatrix;

/**
 * Bilan en texte (SEL 4.11), identique à l'affichage console et au fichier TXT.
 */
public final class ReportText {

    private static final String INDENT = "    ";
    private static final List<String> HEADERS = List.of("Composant", "Action", "Exécutions",
            "Poids unitaire", "Coût");

    private ReportText() {
    }

    /**
     * Met le bilan en forme.
     *
     * @param report bilan, non nul
     * @return le texte, lignes séparées par le séparateur de la plate-forme, sans retour final
     */
    public static String render(Report report) {
        List<String> lines = new ArrayList<>();
        lines.add("BILAN DU TRAITEMENT");
        lines.add("");
        Report.ComputerInfo computer = report.computer();
        lines.add("Ordinateur utilisé : " + computer.name());
        lines.add("  Gestionnaire de saisie : " + computer.inputManager());
        lines.add("  Mémoire : " + computer.memory());
        lines.add("  Unité de traitement : " + computer.processingUnit());
        lines.add("  Contrôleur de sortie : " + computer.outputManager());
        lines.add("");
        lines.add("Matrices d'entrée");
        for (InputMatrix input : report.inputs()) {
            lines.add("Matrice " + input.id() + " - " + input.mode().label() + " ("
                    + input.matrix().size().label() + ") :");
            lines.addAll(matrixLines(input.matrix()));
        }
        lines.add("");
        addSection(lines, report.acquisition());
        int number = 1;
        for (Report.OperationReport operation : report.operations()) {
            lines.add("");
            lines.add("Opération " + number++ + " : " + operation.description());
            operation.result().matrix().ifPresent(matrix -> {
                lines.add("Résultat :");
                lines.addAll(matrixLines(matrix));
            });
            operation.result().value().ifPresent(
                    value -> lines.add("Résultat : valeur entière " + value));
            addSection(lines, operation.costs());
        }
        report.export().ifPresent(section -> {
            lines.add("");
            addSection(lines, section);
        });
        lines.add("");
        lines.add("Coût total du traitement : " + report.totalCost());
        return String.join(System.lineSeparator(), lines);
    }

    private static void addSection(List<String> lines, CostSection section) {
        lines.add(section.title() + " - actions pondérées :");
        TextTable table = new TextTable(HEADERS, false, false, true, true, true);
        for (ActionLine line : section.lines()) {
            table.addRow(line.component(), line.action(), String.valueOf(line.executions()),
                    String.valueOf(line.unitWeight()), String.valueOf(line.cost()));
        }
        lines.addAll(table.render());
        lines.add("Coût de l'étape : " + section.total());
    }

    private static List<String> matrixLines(Matrix matrix) {
        int dimension = matrix.size().dimension();
        int width = 1;
        for (int row = 0; row < dimension; row++) {
            for (int col = 0; col < dimension; col++) {
                width = Math.max(width, String.valueOf(matrix.get(row, col)).length());
            }
        }
        List<String> lines = new ArrayList<>();
        for (int row = 0; row < dimension; row++) {
            StringBuilder line = new StringBuilder(INDENT);
            for (int col = 0; col < dimension; col++) {
                line.append(String.format("%" + width + "d ", matrix.get(row, col)));
            }
            lines.add(line.toString().stripTrailing());
        }
        return lines;
    }
}
