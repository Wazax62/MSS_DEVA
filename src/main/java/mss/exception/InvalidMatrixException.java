package mss.exception;

import java.io.Serial;

/**
 * Signale une matrice qui ne respecte pas les contraintes de STPSIV (SEL 4.4 et 4.5).
 */
public class InvalidMatrixException extends Exception {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * Crée l'exception.
     *
     * @param message raison du refus, affichable au testeur
     */
    public InvalidMatrixException(String message) {
        super(message);
    }
}
