package mss.component;

import java.math.BigInteger;
import java.util.Objects;

/**
 * Calculs possibles de l'opération arithmétique sur deux entiers. Les trois partagent le même
 * poids (SEL 4.7).
 */
public enum ArithmeticOperator {
    ADD,
    SUBTRACT,
    MULTIPLY;

    /**
     * Applique le calcul sur des entiers de taille illimitée : le résultat est toujours exact,
     * même quand il dépasse la capacité d'un int ou d'un long (SEL 4.6.1 : résultat correct).
     *
     * @param left  opérande de gauche, non nul
     * @param right opérande de droite, non nul
     * @return le résultat exact
     */
    public BigInteger apply(BigInteger left, BigInteger right) {
        Objects.requireNonNull(left, "left");
        Objects.requireNonNull(right, "right");
        return switch (this) {
            case ADD -> left.add(right);
            case SUBTRACT -> left.subtract(right);
            case MULTIPLY -> left.multiply(right);
        };
    }
}
