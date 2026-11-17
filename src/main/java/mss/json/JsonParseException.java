package mss.json;

import java.io.Serial;

/**
 * Signale un texte qui n'est pas du JSON valide.
 */
public class JsonParseException extends Exception {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * Crée l'exception.
     *
     * @param message raison, avec la position de l'erreur
     */
    public JsonParseException(String message) {
        super(message);
    }
}
