package mss.view;

import java.util.Objects;
import java.util.Optional;

import mss.computer.Computer;
import mss.registry.Session;
import mss.treatment.OperationBuilder;

/**
 * État partagé par les contrôleurs (UML : Context) : la console, la session, le gestionnaire de
 * vues, l'ordinateur sélectionné et le traitement manuel en préparation.
 */
public final class Context {

    private final ConsoleIO io;
    private final Session session;
    private final ViewManager views;
    private final OperationBuilder currentOperationBuilder = new OperationBuilder();
    private Computer computer;

    /**
     * Crée le contexte, sans ordinateur sélectionné.
     *
     * @param io      console, non nulle
     * @param session données de la session, non nulles
     * @param views   gestionnaire de vues, non nul
     */
    public Context(ConsoleIO io, Session session, ViewManager views) {
        this.io = Objects.requireNonNull(io, "io");
        this.session = Objects.requireNonNull(session, "session");
        this.views = Objects.requireNonNull(views, "views");
    }

    /**
     * Retourne la console.
     *
     * @return la console
     */
    public ConsoleIO io() {
        return io;
    }

    /**
     * Retourne les données de la session.
     *
     * @return la session
     */
    public Session session() {
        return session;
    }

    /**
     * Retourne le gestionnaire de vues.
     *
     * @return le gestionnaire
     */
    public ViewManager views() {
        return views;
    }

    /**
     * Retourne le traitement manuel en préparation.
     *
     * @return le constructeur du traitement
     */
    public OperationBuilder currentOperationBuilder() {
        return currentOperationBuilder;
    }

    /**
     * Retourne l'ordinateur sélectionné pour les traitements.
     *
     * @return l'ordinateur, ou vide si aucun n'a été choisi
     */
    public Optional<Computer> computer() {
        return Optional.ofNullable(computer);
    }

    /**
     * Sélectionne l'ordinateur des prochains traitements.
     *
     * @param selected ordinateur, non nul
     */
    public void selectComputer(Computer selected) {
        this.computer = Objects.requireNonNull(selected, "selected");
    }
}
