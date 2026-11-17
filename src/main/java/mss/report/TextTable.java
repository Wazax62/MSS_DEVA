package mss.report;

import java.util.ArrayList;
import java.util.List;

/**
 * Tableau en texte aligné : les colonnes sont séparées par « | », la première ligne est l'en-tête
 * et une ligne de tirets la sépare des données. Les colonnes numériques sont alignées à droite.
 */
final class TextTable {

    private static final String SEPARATOR = " | ";

    private final List<String> headers;
    private final boolean[] numeric;
    private final List<List<String>> rows = new ArrayList<>();

    /**
     * Crée un tableau.
     *
     * @param headers en-têtes de colonnes
     * @param numeric pour chaque colonne, vrai si ses valeurs sont alignées à droite
     */
    TextTable(List<String> headers, boolean... numeric) {
        this.headers = List.copyOf(headers);
        this.numeric = numeric.clone();
    }

    /**
     * Ajoute une ligne de données.
     *
     * @param cells une valeur par colonne
     */
    void addRow(String... cells) {
        rows.add(List.of(cells));
    }

    /**
     * Met le tableau en forme.
     *
     * @return les lignes du tableau, sans espace en fin de ligne
     */
    List<String> render() {
        int[] widths = new int[headers.size()];
        for (int col = 0; col < widths.length; col++) {
            widths[col] = headers.get(col).length();
            for (List<String> row : rows) {
                widths[col] = Math.max(widths[col], row.get(col).length());
            }
        }
        List<String> lines = new ArrayList<>();
        lines.add(line(headers, widths, false));
        StringBuilder rule = new StringBuilder();
        for (int col = 0; col < widths.length; col++) {
            rule.append(col == 0 ? "" : "-+-").append("-".repeat(widths[col]));
        }
        lines.add(rule.toString());
        for (List<String> row : rows) {
            lines.add(line(row, widths, true));
        }
        return lines;
    }

    private String line(List<String> cells, int[] widths, boolean data) {
        StringBuilder line = new StringBuilder();
        for (int col = 0; col < widths.length; col++) {
            String cell = cells.get(col);
            String padding = " ".repeat(widths[col] - cell.length());
            line.append(col == 0 ? "" : SEPARATOR);
            line.append(data && numeric[col] ? padding + cell : cell + padding);
        }
        return line.toString().stripTrailing();
    }
}
