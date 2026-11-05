package mss;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.Random;

import mss.component.ExportFormat;
import mss.component.OutputAction;
import mss.component.OutputManager;
import mss.computer.Computer;
import org.junit.jupiter.api.Test;

/**
 * Sessions complètes jouées au clavier : chaque test envoie une suite de saisies au menu
 * principal, puis vérifie la session et l'affichage.
 */
class MssScenarioTest {

    private String output;

    @Test
    void creationOrdinateur_exempleAnnexeD_ordinateurAjouteAuRegistre() {
        Mss mss = play("2", "2", "Ordi_Perso", "1", "2", "1",
                "4", "Sortie_Perso", "3", "1", "1", "2", "3", "5", "7", "1", "2", "4",
                "1", "1", "0", "0");

        Computer computer = findComputer(mss, "Ordi_Perso").orElseThrow();
        assertEquals("UT1", computer.processingUnit().name());
        assertEquals("Mémoire2", computer.memory().name());
        assertEquals("Entrée1", computer.inputManager().name());
        OutputManager output1 = computer.outputManager();
        assertEquals("Sortie_Perso", output1.name());
        assertEquals(Optional.of(ExportFormat.JSON), output1.exportFormat());
        assertEquals(7, output1.weights().weightOf(OutputAction.SHOW_MATRIX_16));
        assertTrue(output.contains("Ordinateur \"Ordi_Perso\" créé avec succès."));
    }

    @Test
    void creationOrdinateur_nomDejaUtilise_refuseAvecMessage() {
        Mss mss = play("2", "2", "ordinateur1", "Mon_Ordi", "3", "3", "3", "3", "1", "0", "0");

        assertTrue(output.contains("Un ordinateur nommé \"ordinateur1\" existe déjà."));
        assertEquals("UT3", findComputer(mss, "Mon_Ordi").orElseThrow()
                .processingUnit().name());
    }

    @Test
    void creationOrdinateur_retourEtapePrecedente_remplaceLeChoix() {
        Mss mss = play("2", "2", "Ordi_B", "1", "0", "2", "1", "1", "1", "1", "0", "0");

        assertEquals("UT2", findComputer(mss, "Ordi_B").orElseThrow().processingUnit().name());
    }

    @Test
    void creationOrdinateur_modifierDepuisLeRecapitulatif_remplaceLeComposant() {
        Mss mss = play("2", "2", "Ordi_C", "1", "1", "1", "1", "2", "4", "3", "1", "0", "0");

        assertEquals("Sortie3", findComputer(mss, "Ordi_C").orElseThrow()
                .outputManager().name());
    }

    @Test
    void creationOrdinateur_annulee_registreInchange() {
        Mss mss = play("2", "2", "Ordi_D", "1", "1", "1", "1", "0", "0", "0");

        assertEquals(3, mss.session().computers().all().size());
        assertTrue(output.contains("Création de l'ordinateur annulée."));
    }

    @Test
    void creationComposant_uniteDeTraitement_disponibleDansLeRegistre() {
        Mss mss = play("1", "2", "1", "UT1", "UT_Rapide", "1", "1", "1", "1", "1", "1",
                "0", "0", "0");

        assertTrue(output.contains("Une unité de traitement nommée \"UT1\" existe déjà."));
        assertEquals("UT_Rapide", mss.session().processingUnits().all().get(3).name());
    }

    @Test
    void creationComposant_poidsHorsIntervalle_redemande() {
        Mss mss = play("1", "2", "2", "Mem_Perso", "16", "abc", "1", "1", "1", "1", "1", "1",
                "1", "0", "0", "0");

        assertTrue(output.contains("Erreur : un entier de 1 à 15 est attendu."));
        assertEquals(4, mss.session().memories().all().size());
    }

    @Test
    void traitementManuel_multiplicationAnnexeA_coute147() throws IOException {
        Path csv = Files.createTempFile("annexeA", ".csv");
        csv.toFile().deleteOnExit();
        Files.writeString(csv, "1;2;1;0\n0;1;2;1\n1;0;1;2\n2;1;0;1\n", StandardCharsets.UTF_8);

        play("3", "1", "2", csv.toString(), "3", "2", "4", "4", "A", "B", "5", "0", "0");

        assertTrue(output.contains("Multiplication - Matrices A et B - Opération terminée"
                + " - Coût cumulé : 147"));
        assertTrue(output.contains("Coût total : 147"));
    }

    @Test
    void traitementManuel_additionDeTaillesDifferentes_refusee() {
        play("3", "1", "3", "1", "3", "2", "4", "1", "2", "A", "B", "0", "0");

        assertTrue(output.contains("Erreur : opération refusée. Les matrices doivent toutes avoir"
                + " la même dimension"));
    }

    @Test
    void traitementManuel_lancementSansOperation_refuse() {
        play("3", "1", "5", "0", "0");

        assertTrue(output.contains("ajoutez au moins une opération"));
    }

    @Test
    void traitementManuel_determinant16x16Aleatoire_resultatSansErreur() {
        play("3", "1", "3", "4", "4", "5", "A", "5", "0", "0");

        assertTrue(output.contains("Résultat - Déterminant - Matrice A : "));
        assertFalse(output.contains("Erreur"));
    }

    @Test
    void listeDesComposants_seuleOptionRetour_messageClair() {
        play("1", "1", "1", "0", "0", "0");

        assertTrue(output.contains("Erreur : seul le choix 0 est possible ici."));
    }

    @Test
    void menuPrincipal_choixInvalide_reposeLaQuestion() {
        play("9", "abc", "0");

        assertTrue(output.contains("Erreur : un entier de 0 à 3 est attendu."));
        assertTrue(output.contains("Fin de la session."));
    }

    private Mss play(String... inputs) {
        String script = String.join(System.lineSeparator(), List.of(inputs))
                + System.lineSeparator();
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        Mss mss = new Mss(new ByteArrayInputStream(script.getBytes(StandardCharsets.UTF_8)),
                new PrintStream(bytes, true, StandardCharsets.UTF_8),
                new Random(TestFixtures.SEED));
        mss.start();
        output = bytes.toString(StandardCharsets.UTF_8);
        return mss;
    }

    private static Optional<Computer> findComputer(Mss mss, String name) {
        return mss.session().computers().all().stream()
                .filter(computer -> computer.name().equals(name))
                .findFirst();
    }
}
