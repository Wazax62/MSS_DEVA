package mss.view;

import java.util.List;
import java.util.Objects;

import mss.registry.Session;

/**
 * Logique d'un écran (UML : Controller). Par défaut, l'écran est un menu : les options sont
 * numérotées à partir de 1 et l'option 0 revient à l'écran précédent.
 */
public abstract class Controller {

    private final Context context;

    /**
     * Crée le contrôleur.
     *
     * @param context état partagé, non nul
     */
    protected Controller(Context context) {
        this.context = Objects.requireNonNull(context, "context");
    }

    /**
     * Affiche les informations de l'écran avant les options. Ne fait rien par défaut.
     */
    public void handleOutput() {
        // Aucune information à afficher par défaut.
    }

    /**
     * Affiche les options, lit le choix du testeur et l'exécute.
     */
    public void handleInput() {
        List<Option> options = getOptions();
        showOptions(options);
        int choice = io().readChoice(options.size());
        if (choice == 0) {
            goBack();
        } else {
            executeOption(options.get(choice - 1));
        }
    }

    /**
     * Retourne les options du menu, sans l'option 0.
     *
     * @return les options, dans l'ordre d'affichage
     */
    protected abstract List<Option> getOptions();

    /**
     * Retourne le texte de l'option 0.
     *
     * @return « Retour » par défaut
     */
    protected String backLabel() {
        return "Retour";
    }

    /**
     * Action de l'option 0 : revenir à l'écran précédent.
     */
    protected void goBack() {
        views().rollback();
    }

    /**
     * Affiche les options numérotées, puis l'option 0.
     *
     * @param options options du menu
     */
    protected final void showOptions(List<Option> options) {
        for (int i = 0; i < options.size(); i++) {
            io().println((i + 1) + ". " + options.get(i).text());
        }
        io().println("0. " + backLabel());
    }

    /**
     * Exécute une option.
     *
     * @param option option choisie, non nulle
     */
    protected final void executeOption(Option option) {
        option.functionToExecute().run();
    }

    /**
     * Retourne l'état partagé.
     *
     * @return le contexte
     */
    protected final Context context() {
        return context;
    }

    /**
     * Retourne la console.
     *
     * @return la console
     */
    protected final ConsoleIO io() {
        return context.io();
    }

    /**
     * Retourne les données de la session.
     *
     * @return la session
     */
    protected final Session session() {
        return context.session();
    }

    /**
     * Retourne le gestionnaire de vues.
     *
     * @return le gestionnaire
     */
    protected final ViewManager views() {
        return context.views();
    }
}
