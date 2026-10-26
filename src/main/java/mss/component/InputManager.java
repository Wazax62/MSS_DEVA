package mss.component;

import java.nio.file.Path;
import java.util.EnumSet;
import java.util.Objects;

import mss.cost.CostTracker;
import mss.exception.CsvFormatException;
import mss.exception.InvalidMatrixException;
import mss.model.Matrix;
import mss.model.MatrixSize;
import mss.weight.WeightTable;

/**
 * Gestionnaire de saisie abstrait : seule classe, avec ses implémentations, autorisée à lire des
 * fichiers de données. La saisie elle-même (lecture, validation) n'a pas de poids; le poids est
 * appliqué à l'acquisition de la matrice dans un traitement (SEL 4.3.3).
 */
public abstract class InputManager extends Component<InputAction> {

    /**
     * Crée le gestionnaire de saisie.
     *
     * @param name    nom unique, non vide
     * @param weights poids des huit actions, toutes obligatoires
     */
    protected InputManager(String name, WeightTable<InputAction> weights) {
        super(name, requireWeights(name, weights, EnumSet.allOf(InputAction.class)));
    }

    @Override
    public final ComponentType type() {
        return ComponentType.INPUT_MANAGER;
    }

    /**
     * Lit et valide une matrice dans un fichier CSV (SEL 4.4.1).
     *
     * @param path chemin du fichier, non nul
     * @return la matrice d'entrée
     * @throws CsvFormatException     si le fichier est illisible ou mal formé
     * @throws InvalidMatrixException si la matrice n'est pas carrée ou de taille non autorisée
     */
    public final Matrix readCsv(Path path) throws CsvFormatException, InvalidMatrixException {
        return doReadCsv(Objects.requireNonNull(path, "path"));
    }

    /**
     * Génère une matrice aléatoire (SEL 4.4.2).
     *
     * @param size taille d'entrée, non nulle et différente de 1x1
     * @return la matrice générée
     */
    public final Matrix generateRandom(MatrixSize size) {
        Objects.requireNonNull(size, "size");
        if (!size.isInputSize()) {
            throw new IllegalArgumentException("Taille d'entrée non autorisée : " + size);
        }
        return doGenerateRandom(size);
    }

    /**
     * Enregistre le poids d'acquisition d'une matrice d'entrée dans un traitement.
     *
     * @param mode    origine de la matrice, non nulle
     * @param size    taille de la matrice, non nulle
     * @param tracker compteur du traitement, non nul
     */
    public final void chargeAcquisition(InputMode mode, MatrixSize size, CostTracker tracker) {
        charge(InputAction.acquisition(mode, size), tracker);
    }

    /**
     * Lit le fichier CSV.
     *
     * @param path chemin du fichier
     * @return la matrice
     * @throws CsvFormatException     si le format est invalide
     * @throws InvalidMatrixException si la matrice est invalide
     */
    protected abstract Matrix doReadCsv(Path path)
            throws CsvFormatException, InvalidMatrixException;

    /**
     * Génère les valeurs.
     *
     * @param size taille d'entrée
     * @return la matrice
     */
    protected abstract Matrix doGenerateRandom(MatrixSize size);
}
