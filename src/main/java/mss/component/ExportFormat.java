package mss.component;

/**
 * Formats d'enregistrement du bilan dans un fichier (SEL 4.3.4).
 */
public enum ExportFormat {
    TXT("txt"),
    JSON("json");

    private final String extension;

    ExportFormat(String extension) {
        this.extension = extension;
    }

    /**
     * Retourne l'extension des fichiers de ce format.
     *
     * @return par exemple « txt »
     */
    public String extension() {
        return extension;
    }
}
