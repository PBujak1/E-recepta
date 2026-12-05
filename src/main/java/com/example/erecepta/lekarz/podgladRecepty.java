package com.example.erecepta.lekarz;

import com.example.erecepta.backend.client.LekarzService;
import com.example.erecepta.backend.client.RejestracjaService;
import com.example.erecepta.backend.dto.response.ReceptaFarmaceutaResponse;
import com.example.erecepta.backend.dto.response.ReceptaPozycjaSzczegolyResponse;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.io.File;
import java.nio.file.Files;
import java.util.List;

/**
 * Widok podsumowania wygenerowanej e-recepty z 4-cyfrowym kodem dostępu,
 * kompletnymi danymi pacjenta/lekarza/leków oraz eksportem do pliku PDF.
 */
public class podgladRecepty {

    private final VBox root = new VBox(20);
    private final ReceptaFarmaceutaResponse recepta;
    private final LekarzService lekarzService = new LekarzService();

    private final Button kopiujKodBtn = new Button("Kopiuj kod dostępu");
    private final Button pobierzPdfBtn = new Button("Eksportuj receptę do PDF");
    private final Button powrotBtn = new Button("Powrót do panelu lekarza");

    public podgladRecepty(ReceptaFarmaceutaResponse recepta) {
        this.recepta = recepta;

        root.setPadding(new Insets(28, 48, 28, 48));
        root.setAlignment(Pos.TOP_CENTER);
        root.getStyleClass().add("farm-history-root");

        Label pageTitle = new Label("Wygenerowana E-Recepta");
        pageTitle.getStyleClass().add("farm-center-title");

        VBox card = new VBox(18);
        card.getStyleClass().add("farm-card");
        card.setMaxWidth(880);

        // 1. Sekcja kodu dostępu i statusu
        String kodRaw = recepta.getKodDostepu() != null && !recepta.getKodDostepu().isBlank()
                ? recepta.getKodDostepu() : "----";
        String kodSpaced = String.join(" ", kodRaw.split(""));

        Label kodCaption = new Label("KOD DOSTĘPU DLA PACJENTA");
        kodCaption.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #1D4ED8;");

        Label kodBig = new Label(kodSpaced);
        kodBig.setStyle("-fx-font-size: 40px; -fx-font-weight: bold; -fx-text-fill: #0F172A; -fx-font-family: 'Consolas', 'Monospace';");

        Label nrLbl = new Label("Nr recepty: #" + recepta.getIdRecepty());
        nrLbl.getStyleClass().add("farm-rx-meta");

        VBox codeLeft = new VBox(4, kodCaption, kodBig, nrLbl);

        Label statusBadge = new Label(formatStatus(recepta.getStatus()));
        statusBadge.getStyleClass().addAll("farm-badge", "farm-badge-wystawiona");

        Label dataWystLbl = new Label("Data wystawienia: " + safe(recepta.getDataWystawienia()));
        dataWystLbl.getStyleClass().add("farm-rx-meta");

        Label dataWazLbl = new Label("Ważna do: " + safe(recepta.getDataWaznosci()));
        dataWazLbl.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #0F172A;");

        VBox codeRight = new VBox(6, statusBadge, dataWystLbl, dataWazLbl);
        codeRight.setAlignment(Pos.CENTER_RIGHT);

        Region codeSpacer = new Region();
        HBox.setHgrow(codeSpacer, Priority.ALWAYS);

        HBox codeBanner = new HBox(20, codeLeft, codeSpacer, codeRight);
        codeBanner.setAlignment(Pos.CENTER_LEFT);
        codeBanner.setPadding(new Insets(18, 22, 18, 22));
        codeBanner.setStyle("-fx-background-color: #EFF6FF; -fx-border-color: #93C5FD; -fx-border-width: 1.5; -fx-background-radius: 12; -fx-border-radius: 12;");

        // 2. Dane pacjenta i lekarza
        VBox pacjentBox = new VBox(4);
        pacjentBox.setPadding(new Insets(12, 16, 12, 16));
        pacjentBox.setStyle("-fx-background-color: #F8FAFC; -fx-border-color: #E2E8F0; -fx-background-radius: 10; -fx-border-radius: 10;");
        Label pHead = new Label("PACJENT");
        pHead.getStyleClass().add("farm-input-label");
        Label pName = new Label(safe(recepta.getImiePacjenta()) + " " + safe(recepta.getNazwiskoPacjenta()));
        pName.getStyleClass().add("farm-med-name");
        Label pPesel = new Label("PESEL: " + safe(recepta.getPeselPacjenta()));
        pPesel.getStyleClass().add("farm-med-info");
        pacjentBox.getChildren().addAll(pHead, pName, pPesel);
        HBox.setHgrow(pacjentBox, Priority.ALWAYS);

        VBox lekarzBox = new VBox(4);
        lekarzBox.setPadding(new Insets(12, 16, 12, 16));
        lekarzBox.setStyle("-fx-background-color: #F8FAFC; -fx-border-color: #E2E8F0; -fx-background-radius: 10; -fx-border-radius: 10;");
        Label lHead = new Label("WYSTAWIAJĄCY LEKARZ");
        lHead.getStyleClass().add("farm-input-label");
        Label lName = new Label(safe(recepta.getImieLekarza()) + " " + safe(recepta.getNazwiskoLekarza()));
        lName.getStyleClass().add("farm-med-name");
        String pwz = recepta.getNrPzwLekarza() != null ? String.valueOf(recepta.getNrPzwLekarza()) : "-";
        Label lPwz = new Label("Nr PWZ: " + pwz);
        lPwz.getStyleClass().add("farm-med-info");
        lekarzBox.getChildren().addAll(lHead, lName, lPwz);
        HBox.setHgrow(lekarzBox, Priority.ALWAYS);

        HBox peopleRow = new HBox(16, pacjentBox, lekarzBox);

        // 3. Lista leków na recepcie
        Label medsTitle = new Label("Przepisane leki");
        medsTitle.getStyleClass().add("farm-section-title");

        VBox medsBox = new VBox(8);
        List<ReceptaPozycjaSzczegolyResponse> pozycje = recepta.getPozycje() != null ? recepta.getPozycje() : List.of();
        for (int i = 0; i < pozycje.size(); i++) {
            ReceptaPozycjaSzczegolyResponse p = pozycje.get(i);
            HBox row = new HBox(14);
            row.getStyleClass().add("farm-med-row");
            row.setAlignment(Pos.CENTER_LEFT);

            Label nameLbl = new Label((i + 1) + ". " + safe(p.getNazwaLeku()));
            nameLbl.getStyleClass().add("farm-med-name");

            Label detailsLbl = new Label("Opakowań: " + p.getLiczbaOpakowan()
                    + "   •   Dawkowanie: " + safe(p.getDawkowanie())
                    + "   •   Odpłatność: " + safe(p.getOdplatnosc()));
            detailsLbl.getStyleClass().add("farm-med-info");

            VBox left = new VBox(2, nameLbl, detailsLbl);
            HBox.setHgrow(left, Priority.ALWAYS);

            row.getChildren().add(left);
            medsBox.getChildren().add(row);
        }

        // 4. Przyciski akcji
        kopiujKodBtn.getStyleClass().add("farm-primary-btn");
        pobierzPdfBtn.getStyleClass().add("farm-success-btn");
        powrotBtn.getStyleClass().add("farm-secondary-btn");

        kopiujKodBtn.setOnAction(e -> {
            ClipboardContent content = new ClipboardContent();
            content.putString(kodRaw);
            Clipboard.getSystemClipboard().setContent(content);
            showAlert(Alert.AlertType.INFORMATION, "Skopiowano", "Kod dostępu (" + kodRaw + ") został skopiowany do schowka.");
        });

        pobierzPdfBtn.setOnAction(e -> eksportujDoPdf());

        Region btnSpacer = new Region();
        HBox.setHgrow(btnSpacer, Priority.ALWAYS);
        HBox actionsBar = new HBox(12, powrotBtn, btnSpacer, kopiujKodBtn, pobierzPdfBtn);
        actionsBar.setAlignment(Pos.CENTER);

        card.getChildren().addAll(
                codeBanner,
                peopleRow,
                new Separator(),
                medsTitle,
                medsBox,
                new Separator(),
                actionsBar
        );

        VBox wrapper = new VBox(card);
        wrapper.setAlignment(Pos.TOP_CENTER);
        ScrollPane scroll = new ScrollPane(wrapper);
        scroll.getStyleClass().add("farm-scroll");
        scroll.setFitToWidth(true);
        VBox.setVgrow(scroll, Priority.ALWAYS);

        root.getChildren().addAll(pageTitle, scroll);
    }

