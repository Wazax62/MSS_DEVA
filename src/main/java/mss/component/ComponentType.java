package mss.component;

/**
 * Les quatre types de composants d'un ordinateur virtuel (SEL 4.1).
 */
public enum ComponentType {
    PROCESSING_UNIT("Unité de traitement"),
    MEMORY("Mémoire"),
    INPUT_MANAGER("Gestionnaire de saisie"),
    OUTPUT_MANAGER("Contrôleur de sortie");

    private final String label;

    ComponentType(String label) {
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
