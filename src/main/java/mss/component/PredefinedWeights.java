package mss.component;

import java.util.EnumMap;
import java.util.Map;

/**
 * Poids imposés des composants prédéfinis, recopiés des tableaux 4 à 7 de la SEL.
 * Chaque tableau a une ligne par action (dans l'ordre de l'énumération) et une colonne par
 * implémentation (1, 2, 3). Le testeur ne peut pas modifier ces valeurs.
 */
final class PredefinedWeights {

    /** Nombre d'implémentations prédéfinies par type de composant. */
    static final int PREDEFINED_COUNT = 3;

    /** Tableau 4 : UT1, UT2, UT3. */
    private static final int[][] PROCESSING_UNIT = {
        {2, 5, 4},
        {7, 3, 5},
        {3, 5, 2},
        {3, 4, 2},
        {6, 3, 5},
        {1, 2, 4},
    };

    /** Tableau 5 : Mémoire1, Mémoire2, Mémoire3. */
    private static final int[][] MEMORY = {
        {2, 1, 3},
        {2, 3, 1},
        {1, 1, 2},
        {1, 2, 2},
        {2, 3, 3},
        {4, 4, 5},
        {8, 6, 7},
    };

    /** Tableau 6 : Entrée1, Entrée2, Entrée3. */
    private static final int[][] INPUT = {
        {1, 2, 3},
        {2, 3, 4},
        {4, 4, 5},
        {8, 6, 7},
        {2, 1, 3},
        {3, 2, 4},
        {5, 3, 6},
        {8, 5, 9},
    };

    /** Tableau 7 : affichage d'un log de suivi pour Sortie1, Sortie2, Sortie3. */
    private static final int[] OUTPUT_LOG = {2, 1, 3};

    /** Tableau 7 : affichage des matrices 1x1 à 16x16; Sortie1 ne le prend pas en charge. */
    private static final int[][] OUTPUT_MATRIX_DISPLAY = {
        null,
        {1, 2, 3, 4, 6},
        {1, 1, 2, 3, 5},
    };

    /** Tableau 7 : enregistrement du bilan; Sortie1 ne le prend pas en charge. */
    private static final Integer[] OUTPUT_EXPORT = {null, 4, 2};

    /** Tableau 7 : format d'enregistrement du bilan. */
    private static final ExportFormat[] OUTPUT_FORMAT = {null, ExportFormat.TXT, ExportFormat.JSON};

    private PredefinedWeights() {
    }

    static Map<ProcessingUnitAction, Integer> processingUnit(int index) {
        return column(ProcessingUnitAction.class, PROCESSING_UNIT, index);
    }

    static Map<MemoryAction, Integer> memory(int index) {
        return column(MemoryAction.class, MEMORY, index);
    }

    static Map<InputAction, Integer> input(int index) {
        return column(InputAction.class, INPUT, index);
    }

    static Map<OutputAction, Integer> output(int index) {
        Map<OutputAction, Integer> weights = new EnumMap<>(OutputAction.class);
        weights.put(OutputAction.SHOW_LOG, OUTPUT_LOG[index]);
        int[] display = OUTPUT_MATRIX_DISPLAY[index];
        if (display != null) {
            OutputAction[] actions = OutputAction.matrixDisplayActions()
                    .toArray(new OutputAction[0]);
            for (int i = 0; i < actions.length; i++) {
                weights.put(actions[i], display[i]);
            }
        }
        if (OUTPUT_EXPORT[index] != null) {
            weights.put(OutputAction.EXPORT_REPORT, OUTPUT_EXPORT[index]);
        }
        return weights;
    }

    static ExportFormat outputFormat(int index) {
        return OUTPUT_FORMAT[index];
    }

    private static <A extends Enum<A>> Map<A, Integer> column(Class<A> type, int[][] table,
                                                              int index) {
        A[] actions = type.getEnumConstants();
        Map<A, Integer> weights = new EnumMap<>(type);
        for (int i = 0; i < actions.length; i++) {
            weights.put(actions[i], table[i][index]);
        }
        return weights;
    }
}
