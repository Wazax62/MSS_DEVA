package mss.cost;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;

class CostTrackerTest {

    private final CostTracker tracker = new CostTracker();

    @Test
    void record_actionsIdentiques_estRegroupeeAvecSonNombreDExecutions() {
        tracker.startSection("Addition");

        tracker.record("Mémoire1", "Charger un bloc 2x2", 2);
        tracker.record("UT1", "Addition de deux blocs 2x2", 2);
        tracker.record("Mémoire1", "Charger un bloc 2x2", 2);

        List<ActionLine> lines = tracker.sections().get(0).lines();
        assertEquals(2, lines.size());
        assertEquals(new ActionLine("Mémoire1", "Charger un bloc 2x2", 2, 2), lines.get(0));
        assertEquals(4L, lines.get(0).cost());
        assertEquals(6, tracker.total());
    }

    @Test
    void sections_plusieursEtapes_gardentLOrdreEtLeurPropreCout() {
        tracker.startSection("Acquisition");
        tracker.record("Entrée1", "Charger un CSV 4x4", 2);
        tracker.startSection("Multiplication");
        tracker.record("UT1", "Multiplication de deux blocs 2x2", 7);
        tracker.record("UT1", "Multiplication de deux blocs 2x2", 7);

        List<CostSection> sections = tracker.sections();

        assertEquals(2, sections.size());
        assertEquals("Acquisition", sections.get(0).title());
        assertEquals(2L, sections.get(0).total());
        assertEquals(14L, sections.get(1).total());
        assertEquals(16, tracker.total());
    }

    @Test
    void record_sansEtapeOuverte_utiliseUneEtapeParDefaut() {
        tracker.record("UT1", "Addition de deux blocs 2x2", 2);

        assertEquals(1, tracker.sections().size());
        assertEquals("Actions pondérées", tracker.sections().get(0).title());
    }

    @Test
    void record_memeActionAvecDeuxComposants_resteDeuxLignes() {
        tracker.startSection("Étape");
        tracker.record("UT1", "Action", 3);
        tracker.record("UT2", "Action", 3);

        assertEquals(2, tracker.sections().get(0).lines().size());
    }

    @Test
    void record_poidsNul_lanceException() {
        assertThrows(IllegalArgumentException.class, () -> tracker.record("UT1", "Action", 0));
    }

    @Test
    void sections_aucuneAction_retourneListeVide() {
        assertEquals(0, tracker.sections().size());
        assertEquals(0, tracker.total());
    }
}
