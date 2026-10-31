package mss.operation;

/**
 * Opérations de haut niveau livrées.
 */
public enum OperationType {
    ADDITION("Addition"),
    ROTATION("Rotation"),
    MIRROR("Effet miroir"),
    MULTIPLICATION("Multiplication"),
    DETERMINANT("Déterminant");

    private final String label;

    OperationType(String label) {
        this.label = label;
    }

    /**
     * Retourne le libellé affichable.
     *
     * @return le libellé
     */
    public String label() {
        return label;
    }
}
