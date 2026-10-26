package mss.component;

/**
 * Les six opérations de bas niveau pondérées de l'unité de traitement (SEL 4.3.1 et 4.7).
 */
public enum ProcessingUnitAction implements ComponentAction {
    ADD_BLOCKS("Addition de deux blocs 2x2"),
    MULTIPLY_BLOCKS("Multiplication de deux blocs 2x2"),
    ROTATE_BLOCK("Rotation d'un bloc 2x2"),
    SWAP_COLUMNS("Permutation de colonnes"),
    BLOCK_DETERMINANT("Calcul du déterminant d'un bloc 2x2"),
    INTEGER_ARITHMETIC("Opération arithmétique sur deux entiers");

    private final String label;

    ProcessingUnitAction(String label) {
        this.label = label;
    }

    @Override
    public String label() {
        return label;
    }
}
