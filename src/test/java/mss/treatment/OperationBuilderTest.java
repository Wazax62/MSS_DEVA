package mss.treatment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import mss.TestFixtures;
import mss.component.InputMode;
import mss.exception.InvalidOperationException;
import mss.operation.Addition;
import mss.operation.Mirror;
import org.junit.jupiter.api.Test;

class OperationBuilderTest {

    private final OperationBuilder builder = new OperationBuilder();

    @Test
    void addMatrix_deuxMatrices_identifiantsAEtB() {
        assertEquals("A", builder.addMatrix(TestFixtures.sequential(4), InputMode.CSV));
        assertEquals("B", builder.addMatrix(TestFixtures.sequential(4), InputMode.RANDOM));
    }

    @Test
    void addMatrix_vingtSeptiemeMatrice_identifiantAA() {
        for (int i = 0; i < 26; i++) {
            builder.addMatrix(TestFixtures.sequential(2), InputMode.RANDOM);
        }

        assertEquals("AA", builder.addMatrix(TestFixtures.sequential(2), InputMode.RANDOM));
    }

    @Test
    void addOperation_operationValide_ajouteeALaSequence() throws InvalidOperationException {
        builder.addMatrix(TestFixtures.sequential(4), InputMode.CSV);

        builder.addOperation(new Mirror("A"));

        assertEquals(1, builder.operations().size());
    }

    @Test
    void addOperation_dimensionsDifferentes_refuseeEtNonAjoutee() throws Exception {
        builder.addMatrix(TestFixtures.sequential(4), InputMode.CSV);
        builder.addMatrix(TestFixtures.sequential(8), InputMode.CSV);
        Addition addition = new Addition(List.of("A", "B"));

        assertThrows(InvalidOperationException.class, () -> builder.addOperation(addition));
        assertTrue(builder.operations().isEmpty());
    }

    @Test
    void addOperation_matriceInconnue_refusee() {
        Mirror mirror = new Mirror("C");

        assertThrows(InvalidOperationException.class, () -> builder.addOperation(mirror));
    }

    @Test
    void build_sansOperation_lanceException() {
        builder.addMatrix(TestFixtures.sequential(2), InputMode.CSV);

        assertThrows(InvalidOperationException.class, builder::build);
    }

    @Test
    void clear_apresTraitement_supprimeMatricesEtOperations() throws Exception {
        builder.addMatrix(TestFixtures.sequential(2), InputMode.CSV);
        builder.addOperation(new Mirror("A"));

        builder.clear();

        assertTrue(builder.inputs().isEmpty());
        assertTrue(builder.operations().isEmpty());
        assertFalse(builder.hasMatrix("A"));
    }
}
