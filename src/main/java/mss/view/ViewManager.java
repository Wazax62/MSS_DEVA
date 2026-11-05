package mss.view;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;
import java.util.Optional;

/**
 * Navigation entre les écrans (UML : ViewManager). Les vues ouvertes sont empilées : la vue du
 * dessus est l'écran courant, et revenir en arrière la retire de la pile.
 */
public final class ViewManager {

    private final Deque<View> viewStack = new ArrayDeque<>();

    /**
     * Retourne l'écran courant.
     *
     * @return la vue du dessus de la pile, ou vide si la session est terminée
     */
    public Optional<View> currentView() {
        return Optional.ofNullable(viewStack.peek());
    }

    /**
     * Ouvre un écran par-dessus l'écran courant.
     *
     * @param view vue à afficher, non nulle
     */
    public void showView(View view) {
        viewStack.push(Objects.requireNonNull(view, "view"));
    }

    /**
     * Revient à l'écran précédent.
     */
    public void rollback() {
        viewStack.poll();
    }

    /**
     * Revient au premier écran ouvert, le menu principal.
     */
    public void returnToMainMenu() {
        while (viewStack.size() > 1) {
            viewStack.pop();
        }
    }

    /**
     * Ferme tous les écrans, ce qui termine la session.
     */
    public void quit() {
        viewStack.clear();
    }

    /**
     * Affiche l'écran courant tant qu'il en reste un.
     */
    public void run() {
        Optional<View> current = currentView();
        while (current.isPresent()) {
            current.get().display();
            current = currentView();
        }
    }
}
