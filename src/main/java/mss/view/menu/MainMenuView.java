package mss.view.menu;

import mss.view.Context;
import mss.view.View;

/**
 * Menu principal (UML : MainMenuView).
 */
public final class MainMenuView extends View {

    /**
     * Crée l'écran.
     *
     * @param context état partagé, non nul
     */
    public MainMenuView(Context context) {
        super("STPSIV - Menu principal", new MainMenuController(context));
    }
}
