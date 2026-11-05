package mss.exception;

import java.io.Serial;

/**
 * Signale un fichier CSV qui ne respecte pas le format attendu (SEL 4.4.1).
 */
public class CsvFormatException extends Exception {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * Crée l'exception.
     *
     * @param message raison du refus, affichable au testeur
     */
    public CsvFormatException(String message) {
        super(message);
    }

    /**
     * Crée l'exception à partir d'une cause technique.
     *
     * @param message raison du refus, affichable au testeur
     * @param cause   erreur d'origine
     */
    public CsvFormatException(String message, Throwable cause) {
        super(message, cause);
    }
}
