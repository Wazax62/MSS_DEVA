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
import java.util.regex.Pattern;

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

    private static final String PLAN_MODELE = "donnees/plans/plan_modele.json";

    private String output;
    private Path reportsDir;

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
        assertTrue(output.contains("BILAN DU TRAITEMENT"));
        assertTrue(output.contains("Coût total du traitement : 147"));
    }

    @Test
    void traitementManuel_ordinateur2_enregistreLeBilanTxtDansLeDossierDesBilans()
            throws IOException {
        Path csv = Files.createTempFile("annexeA", ".csv");
        csv.toFile().deleteOnExit();
        Files.writeString(csv, "1;2;1;0\n0;1;2;1\n1;0;1;2\n2;1;0;1\n", StandardCharsets.UTF_8);

        play("3", "2", "2", csv.toString(), "4", "4", "A", "A", "5", "0", "0");

        List<Path> files = reportFiles();
        assertEquals(1, files.size());
        assertTrue(files.get(0).getFileName().toString().endsWith(".txt"));
        assertTrue(output.contains("Bilan enregistré : " + files.get(0)));
        assertTrue(Files.readString(files.get(0), StandardCharsets.UTF_8)
                .contains("Enregistrement du bilan - actions pondérées :"));
    }

    @Test
    void planDeTest_troisOrdinateurs_unBilanChacunPuisLaComparaison() throws IOException {
        play("4", "1", PLAN_MODELE, "1", "2", "3", "5", "0");

        assertTrue(output.contains("Plan « Plan_test_1 » valide : 2 matrice(s), 3 opération(s)."));
        assertEquals(3, count("BILAN DU TRAITEMENT"));
        assertTrue(output.contains("Exécution du plan « Plan_test_1 » sur Ordinateur2"));
        assertTrue(output.contains("COMPARAISON DES ORDINATEURS"));
        assertTrue(output.indexOf("COMPARAISON DES ORDINATEURS")
                > output.lastIndexOf("BILAN DU TRAITEMENT"));
        List<Path> files = reportFiles();
        assertEquals(2, files.size());
        assertTrue(files.stream().anyMatch(file -> file.toString().endsWith(".txt")));
        assertTrue(files.stream().anyMatch(file -> file.toString().endsWith(".json")));
        assertTrue(output.contains("Fin de la session."));
    }

    @Test
    void planDeTest_unSeulOrdinateur_pasDeComparaison() {
        play("4", "1", PLAN_MODELE, "1", "5", "0");

        assertEquals(1, count("BILAN DU TRAITEMENT"));
        assertTrue(output.contains("Coût total du traitement : 239"));
        assertFalse(output.contains("COMPARAISON DES ORDINATEURS"));
    }

    @Test
    void planDeTest_aucunOrdinateurSelectionne_refuseLeLancement() {
        play("4", "1", PLAN_MODELE, "5", "0", "0", "0");

        assertTrue(output.contains("Erreur : sélectionnez au moins un ordinateur."));
        assertFalse(output.contains("BILAN DU TRAITEMENT"));
    }

    @Test
    void planDeTest_secondChoixRetireLOrdinateur() {
        play("4", "1", PLAN_MODELE, "1", "1", "5", "0", "0", "0");

        assertTrue(output.contains("[x] Ordinateur1"));
        assertTrue(output.contains("Erreur : sélectionnez au moins un ordinateur."));
    }

    @Test
    void planDeTest_invalide_estRefuseEtAucuneOperationNEstExecutee() {
        play("4", "1", "donnees/plans/plan_invalide_dimensions.json", "0", "0");

        assertTrue(output.contains("Erreur : plan refusé. opération 1 : Les matrices doivent"
                + " toutes avoir la même dimension"));
        assertFalse(output.contains("CHOIX DES ORDINATEURS"));
        assertFalse(output.contains("Opération terminée"));
    }

    @Test
    void planDeTest_fichierIntrouvableEtJsonInvalide_redemandeLeFichier() throws IOException {
        Path broken = Files.createTempFile("plan", ".json");
        broken.toFile().deleteOnExit();
        Files.writeString(broken, "{ \"nom\": ", StandardCharsets.UTF_8);

        play("4", "1", "absent.json", "1", broken.toString(), "1", PLAN_MODELE, "0", "0", "0");

        assertTrue(output.contains("Erreur : plan refusé. fichier introuvable : absent.json"));
        assertTrue(output.contains("Erreur : plan refusé. fichier JSON invalide"));
        assertTrue(output.contains("Plan « Plan_test_1 » valide"));
    }

    @Test
    void planDeTest_creationDOrdinateurPendantLaSelection_ordinateurDisponible() {
        Mss mss = play("4", "1", PLAN_MODELE, "4", "Ordi_Plan", "1", "1", "1", "1", "1", "0",
                "0", "0", "0");

        assertTrue(mss.session().computers().all().stream()
                .anyMatch(computer -> computer.name().equals("Ordi_Plan")));
        assertTrue(output.contains("[ ] Ordi_Plan"));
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

        assertTrue(output.contains("Résultat : valeur entière "));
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

        assertTrue(output.contains("Erreur : un entier de 0 à 4 est attendu."));
        assertTrue(output.contains("Fin de la session."));
    }

    private Mss play(String... inputs) {
        String script = String.join(System.lineSeparator(), List.of(inputs))
                + System.lineSeparator();
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try {
            reportsDir = Files.createTempDirectory("bilans");
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
        Mss mss = new Mss(new ByteArrayInputStream(script.getBytes(StandardCharsets.UTF_8)),
                new PrintStream(bytes, true, StandardCharsets.UTF_8),
                new Random(TestFixtures.SEED), reportsDir);
        mss.start();
        output = bytes.toString(StandardCharsets.UTF_8);
        return mss;
    }

    private List<Path> reportFiles() throws IOException {
        try (var files = Files.list(reportsDir)) {
            return files.sorted().toList();
        }
    }

    private int count(String text) {
        return output.split(Pattern.quote(text), -1).length - 1;
    }

    private static Optional<Computer> findComputer(Mss mss, String name) {
        return mss.session().computers().all().stream()
                .filter(computer -> computer.name().equals(name))
                .findFirst();
    }
}
