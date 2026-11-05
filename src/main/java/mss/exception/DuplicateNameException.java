package mss.exception;

import java.io.Serial;

/**
 * Signale un composant ou un ordinateur dont le nom est déjà utilisé (SEL 4.1 et 4.3.5).
 */
public class DuplicateNameException extends Exception {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * Crée l'exception.
     *
     * @param message élément qui existe déjà, affichable au testeur
     */
    public DuplicateNameException(String message) {
        super(message);
    }
}
