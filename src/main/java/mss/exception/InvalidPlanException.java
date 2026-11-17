package mss.exception;

import java.io.Serial;

/**
 * Signale un plan de test refusé dans son intégralité : fichier illisible, JSON invalide, matrice
 * ou opération invalide (SEL 4.12).
 */
public class InvalidPlanException extends Exception {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * Crée l'exception.
     *
     * @param message raison du refus, affichable au testeur
     */
    public InvalidPlanException(String message) {
        super(message);
    }
}
