package mss.component;

/**
 * Action pondérée qu'un composant peut exécuter.
 */
public interface ComponentAction {

    /**
     * Retourne le libellé affiché dans les logs et le bilan.
     *
     * @return le libellé
     */
    String label();
}
