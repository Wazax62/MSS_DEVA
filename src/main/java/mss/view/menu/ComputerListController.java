package mss.view.menu;

import java.util.List;

import mss.computer.Computer;
import mss.view.ComponentFormatter;
import mss.view.Context;
import mss.view.Controller;
import mss.view.Option;

/**
 * Liste des ordinateurs disponibles avec leurs composants et leurs poids
 * (UML : ComputerListController).
 */
public final class ComputerListController extends Controller {

    /**
     * Crée le contrôleur.
     *
     * @param context état partagé, non nul
     */
    public ComputerListController(Context context) {
        super(context);
    }

    @Override
    public void handleOutput() {
        showComputerList();
    }

    @Override
    protected List<Option> getOptions() {
        return List.of();
    }

    private void showComputerList() {
        for (Computer computer : session().computers().all()) {
            io().println("");
            io().println(ComponentFormatter.describe(computer));
        }
    }
}
