package mss.view;

import java.io.InputStream;
import java.io.PrintStream;
import java.util.Locale;
import java.util.Objects;
import java.util.Scanner;

/**
 * Seul point de lecture du clavier et d'affichage des menus. Les logs et les résultats des
 * traitements passent, eux, par le contrôleur de sortie de l'ordinateur utilisé.
 *
 * <p>Une saisie invalide n'arrête jamais le programme : la question est reposée. Si l'entrée
 * est fermée, {@link java.util.NoSuchElementException} est levée et la session se termine.
 */
public final class ConsoleIO {

    private final Scanner in;
    private final PrintStream out;

    /**
     * Crée la console.
     *
     * @param in  flux de saisie, non nul
     * @param out flux d'affichage, non nul
     */
    public ConsoleIO(InputStream in, PrintStream out) {
        this.in = new Scanner(Objects.requireNonNull(in, "in"));
        this.out = Objects.requireNonNull(out, "out");
    }

    /**
     * Affiche une ligne.
     *
     * @param line texte, non nul
     */
    public void println(String line) {
        out.println(Objects.requireNonNull(line, "line"));
    }

    /**
     * Affiche un titre de menu, précédé d'une ligne vide.
     *
     * @param title titre, non nul
     */
    public void title(String title) {
        out.println();
        out.println(title.toUpperCase(Locale.ROOT));
    }

    /**
     * Affiche un message d'erreur sur le même flux que les menus, pour garder l'ordre des lignes.
     *
     * @param message texte, non nul
     */
    public void error(String message) {
        out.println("Erreur : " + Objects.requireNonNull(message, "message"));
    }

    /**
     * Pose une question et retourne la ligne saisie.
     *
     * @param prompt question affichée devant la saisie, non nulle
     * @return la ligne saisie, sans le retour à la ligne
     */
    public String readLine(String prompt) {
        out.print(Objects.requireNonNull(prompt, "prompt"));
        out.flush();
        return in.nextLine();
    }

    /**
     * Demande un entier dans un intervalle, jusqu'à obtenir une saisie valide.
     *
     * @param prompt question, non nulle
     * @param min    valeur minimale acceptée
     * @param max    valeur maximale acceptée
     * @return l'entier saisi
     */
    public int readInt(String prompt, int min, int max) {
        while (true) {
            String line = readLine(prompt).trim();
            try {
                int value = Integer.parseInt(line);
                if (value >= min && value <= max) {
                    return value;
                }
            } catch (NumberFormatException e) {
                // Saisie non numérique : traitée comme une valeur hors intervalle.
            }
            error(min == max ? "seul le choix " + min + " est possible ici."
                    : "un entier de " + min + " à " + max + " est attendu.");
        }
    }

    /**
     * Demande le numéro d'une option de menu.
     *
     * @param max numéro de la dernière option; 0 est toujours accepté
     * @return le choix, de 0 à max
     */
    public int readChoice(int max) {
        return readInt("Choix : ", 0, max);
    }
}
