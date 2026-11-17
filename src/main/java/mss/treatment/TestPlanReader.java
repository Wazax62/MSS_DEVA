package mss.treatment;

import java.io.IOException;
import java.math.BigInteger;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import mss.component.InputMode;
import mss.exception.InvalidMatrixException;
import mss.exception.InvalidOperationException;
import mss.exception.InvalidPlanException;
import mss.json.JsonParseException;
import mss.json.JsonParser;
import mss.model.Matrix;
import mss.model.MatrixSize;
import mss.operation.Addition;
import mss.operation.Determinant;
import mss.operation.HighLevelOperation;
import mss.operation.Mirror;
import mss.operation.Multiplication;
import mss.operation.OperationType;
import mss.operation.Rotation;

/**
 * Lecture et validation complète d'un plan de test JSON (SEL 4.12, annexe C). Au premier défaut,
 * tout le plan est refusé avec la raison; aucune opération n'est exécutée.
 *
 * <p>Format : {@code nom}; {@code matrices} (un objet par identifiant, avec {@code mode_entree}
 * « CSV » ou « aleatoire » et {@code valeurs}); {@code operations} (chacune avec {@code type},
 * {@code matrices} et, pour une rotation, {@code nombre_rotations} facultatif, 1 par défaut).
 */
public final class TestPlanReader {

    private static final String MATRICES = "matrices";

    private TestPlanReader() {
    }

    /**
     * Lit un plan de test depuis un fichier.
     *
     * @param file chemin du fichier JSON, non nul
     * @return le plan validé
     * @throws InvalidPlanException si le fichier ou son contenu est refusé
     */
    public static TestPlan read(Path file) throws InvalidPlanException {
        try {
            return parse(Files.readString(file, StandardCharsets.UTF_8));
        } catch (NoSuchFileException e) {
            throw new InvalidPlanException("fichier introuvable : " + file);
        } catch (MalformedInputException e) {
            throw new InvalidPlanException("le fichier doit être encodé en UTF-8");
        } catch (IOException e) {
            throw new InvalidPlanException("fichier illisible : " + file);
        }
    }

    /**
     * Lit un plan de test depuis son texte JSON.
     *
     * @param json texte du plan, non nul
     * @return le plan validé
     * @throws InvalidPlanException si le plan est refusé
     */
    public static TestPlan parse(String json) throws InvalidPlanException {
        Map<String, Object> plan = asObject(parseJson(json), "le plan");
        String name = requireString(plan, "nom", "le plan");
        if (name.isBlank()) {
            throw new InvalidPlanException("le nom du plan ne peut pas être vide");
        }
        List<InputMatrix> inputs = readMatrices(requireObject(plan, MATRICES, "le plan"));
        List<Object> operationsJson = requireArray(plan, "operations", "le plan");
        if (operationsJson.isEmpty()) {
            throw new InvalidPlanException("le plan doit contenir au moins une opération");
        }
        Map<String, MatrixSize> sizes = new LinkedHashMap<>();
        inputs.forEach(input -> sizes.put(input.id(), input.matrix().size()));
        List<HighLevelOperation> operations = new ArrayList<>();
        for (int i = 0; i < operationsJson.size(); i++) {
            String where = "opération " + (i + 1);
            HighLevelOperation operation = readOperation(
                    asObject(operationsJson.get(i), where), where);
            try {
                operation.validate(sizes);
            } catch (InvalidOperationException e) {
                throw new InvalidPlanException(where + " : " + e.getMessage());
            }
            operations.add(operation);
        }
        try {
            return new TestPlan(name, new Treatment(inputs, operations));
        } catch (InvalidOperationException e) {
            throw new InvalidPlanException(e.getMessage());
        }
    }

    private static Object parseJson(String json) throws InvalidPlanException {
        try {
            return JsonParser.parse(json);
        } catch (JsonParseException e) {
            throw new InvalidPlanException("fichier JSON invalide : " + e.getMessage());
        }
    }

    private static List<InputMatrix> readMatrices(Map<String, Object> matrices)
            throws InvalidPlanException {
        if (matrices.isEmpty()) {
            throw new InvalidPlanException("le plan doit contenir au moins une matrice");
        }
        List<InputMatrix> inputs = new ArrayList<>();
        for (Map.Entry<String, Object> entry : matrices.entrySet()) {
            String id = entry.getKey();
            String where = "matrice " + id;
            if (id.isBlank()) {
                throw new InvalidPlanException("l'identifiant d'une matrice ne peut pas être vide");
            }
            Map<String, Object> matrix = asObject(entry.getValue(), where);
            InputMode mode = readMode(requireString(matrix, "mode_entree", where), where);
            inputs.add(new InputMatrix(id, readValues(requireArray(matrix, "valeurs", where),
                    where), mode));
        }
        return inputs;
    }

