package mss.component;

/**
 * Origine d'une matrice d'entrée; elle détermine le poids appliqué par le gestionnaire de saisie
 * (SEL 4.4 et 4.12).
 */
public enum InputMode {
    CSV("chargée depuis un fichier CSV"),
    RANDOM("générée aléatoirement");

    private final String label;

    InputMode(String label) {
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
