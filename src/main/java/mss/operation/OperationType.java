package mss.operation;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Optional;

/**
 * Opérations de haut niveau. Chaque type a un libellé affichable et un code utilisé dans les
 * plans de test JSON et dans le bilan JSON (SEL 4.12, annexe C).
 */
public enum OperationType {
    ADDITION("Addition", "addition"),
    ROTATION("Rotation", "rotation"),
    MIRROR("Effet miroir", "miroir"),
    MULTIPLICATION("Multiplication", "multiplication"),
    DETERMINANT("Déterminant", "determinant");

    private final String label;
    private final String code;

    OperationType(String label, String code) {
        this.label = label;
        this.code = code;
    }

    /**
     * Retourne le libellé affichable.
     *
     * @return le libellé
     */
    public String label() {
        return label;
    }

    /**
     * Retourne le code utilisé dans les fichiers JSON.
     *
     * @return par exemple « multiplication »
     */
    public String code() {
        return code;
    }

    /**
     * Retrouve un type à partir de son nom dans un plan de test. Les majuscules, les accents,
     * les espaces et les tirets sont ignorés, et « effet miroir » est accepté pour « miroir ».
     *
     * @param name nom saisi, non nul
     * @return le type, ou vide si le nom est inconnu
     */
    public static Optional<OperationType> fromName(String name) {
        String key = Normalizer.normalize(name.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[\\s-]+", "_");
        if (key.equals("effet_miroir")) {
            return Optional.of(MIRROR);
        }
        for (OperationType type : values()) {
            if (type.code.equals(key)) {
                return Optional.of(type);
            }
        }
        return Optional.empty();
    }
}
