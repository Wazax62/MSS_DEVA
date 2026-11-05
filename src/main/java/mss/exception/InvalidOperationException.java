package mss.exception;

import java.io.Serial;

/**
 * Signale une opération de haut niveau refusée : nombre de matrices, dimensions ou paramètre
 * invalide (SEL 4.6).
 */
public class InvalidOperationException extends Exception {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * Crée l'exception.
     *
     * @param message raison du refus, affichable au testeur
     */
    public InvalidOperationException(String message) {
        super(message);
    }
}
