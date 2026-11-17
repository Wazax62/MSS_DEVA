package mss.report;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import mss.component.InputMode;
import mss.cost.ActionLine;
import mss.cost.CostSection;
import mss.model.Matrix;
import mss.json.JsonWriter;
import mss.treatment.InputMatrix;

/**
 * Bilan au format JSON (SEL 4.3.4 et 4.11) : les mêmes informations que le bilan en texte, avec
 * les mêmes noms de modes d'entrée et de types d'opération que les plans de test.
 */
public final class ReportJson {

    private ReportJson() {
    }

    /**
     * Met le bilan en forme.
     *
     * @param report bilan, non nul
     * @return le document JSON, terminé par un séparateur de lignes
     */
    public static String render(Report report) {
        Map<String, Object> root = new LinkedHashMap<>();
        Report.ComputerInfo computer = report.computer();
        Map<String, Object> computerJson = new LinkedHashMap<>();
        computerJson.put("nom", computer.name());
        computerJson.put("gestionnaire_saisie", computer.inputManager());
        computerJson.put("memoire", computer.memory());
        computerJson.put("unite_traitement", computer.processingUnit());
        computerJson.put("controleur_sortie", computer.outputManager());
        root.put("ordinateur", computerJson);
        root.put("matrices_entree", report.inputs().stream().map(ReportJson::inputJson).toList());
        root.put("acquisition", sectionJson(report.acquisition()));
        List<Object> operations = new ArrayList<>();
        for (Report.OperationReport operation : report.operations()) {
            operations.add(operationJson(operation));
        }
        root.put("operations", operations);
        report.export().ifPresent(section -> root.put("enregistrement", sectionJson(section)));
        root.put("cout_total", report.totalCost());
        return JsonWriter.write(root, System.lineSeparator());
    }

    private static Map<String, Object> inputJson(InputMatrix input) {
        Map<String, Object> json = new LinkedHashMap<>();
        json.put("id", input.id());
        json.put("mode_entree", input.mode() == InputMode.CSV ? "CSV" : "aleatoire");
        json.put("valeurs", rows(input.matrix()));
        return json;
    }

    private static Map<String, Object> operationJson(Report.OperationReport operation) {
        Map<String, Object> json = new LinkedHashMap<>();
        json.put("type", operation.type().code());
        json.put("description", operation.description());
        Map<String, Object> result = new LinkedHashMap<>();
        operation.result().matrix().ifPresent(matrix -> {
            result.put("type", "matrice");
            result.put("valeurs", rows(matrix));
        });
        operation.result().value().ifPresent(value -> {
            result.put("type", "entier");
            result.put("valeur", value);
        });
        json.put("resultat", result);
        json.putAll(sectionJson(operation.costs()));
        return json;
    }

    private static Map<String, Object> sectionJson(CostSection section) {
        Map<String, Object> json = new LinkedHashMap<>();
        List<Object> actions = new ArrayList<>();
        for (ActionLine line : section.lines()) {
            Map<String, Object> action = new LinkedHashMap<>();
            action.put("composant", line.component());
            action.put("action", line.action());
            action.put("executions", line.executions());
            action.put("poids_unitaire", line.unitWeight());
            action.put("cout", line.cost());
            actions.add(action);
        }
        json.put("actions", actions);
        json.put("cout", section.total());
        return json;
    }

    private static List<Object> rows(Matrix matrix) {
        int dimension = matrix.size().dimension();
        List<Object> rows = new ArrayList<>();
        for (int row = 0; row < dimension; row++) {
            List<Object> cells = new ArrayList<>();
            for (int col = 0; col < dimension; col++) {
                cells.add(matrix.get(row, col));
            }
            rows.add(cells);
        }
        return rows;
    }
}
