package mss.exception;

import java.io.Serial;

/**
 * Signale un poids hors de l'intervalle autorisé ou une table de poids incomplète (SEL 4.3).
 * Non vérifiée : les saisies du testeur doivent être validées avant la création d'un composant.
 */
public class InvalidWeightException extends IllegalArgumentException {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * Crée l'exception.
     *
     * @param message description du problème
     */
    public InvalidWeightException(String message) {
        super(message);
    }
}
