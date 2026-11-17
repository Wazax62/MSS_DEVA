package mss.report;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import java.util.Optional;

import mss.component.ExportFormat;
import mss.component.OutputManager;
import mss.treatment.TreatmentResult;

/**
 * Publication du bilan d'un traitement (SEL 4.11) : affichage en console par le contrôleur de
 * sortie, sans poids, puis enregistrement automatique dans un fichier si le contrôleur le permet.
 * Le poids de l'enregistrement s'ajoute au coût total avant que le bilan soit produit, pour que
 * le bilan affiché et le fichier contiennent le même coût total. Un fichier par bilan.
 */
public final class ReportService {

    /** Titre de l'étape d'enregistrement dans le détail des coûts. */
    public static final String EXPORT_TITLE = "Enregistrement du bilan";

    private static final DateTimeFormatter STAMP =
            DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    private final Path directory;
    private final Clock clock;

    /**
     * Crée le service.
     *
     * @param directory dossier où les bilans sont enregistrés, non nul
     * @param clock     horloge qui date les noms de fichiers, non nulle
     */
    public ReportService(Path directory, Clock clock) {
        this.directory = Objects.requireNonNull(directory, "directory");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    /**
     * Crée le service avec l'horloge du système.
     *
     * @param directory dossier où les bilans sont enregistrés, non nul
     */
    public ReportService(Path directory) {
        this(directory, Clock.systemDefaultZone());
    }

    /**
     * Affiche le bilan et l'enregistre si le contrôleur de sortie de l'ordinateur le permet.
     *
     * @param result traitement exécuté, non nul
     * @return le bilan publié et le fichier créé, s'il y en a un
     */
    public Published publish(TreatmentResult result) {
        Objects.requireNonNull(result, "result");
        OutputManager output = result.computer().outputManager();
        Optional<Path> file = output.exportFormat()
                .flatMap(format -> reserveFile(output, result.computer().name(), format));
        if (file.isPresent()) {
            result.tracker().startSection(EXPORT_TITLE);
            output.chargeReportExport(result.tracker());
        }
        Report report = Report.of(result);
        String text = ReportText.render(report);
        output.showMessage("");
        output.showMessage(text);
        file.ifPresent(path -> write(output, path,
                output.exportFormat().orElseThrow() == ExportFormat.JSON
                        ? ReportJson.render(report) : text + System.lineSeparator()));
        return new Published(report, file);
    }

    private Optional<Path> reserveFile(OutputManager output, String computerName,
                                       ExportFormat format) {
        String base = "bilan_" + computerName.replaceAll("[^A-Za-z0-9_-]", "_") + "_"
                + LocalDateTime.now(clock).format(STAMP);
        try {
            Files.createDirectories(directory);
            for (int attempt = 1; ; attempt++) {
                String name = base + (attempt == 1 ? "" : "_" + attempt) + "." + format.extension();
                try {
                    return Optional.of(Files.createFile(directory.resolve(name)));
                } catch (FileAlreadyExistsException e) {
                    // Nom déjà pris : on essaie le suivant, un fichier par bilan.
                }
            }
        } catch (IOException e) {
            output.showMessage("Erreur : enregistrement du bilan impossible. " + e.getMessage());
            return Optional.empty();
        }
    }

    private static void write(OutputManager output, Path path, String content) {
        try {
            Files.writeString(path, content, StandardCharsets.UTF_8);
            output.showMessage("Bilan enregistré : " + path);
        } catch (IOException e) {
            output.showMessage("Erreur : écriture du bilan impossible. " + e.getMessage());
        }
    }

    /**
     * Bilan publié.
     *
     * @param report bilan affiché
     * @param file   fichier créé, ou vide si le contrôleur n'enregistre pas les bilans
     */
    public record Published(Report report, Optional<Path> file) {
    }
}
