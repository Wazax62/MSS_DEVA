package mss.registry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Random;

import mss.TestFixtures;
import mss.component.ComponentFactory;
import mss.computer.Computer;
import mss.computer.ComputerFactory;
import mss.exception.DuplicateNameException;
import org.junit.jupiter.api.Test;

class NamedRegistryTest {

    private final Session session = new Session(
            new ComponentFactory(new Random(TestFixtures.SEED)), new ComputerFactory());

    @Test
    void session_auLancement_contientLesElementsPredefinis() {
        assertEquals(3, session.processingUnits().all().size());
        assertEquals(3, session.memories().all().size());
        assertEquals(3, session.inputManagers().all().size());
        assertEquals(3, session.outputManagers().all().size());
        assertEquals(List.of("Ordinateur1", "Ordinateur2", "Ordinateur3"),
                session.computers().all().stream().map(Computer::name).toList());
    }

    @Test
    void session_ordinateursPredefinis_partagentLesComposantsDesRegistres() {
        Computer ordinateur2 = session.computers().all().get(1);

        assertSame(session.memories().all().get(1), ordinateur2.memory());
    }

    @Test
    void register_nouveauNom_ajouteApresLesPredefinis() throws DuplicateNameException {
        Computer custom = createComputer("Ordi_Perso");

        session.computers().register(custom);

        assertEquals(custom, session.computers().all().get(3));
    }

    @Test
    void register_nomDUnPredefini_lanceException() {
        Computer duplicate = createComputer("Ordinateur1");

        assertThrows(DuplicateNameException.class, () -> session.computers().register(duplicate));
        assertEquals(3, session.computers().all().size());
    }

    @Test
    void contains_majusculesEtEspacesDifferents_trouveLeNom() {
        assertTrue(session.processingUnits().contains("  ut1 "));
        assertFalse(session.processingUnits().contains("UT4"));
    }

    @Test
    void duplicateMessage_memoire_indiqueLElementExistant() {
        assertEquals("Une mémoire nommée \"Mémoire1\" existe déjà.",
                session.memories().duplicateMessage("Mémoire1"));
    }

    private Computer createComputer(String name) {
        return session.computerFactory().createComputer(name,
                session.processingUnits().all().get(0), session.memories().all().get(0),
                session.inputManagers().all().get(0), session.outputManagers().all().get(0));
    }
}
