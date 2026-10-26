package mss.component;

/**
 * Calculs possibles de l'opération arithmétique sur deux entiers. Les trois partagent le même
 * poids (SEL 4.7).
 */
public enum ArithmeticOperator {
    ADD,
    SUBTRACT,
    MULTIPLY;

    /**
     * Applique le calcul.
     *
     * @param left  opérande de gauche
     * @param right opérande de droite
     * @return le résultat
     * @throws ArithmeticException si le résultat dépasse la capacité d'un int
     */
    public int apply(int left, int right) {
        switch (this) {
            case ADD:
                return Math.addExact(left, right);
            case SUBTRACT:
                return Math.subtractExact(left, right);
            case MULTIPLY:
                return Math.multiplyExact(left, right);
            default:
                throw new IllegalStateException("Opérateur inconnu : " + this);
        }
    }
}
