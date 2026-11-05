package mss.view.menu;

import java.util.ArrayList;
import java.util.List;

import mss.computer.Computer;
import mss.view.ComponentFormatter;
import mss.view.Context;
import mss.view.Controller;
import mss.view.Option;

/**
 * Choix de l'ordinateur des traitements parmi les ordinateurs prédéfinis et personnalisés
 * (UML : LoadComputerController, SEL CU3). Comme dans l'annexe D, un nouvel ordinateur peut
 * aussi être créé depuis cet écran.
 */
public final class LoadComputerController extends Controller {

    /**
     * Crée le contrôleur.
     *
     * @param context état partagé, non nul
     */
    public LoadComputerController(Context context) {
        super(context);
    }

    @Override
    public void handleOutput() {
        io().println("Ordinateurs disponibles :");
    }

    @Override
    protected List<Option> getOptions() {
        List<Option> options = new ArrayList<>();
        for (Computer computer : session().computers().all()) {
            options.add(new Option(ComponentFormatter.describe(computer),
                    () -> askComputerToLoad(computer)));
        }
        options.add(new Option("Créer un nouvel ordinateur personnalisé",
                () -> views().showView(new ComputerCreationView(context()))));
        return options;
    }

    private void askComputerToLoad(Computer computer) {
        context().selectComputer(computer);
        showLoadedComputer(computer);
        views().rollback();
    }

    private void showLoadedComputer(Computer computer) {
        io().println("Ordinateur sélectionné : " + computer);
    }
}
