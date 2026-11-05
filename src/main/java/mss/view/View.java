package mss.view;

import java.util.Objects;

/**
 * Écran de la console (UML : View) : un titre et le contrôleur qui gère son affichage et ses
 * saisies.
 */
public abstract class View {

    private final String title;
    private final Controller controller;

    /**
     * Crée la vue.
     *
     * @param title      titre affiché en haut de l'écran, non nul
     * @param controller contrôleur de l'écran, non nul
     */
    protected View(String title, Controller controller) {
        this.title = Objects.requireNonNull(title, "title");
        this.controller = Objects.requireNonNull(controller, "controller");
    }

    /**
     * Affiche l'écran puis traite une saisie du testeur.
     */
    public final void display() {
        controller.io().title(title);
        controller.handleOutput();
        controller.handleInput();
    }
}
