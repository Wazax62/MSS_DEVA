package mss;

import java.nio.file.Path;
import java.util.List;
import java.util.Random;

import mss.component.ComponentFactory;
import mss.component.OutputManager;
import mss.computer.Computer;
import mss.computer.ComputerFactory;
import mss.exception.CsvFormatException;
import mss.exception.InvalidMatrixException;
import mss.exception.InvalidOperationException;

/**
 * Point d'entrée de STPSIV.
 *
 * <p>Usage : {@code java -jar stpsiv.jar [fichier.csv]}. Sans argument, la matrice d'exemple
 * {@code donnees/matrices/exemple_A.csv} est utilisée.
 */
public final class Main {

    private static final String DEFAULT_CSV = "donnees/matrices/exemple_A.csv";

    private Main() {
    }

    /**
     * Lance la démonstration DEV V1 sur les trois ordinateurs prédéfinis.
     *
     * @param args chemin facultatif d'un fichier CSV
     */
    public static void main(String[] args) {
        ComponentFactory components = new ComponentFactory(new Random());
        List<Computer> computers = new ComputerFactory().predefinedComputers(components);
        OutputManager console = computers.get(0).outputManager();
        Path csv = Path.of(args.length > 0 ? args[0] : DEFAULT_CSV);
        try {
            new Mss(computers).runDemo(csv);
        } catch (CsvFormatException | InvalidMatrixException e) {
            console.showError("chargement de la matrice refusé. " + e.getMessage());
        } catch (InvalidOperationException e) {
            console.showError("opération refusée. " + e.getMessage());
        } catch (RuntimeException e) {
            console.showError("erreur inattendue. " + e.getMessage());
        }
    }
}
