package mss.treatment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import mss.TestFixtures;
import mss.component.InputMode;
import mss.computer.Computer;
import mss.exception.InvalidOperationException;
import mss.operation.Addition;
import mss.operation.HighLevelOperation;
import mss.operation.Mirror;
import mss.operation.Multiplication;
import mss.operation.Rotation;
import org.junit.jupiter.api.Test;

class TreatmentTest {

    private final List<Computer> computers = TestFixtures.predefinedComputers();
    private final List<InputMatrix> inputs = List.of(
            new InputMatrix("A", TestFixtures.matrix(TestFixtures.SEL_MATRIX_A), InputMode.CSV),
            new InputMatrix("B", TestFixtures.matrix(TestFixtures.SEL_MATRIX_B), InputMode.RANDOM));

    @Test
    void runOn_ordinateur1_coutTotalCalculeALaMain() throws Exception {
        TreatmentResult result = demoTreatment().runOn(computers.get(0));

        // Entrées 2 + 3, stockage 2 + 2 = 9; addition 32 + log 2 = 34;
        // deux rotations 2 x 28 + log 2 = 58; miroir 28 + log 2 = 30. Total 131.
        assertEquals(131, result.totalCost());
    }

    @Test
    void runOn_ordinateur2_ajouteLeCoutDAffichageDesMatrices() throws Exception {
        TreatmentResult result = demoTreatment().runOn(computers.get(1));

        // Entrées 3 + 2, stockage 3 + 3 = 11; addition 40 + log 1 + matrice 3 = 44;
        // rotations 72 + 4 = 76; miroir 32 + 4 = 36. Total 167.
        assertEquals(167, result.totalCost());
    }

    @Test
    void runOn_ordinateur3_coutTotalCalculeALaMain() throws Exception {
        assertEquals(145, demoTreatment().runOn(computers.get(2)).totalCost());
    }

    @Test
    void runOn_multiplicationAnnexeA_ordinateur1Coute147() throws Exception {
        Treatment treatment = new Treatment(inputs, List.of(new Multiplication("A", "B")));

        // Entrées 9; multiplication 136; log 2. Total 147 (annexe A de la SEL).
        assertEquals(147, treatment.runOn(computers.get(0)).totalCost());
    }

    @Test
    void runOn_deuxOrdinateurs_memesResultats() throws Exception {
        Treatment treatment = demoTreatment();

        TreatmentResult first = treatment.runOn(computers.get(0));
        TreatmentResult second = treatment.runOn(computers.get(2));

        assertEquals(first.results().get(0).result(), second.results().get(0).result());
    }

    @Test
    void constructeur_identifiantEnDouble_lanceException() {
        List<InputMatrix> duplicated = List.of(inputs.get(0), inputs.get(0));
        List<HighLevelOperation> operations = List.of(new Mirror("A"));

        assertThrows(InvalidOperationException.class,
                () -> new Treatment(duplicated, operations));
    }

    @Test
    void constructeur_operationSurMatriceInconnue_lanceException() {
        List<HighLevelOperation> operations = List.of(new Mirror("C"));

        assertThrows(InvalidOperationException.class, () -> new Treatment(inputs, operations));
    }

    private Treatment demoTreatment() throws InvalidOperationException {
        return new Treatment(inputs, List.of(
                new Addition(List.of("A", "B")),
                new Rotation("A", 2),
                new Mirror("B")));
    }
}