    private void eksportujDoPdf() {
        Window owner = Window.getWindows().stream().filter(Window::isShowing).findFirst().orElse(null);

        FileChooser chooser = new FileChooser();
        chooser.setTitle("Zapisz wydruk informacyjny e-recepty (PDF)");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Dokument PDF (*.pdf)", "*.pdf"));
        String defaultName = "erecepta_" + recepta.getIdRecepty()
                + (recepta.getKodDostepu() != null ? "_" + recepta.getKodDostepu() : "") + ".pdf";
        chooser.setInitialFileName(defaultName);

        File targetFile = chooser.showSaveDialog(owner);
        if (targetFile == null) {
            return;
        }

        try {
            byte[] pdfBytes = lekarzService.pobierzPdfRecepty(recepta.getIdRecepty());
            Files.write(targetFile.toPath(), pdfBytes);
            showAlert(Alert.AlertType.INFORMATION, "Zapisano plik PDF",
                    "Wydruk informacyjny e-recepty został zapisany w:\n" + targetFile.getAbsolutePath());
        } catch (Exception ex) {
            showAlert(Alert.AlertType.ERROR, "Błąd eksportu PDF", RejestracjaService.extractErrorMessage(ex));
        }
    }

    private String formatStatus(String status) {
        if (status == null) return "Wystawiona";
        return switch (status.toLowerCase()) {
            case "wystawiona" -> "Wystawiona";
            case "czesciowo" -> "Częściowo zrealizowana";
            case "zrealizowana" -> "Zrealizowana";
            case "anulowana" -> "Anulowana";
            default -> status;
        };
    }

    private String safe(String val) {
        return val != null && !val.isBlank() ? val : "-";
    }

    private void showAlert(Alert.AlertType type, String title, String msg) {
        Alert alert = new Alert(type);
        Window activeWindow = Window.getWindows().stream().filter(Window::isShowing).findFirst().orElse(null);
        if (activeWindow != null) {
            alert.initOwner(activeWindow);
        }
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    public Button getPowrotBtn() { return powrotBtn; }
    public Parent getView() { return root; }
}
