package mss;

import java.util.Random;

/**
 * Point d'entrée de STPSIV : lance une session en console.
 */
public final class Main {

    private Main() {
    }

    /**
     * Lance STPSIV.
     *
     * @param args non utilisés
     */
    public static void main(String[] args) {
        new Mss(System.in, System.out, new Random()).start();
    }
}
