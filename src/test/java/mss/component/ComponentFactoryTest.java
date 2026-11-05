package mss.component;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

import mss.TestFixtures;
import mss.exception.InvalidWeightException;
import org.junit.jupiter.api.Test;

class ComponentFactoryTest {

    private static final int VALID_WEIGHT = 5;

    private final ComponentFactory factory = new ComponentFactory(new Random(TestFixtures.SEED));

    @Test
    void predefinedProcessingUnits_ut2_poidsDuTableau4() {
        ProcessingUnit ut2 = factory.predefinedProcessingUnits().get(1);

        assertEquals("UT2", ut2.name());
        assertEquals(3, ut2.weights().weightOf(ProcessingUnitAction.MULTIPLY_BLOCKS));
        assertEquals(2, ut2.weights().weightOf(ProcessingUnitAction.INTEGER_ARITHMETIC));
    }

    @Test
    void predefinedMemories_memoire3_poidsDuTableau5() {
        Memory memory3 = factory.predefinedMemories().get(2);

        assertEquals(1, memory3.weights().weightOf(MemoryAction.STORE_BLOCK));
        assertEquals(7, memory3.weights().weightOf(MemoryAction.STORE_MATRIX_16));
    }

    @Test
    void predefinedInputManagers_entree3_poidsDuTableau6() {
        InputManager input3 = factory.predefinedInputManagers().get(2);

        assertEquals(9, input3.weights().weightOf(InputAction.GENERATE_16));
    }

    @Test
    void predefinedOutputManagers_sortie1_sansAffichageNiEnregistrement() {
        OutputManager output1 = factory.predefinedOutputManagers().get(0);

        assertFalse(output1.displaysMatricesInLogs());
        assertEquals(Optional.empty(), output1.exportFormat());
    }

    @Test
    void predefinedOutputManagers_sortie3_enregistrementJsonPoids2() {
        OutputManager output3 = factory.predefinedOutputManagers().get(2);

        assertTrue(output3.displaysMatricesInLogs());
        assertEquals(Optional.of(ExportFormat.JSON), output3.exportFormat());
        assertEquals(2, output3.weights().weightOf(OutputAction.EXPORT_REPORT));
    }

    @Test
    void createProcessingUnit_poids16_lanceException() {
        Map<ProcessingUnitAction, Integer> weights = validProcessingUnitWeights();
        weights.put(ProcessingUnitAction.ADD_BLOCKS, 16);

        assertThrows(InvalidWeightException.class,
                () -> factory.createProcessingUnit("UT_Perso", weights));
    }

    @Test
    void createProcessingUnit_poidsManquant_lanceException() {
        Map<ProcessingUnitAction, Integer> weights = validProcessingUnitWeights();
        weights.remove(ProcessingUnitAction.ROTATE_BLOCK);

        assertThrows(InvalidWeightException.class,
                () -> factory.createProcessingUnit("UT_Perso", weights));
    }

    @Test
    void createOutputManager_affichagePartiel_lanceException() {
        Map<OutputAction, Integer> weights = new EnumMap<>(OutputAction.class);
        weights.put(OutputAction.SHOW_LOG, 3);
        weights.put(OutputAction.SHOW_MATRIX_2, 2);

        assertThrows(InvalidWeightException.class,
                () -> factory.createOutputManager("Sortie_Perso", weights, null));
    }

    @Test
    void createOutputManager_formatSansPoids_lanceException() {
        Map<OutputAction, Integer> weights = new EnumMap<>(OutputAction.class);
        weights.put(OutputAction.SHOW_LOG, 3);

        assertThrows(InvalidWeightException.class,
                () -> factory.createOutputManager("Sortie_Perso", weights, ExportFormat.TXT));
    }

    private static Map<ProcessingUnitAction, Integer> validProcessingUnitWeights() {
        Map<ProcessingUnitAction, Integer> weights = new EnumMap<>(ProcessingUnitAction.class);
        for (ProcessingUnitAction action : ProcessingUnitAction.values()) {
            weights.put(action, VALID_WEIGHT);
        }
        return weights;
    }
}
