package mss.treatment;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import mss.component.InputMode;
import mss.exception.InvalidOperationException;
import mss.model.Matrix;
import mss.model.MatrixSize;
import mss.operation.HighLevelOperation;

/**
 * Préparation d'un traitement manuel (UML : OperationBuilder) : matrices d'entrée disponibles
 * et séquence ordonnée d'opérations de haut niveau (SEL 4.4 et 4.6). Les matrices reçoivent un
 * identifiant automatique : A, B, ..., Z, puis AA, AB, ...
 */
public final class OperationBuilder {

    private static final int LETTERS = 26;

    private final Map<String, InputMatrix> inputs = new LinkedHashMap<>();
    private final List<HighLevelOperation> operations = new ArrayList<>();

    /**
     * Ajoute une matrice d'entrée déjà validée.
     *
     * @param matrix matrice d'entrée (2x2 à 16x16), non nulle
     * @param mode   origine de la matrice, non nulle
     * @return l'identifiant attribué
     */
    public String addMatrix(Matrix matrix, InputMode mode) {
        String id = idFor(inputs.size());
        inputs.put(id, new InputMatrix(id, matrix, mode));
        return id;
    }

    /**
     * Indique si une matrice d'entrée porte cet identifiant.
     *
     * @param id identifiant, non nul
     * @return vrai si la matrice existe
     */
    public boolean hasMatrix(String id) {
        return inputs.containsKey(Objects.requireNonNull(id, "id"));
    }

    /**
     * Ajoute une opération à la fin de la séquence, après vérification du nombre et des
     * dimensions des matrices (SEL 4.6). Une opération refusée n'est pas ajoutée.
     *
     * @param operation opération, non nulle
     * @throws InvalidOperationException si l'opération ne convient pas aux matrices choisies
     */
    public void addOperation(HighLevelOperation operation) throws InvalidOperationException {
        Objects.requireNonNull(operation, "operation");
        Map<String, MatrixSize> sizes = new LinkedHashMap<>();
        inputs.forEach((id, input) -> sizes.put(id, input.matrix().size()));
        operation.validate(sizes);
        operations.add(operation);
    }

    /**
     * Retourne les matrices d'entrée, dans l'ordre d'ajout.
     *
     * @return une liste non modifiable
     */
    public List<InputMatrix> inputs() {
        return List.copyOf(inputs.values());
    }

    /**
     * Retourne la séquence d'opérations.
     *
     * @return une vue non modifiable, dans l'ordre d'exécution
     */
    public List<HighLevelOperation> operations() {
        return Collections.unmodifiableList(operations);
    }

    /**
     * Construit le traitement à exécuter.
     *
     * @return le traitement
     * @throws InvalidOperationException s'il manque une matrice ou une opération
     */
    public Treatment build() throws InvalidOperationException {
        return new Treatment(inputs(), operations);
    }

    /**
     * Supprime les matrices et les opérations, une fois le traitement terminé (SEL 4.14).
     */
    public void clear() {
        inputs.clear();
        operations.clear();
    }

    private static String idFor(int index) {
        String letter = String.valueOf((char) ('A' + index % LETTERS));
        return index < LETTERS ? letter : idFor(index / LETTERS - 1) + letter;
    }
}
