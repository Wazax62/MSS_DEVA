package mss.view;

import java.util.Objects;

/**
 * Option d'un menu (UML : Option) : le texte affiché et l'action exécutée quand le testeur la
 * choisit.
 *
 * @param text              texte affiché, éventuellement sur plusieurs lignes
 * @param functionToExecute action exécutée
 */
public record Option(String text, Runnable functionToExecute) {

    /**
     * Vérifie que les deux parties sont présentes.
     */
    public Option {
        Objects.requireNonNull(text, "text");
        Objects.requireNonNull(functionToExecute, "functionToExecute");
    }
}