    private static InputMode readMode(String text, String where) throws InvalidPlanException {
        String key = Normalizer.normalize(text.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
        return switch (key) {
            case "csv" -> InputMode.CSV;
            case "aleatoire" -> InputMode.RANDOM;
            default -> throw new InvalidPlanException(where + " : mode_entree inconnu « " + text
                    + " » (CSV ou aleatoire attendu)");
        };
    }

    private static Matrix readValues(List<Object> rows, String where) throws InvalidPlanException {
        int[][] values = new int[rows.size()][];
        for (int row = 0; row < rows.size(); row++) {
            if (!(rows.get(row) instanceof List<?> cells)) {
                throw new InvalidPlanException(where + " : la ligne " + (row + 1)
                        + " doit être un tableau");
            }
            values[row] = new int[cells.size()];
            for (int col = 0; col < cells.size(); col++) {
                values[row][col] = readInt(cells.get(col), where + ", ligne " + (row + 1)
                        + ", colonne " + (col + 1));
            }
        }
        try {
            return Matrix.inputOf(values);
        } catch (InvalidMatrixException e) {
            throw new InvalidPlanException(where + " : " + e.getMessage());
        }
    }

    private static int readInt(Object value, String where) throws InvalidPlanException {
        if (!(value instanceof BigInteger number)) {
            throw new InvalidPlanException(where + " : un nombre entier est attendu");
        }
        if (number.bitLength() >= Integer.SIZE) {
            throw new InvalidPlanException(where + " : valeur trop grande");
        }
        return number.intValue();
    }

    private static HighLevelOperation readOperation(Map<String, Object> operation, String where)
            throws InvalidPlanException {
        String typeName = requireString(operation, "type", where);
        OperationType type = OperationType.fromName(typeName).orElseThrow(
                () -> new InvalidPlanException(where + " : type d'opération inconnu « " + typeName
                        + " » (addition, multiplication, rotation, miroir ou determinant)"));
        List<String> ids = readIds(requireArray(operation, MATRICES, where), where);
        try {
            return switch (type) {
                case ADDITION -> new Addition(ids);
                case MULTIPLICATION -> new Multiplication(
                        requireCount(ids, 2, type, where).get(0), ids.get(1));
                case ROTATION -> new Rotation(requireCount(ids, 1, type, where).get(0),
                        readRotations(operation, where));
                case MIRROR -> new Mirror(requireCount(ids, 1, type, where).get(0));
                case DETERMINANT -> new Determinant(requireCount(ids, 1, type, where).get(0));
            };
        } catch (InvalidOperationException e) {
            throw new InvalidPlanException(where + " : " + e.getMessage());
        }
    }

    private static List<String> readIds(List<Object> ids, String where)
            throws InvalidPlanException {
        List<String> result = new ArrayList<>();
        for (Object id : ids) {
            if (!(id instanceof String text)) {
                throw new InvalidPlanException(where + " : un identifiant de matrice est attendu");
            }
            result.add(text);
        }
        return result;
    }

    private static List<String> requireCount(List<String> ids, int count, OperationType type,
                                             String where) throws InvalidPlanException {
        if (ids.size() != count) {
            throw new InvalidPlanException(where + " : " + type.label() + " exige exactement "
                    + count + (count == 1 ? " matrice" : " matrices"));
        }
        return ids;
    }

    private static int readRotations(Map<String, Object> operation, String where)
            throws InvalidPlanException {
        if (!operation.containsKey("nombre_rotations")) {
            return 1;
        }
        Object value = operation.get("nombre_rotations");
        if (!(value instanceof BigInteger number) || number.signum() <= 0
                || number.bitLength() >= Integer.SIZE) {
            throw new InvalidPlanException(where
                    + " : nombre_rotations doit être un entier strictement positif");
        }
        return number.intValue();
    }

    private static Map<String, Object> asObject(Object value, String where)
            throws InvalidPlanException {
        if (value instanceof Map<?, ?> map) {
            Map<String, Object> result = new LinkedHashMap<>();
            map.forEach((key, item) -> result.put(String.valueOf(key), item));
            return result;
        }
        throw new InvalidPlanException(where + " doit être un objet JSON");
    }

    private static Map<String, Object> requireObject(Map<String, Object> parent, String key,
                                                     String where) throws InvalidPlanException {
        return asObject(require(parent, key, where), "« " + key + " »");
    }

    private static List<Object> requireArray(Map<String, Object> parent, String key, String where)
            throws InvalidPlanException {
        if (require(parent, key, where) instanceof List<?> list) {
            return new ArrayList<>(list);
        }
        throw new InvalidPlanException(where + " : « " + key + " » doit être un tableau");
    }

    private static String requireString(Map<String, Object> parent, String key, String where)
            throws InvalidPlanException {
        if (require(parent, key, where) instanceof String text) {
            return text;
        }
        throw new InvalidPlanException(where + " : « " + key + " » doit être un texte");
    }

    private static Object require(Map<String, Object> parent, String key, String where)
            throws InvalidPlanException {
        Optional<Object> value = Optional.ofNullable(parent.get(key));
        return value.orElseThrow(() -> new InvalidPlanException(where + " : « " + key
                + " » est obligatoire"));
    }
}
