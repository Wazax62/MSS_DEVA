package mss;

import java.io.InputStream;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Random;

import mss.component.ComponentFactory;
import mss.computer.ComputerFactory;
import mss.registry.Session;
import mss.report.ReportService;
import mss.view.ConsoleIO;
import mss.view.Context;
import mss.view.ViewManager;
import mss.view.menu.MainMenuView;

/**
 * Superviseur du système : ouvre la session (composants et ordinateurs prédéfinis), puis
 * affiche le menu principal jusqu'à ce que le testeur quitte.
 */
public final class Mss {

    /** Dossier des bilans enregistrés, créé au besoin dans le dossier de travail. */
    public static final String REPORTS_FOLDER = "bilans";

    private final ConsoleIO io;
    private final Session session;
    private final ReportService reportService;
    private final ViewManager views = new ViewManager();

    /**
     * Prépare une session qui enregistre les bilans dans le dossier {@value #REPORTS_FOLDER}.
     *
     * @param in     saisies du testeur, non nulles
     * @param out    affichage des menus, des logs et des résultats, non nul
     * @param random générateur des matrices aléatoires, non nul
     */
    public Mss(InputStream in, PrintStream out, Random random) {
        this(in, out, random, Path.of(REPORTS_FOLDER));
    }

    /**
     * Prépare une session.
     *
     * @param in         saisies du testeur, non nulles
     * @param out        affichage des menus, des logs et des résultats, non nul
     * @param random     générateur des matrices aléatoires, non nul
     * @param reportsDir dossier des bilans enregistrés, non nul
     */
    public Mss(InputStream in, PrintStream out, Random random, Path reportsDir) {
        Objects.requireNonNull(out, "out");
        this.reportService = new ReportService(reportsDir);
        this.io = new ConsoleIO(in, out);
        this.session = new Session(new ComponentFactory(random, out), new ComputerFactory());
    }

    /**
     * Affiche le menu principal et traite les saisies jusqu'à la fin de la session.
     */
    public void start() {
        views.showView(new MainMenuView(new Context(io, session, views, reportService)));
        try {
            views.run();
        } catch (NoSuchElementException e) {
            io.println("");
            io.println("Saisie terminée : fin de la session.");
        }
    }

    /**
     * Retourne les données de la session, pour vérifier son contenu dans les tests.
     *
     * @return la session
     */
    Session session() {
        return session;
    }
}
