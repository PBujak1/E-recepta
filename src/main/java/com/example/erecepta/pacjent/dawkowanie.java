package com.example.erecepta.pacjent;

import com.example.erecepta.backend.client.PacjentController;
import com.example.erecepta.backend.client.RejestracjaService;
import com.example.erecepta.backend.dto.response.DawkowanieResponse;
import com.example.erecepta.backend.dto.response.ReceptaFarmaceutaResponse;
import com.example.erecepta.backend.dto.response.ReceptaPozycjaSzczegolyResponse;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Widok "Moje recepty i dawkowanie" dla pacjenta:
 * tabela recept z kodem dostępu, statusem, datami, lekarzem, wyszukiwarką,
 * filtrem statusu, szczegółami dawkowania oraz eksportem do PDF.
 */
public class dawkowanie {

    private final BorderPane root = new BorderPane();
    private final String peselPacjenta;
    private final PacjentController pacjentController = new PacjentController();

    private final TextField searchField = new TextField();
    private final ComboBox<String> statusFilter = new ComboBox<>();
    private final Label counterLabel = new Label();
    private final Button odswiezBtn = new Button("Odśwież");
    private final Button wyjdz = new Button("Powrót do panelu pacjenta");

    private final TableView<ReceptaFarmaceutaResponse> table = new TableView<>();
    private final ObservableList<ReceptaFarmaceutaResponse> tableItems = FXCollections.observableArrayList();
    private List<ReceptaFarmaceutaResponse> wszystkieRecepty = new ArrayList<>();

    private final VBox szczegolyContainer = new VBox(12);

    public dawkowanie(String peselPacjenta) {
        this.peselPacjenta = peselPacjenta;

        root.getStyleClass().add("farm-history-root");

        Label titleLabel = new Label("Moje E-Recepty i Dawkowanie");
        titleLabel.getStyleClass().add("farm-center-title");

        searchField.setPromptText("Szukaj po nazwie leku, kodzie dostępu, nr recepty lub nazwisku lekarza...");
        searchField.getStyleClass().add("farm-text-field");
        HBox.setHgrow(searchField, Priority.ALWAYS);

        statusFilter.getItems().addAll(
                "Wszystkie statusy",
                "Aktywne (do realizacji)",
                "Wystawiona",
                "Częściowo zrealizowana",
                "Zrealizowana",
                "Anulowana",
                "Wygasła"
        );
        statusFilter.getSelectionModel().selectFirst();
        statusFilter.setPrefWidth(220);

        odswiezBtn.getStyleClass().add("farm-primary-btn");
        counterLabel.getStyleClass().add("farm-rx-meta");

        HBox filterBar = new HBox(12, searchField, statusFilter, odswiezBtn);
        filterBar.setAlignment(Pos.CENTER_LEFT);

        VBox topBox = new VBox(12, titleLabel, filterBar, counterLabel);
        topBox.setPadding(new Insets(0, 0, 16, 0));

        configureTable();

        VBox tableCard = new VBox(table);
        tableCard.getStyleClass().add("farm-card");
        VBox.setVgrow(table, Priority.ALWAYS);
        VBox.setVgrow(tableCard, Priority.ALWAYS);

        ScrollPane detailsScroll = new ScrollPane(szczegolyContainer);
        detailsScroll.getStyleClass().add("farm-scroll");
        detailsScroll.setFitToWidth(true);
        VBox.setVgrow(detailsScroll, Priority.ALWAYS);

        VBox detailsCard = new VBox(detailsScroll);
        detailsCard.getStyleClass().add("farm-card");
        detailsCard.setMinHeight(220);
        detailsCard.setPrefHeight(260);

        VBox centerBox = new VBox(14, tableCard, detailsCard);
        VBox.setVgrow(tableCard, Priority.ALWAYS);

        wyjdz.getStyleClass().add("farm-secondary-btn");
        HBox bottomBox = new HBox(wyjdz);
        bottomBox.setAlignment(Pos.CENTER_RIGHT);
        bottomBox.setPadding(new Insets(16, 0, 0, 0));

        root.setTop(topBox);
        root.setCenter(centerBox);
        root.setBottom(bottomBox);

        searchField.textProperty().addListener((obs, o, n) -> zastosujFiltry());
        statusFilter.setOnAction(e -> zastosujFiltry());
        odswiezBtn.setOnAction(e -> zaladujDane());

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                pokazSzczegoly(newSel);
            } else {
                pokazPusteSzczegoly();
            }
        });

        pokazPusteSzczegoly();
        zaladujDane();
    }

    // Konstruktor wstecznie kompatybilny
    public dawkowanie(List<DawkowanieResponse> response) {
        this((String) null);
    }

    @SuppressWarnings("unchecked")
    private void configureTable() {
        table.setItems(tableItems);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("Brak recept do wyświetlenia."));

        TableColumn<ReceptaFarmaceutaResponse, String> idCol = new TableColumn<>("Nr");
        idCol.setCellValueFactory(d -> new SimpleStringProperty("#" + safe(d.getValue().getIdRecepty())));
        idCol.setMinWidth(65);
        idCol.setMaxWidth(85);

        TableColumn<ReceptaFarmaceutaResponse, String> kodCol = new TableColumn<>("Kod dostępu");
        kodCol.setCellValueFactory(d -> new SimpleStringProperty(safeStr(d.getValue().getKodDostepu())));
        kodCol.setMinWidth(105);
        kodCol.setMaxWidth(125);

        TableColumn<ReceptaFarmaceutaResponse, String> lekarzCol = new TableColumn<>("Wystawiający lekarz");
        lekarzCol.setCellValueFactory(d -> new SimpleStringProperty(
                safeStr(d.getValue().getImieLekarza()) + " " + safeStr(d.getValue().getNazwiskoLekarza())
        ));
        lekarzCol.setMinWidth(160);

        TableColumn<ReceptaFarmaceutaResponse, String> dataWystCol = new TableColumn<>("Wystawiona");
        dataWystCol.setCellValueFactory(d -> new SimpleStringProperty(safeStr(d.getValue().getDataWystawienia())));
        dataWystCol.setMinWidth(105);
        dataWystCol.setMaxWidth(125);

        TableColumn<ReceptaFarmaceutaResponse, String> dataWazCol = new TableColumn<>("Ważna do");
        dataWazCol.setCellValueFactory(d -> new SimpleStringProperty(safeStr(d.getValue().getDataWaznosci())));
        dataWazCol.setMinWidth(105);
        dataWazCol.setMaxWidth(125);

        TableColumn<ReceptaFarmaceutaResponse, String> lekiCol = new TableColumn<>("Przepisane leki");
        lekiCol.setCellValueFactory(d -> new SimpleStringProperty(formatLekiShort(d.getValue())));
        lekiCol.setMinWidth(220);

        TableColumn<ReceptaFarmaceutaResponse, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(d -> new SimpleStringProperty(
                formatStatus(d.getValue().getStatus(), d.getValue().isWygasla())
        ));
        statusCol.setMinWidth(155);
        statusCol.setMaxWidth(190);
        statusCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    ReceptaFarmaceutaResponse rx = getTableRow() != null ? getTableRow().getItem() : null;
                    Label badge = createStatusBadge(
                            rx != null ? rx.getStatus() : item,
                            rx != null && rx.isWygasla()
                    );
                    setGraphic(badge);
                    setText(null);
                }
            }
        });

        table.getColumns().setAll(idCol, kodCol, lekarzCol, dataWystCol, dataWazCol, lekiCol, statusCol);
    }

    private void zaladujDane() {
        if (peselPacjenta == null || peselPacjenta.isBlank()) {
            wszystkieRecepty = List.of();
            zastosujFiltry();
            return;
        }
        try {
            wszystkieRecepty = pacjentController.getPelneReceptyPacjenta(peselPacjenta);
            zastosujFiltry();
            if (!tableItems.isEmpty()) {
                table.getSelectionModel().selectFirst();
            } else {
                pokazPusteSzczegoly();
            }
        } catch (Exception ex) {
            showAlert(Alert.AlertType.ERROR, "Błąd ładowania recept", RejestracjaService.extractErrorMessage(ex));
        }
    }

    private void zastosujFiltry() {
        String q = searchField.getText() != null ? searchField.getText().trim().toLowerCase() : "";
        String filtr = statusFilter.getValue();

        List<ReceptaFarmaceutaResponse> filtered = wszystkieRecepty.stream()
                .filter(rx -> pasujeDoStatusu(rx, filtr))
                .filter(rx -> q.isEmpty()
                        || contains(rx.getKodDostepu(), q)
                        || contains(String.valueOf(rx.getIdRecepty()), q)
                        || contains(rx.getImieLekarza() + " " + rx.getNazwiskoLekarza(), q)
                        || contains(formatLekiShort(rx), q))
                .toList();

        tableItems.setAll(filtered);
        counterLabel.setText("Twoje recepty: " + filtered.size() + " z " + wszystkieRecepty.size());
    }

    private boolean pasujeDoStatusu(ReceptaFarmaceutaResponse rx, String filtr) {
        if (filtr == null || "Wszystkie statusy".equals(filtr)) {
            return true;
        }
        if ("Aktywne (do realizacji)".equals(filtr)) {
            return !rx.isWygasla()
                    && ("wystawiona".equalsIgnoreCase(rx.getStatus())
                    || "czesciowo".equalsIgnoreCase(rx.getStatus()));
        }
        return formatStatus(rx.getStatus(), rx.isWygasla()).equalsIgnoreCase(filtr);
    }

    private void pokazPusteSzczegoly() {
        Label hint = new Label("Wybierz receptę z tabeli, aby zobaczyć kod dostępu do apteki, szczegółowe dawkowanie leków oraz pobrać wydruk PDF.");
        hint.getStyleClass().add("farm-rx-meta");
        szczegolyContainer.getChildren().setAll(hint);
    }

    private void pokazSzczegoly(ReceptaFarmaceutaResponse rx) {
        szczegolyContainer.getChildren().clear();

        String kod = safeStr(rx.getKodDostepu());
        Label kodBadge = new Label("KOD DO APTEKI: " + kod);
        kodBadge.setStyle("-fx-background-color: #EFF6FF; -fx-border-color: #2563EB; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 6 14 6 14; -fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #1E3A8A;");

        Label statusBadge = createStatusBadge(rx.getStatus(), rx.isWygasla());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button kopiujBtn = new Button("Kopiuj kod");
        kopiujBtn.getStyleClass().add("farm-secondary-btn");
        kopiujBtn.setDisable("-".equals(kod));
        kopiujBtn.setOnAction(e -> {
            ClipboardContent cc = new ClipboardContent();
            cc.putString(kod);
            Clipboard.getSystemClipboard().setContent(cc);
            showAlert(Alert.AlertType.INFORMATION, "Skopiowano", "Kod dostępu (" + kod + ") skopiowano do schowka.");
        });

        Button pdfBtn = new Button("Pobierz wydruk PDF");
        pdfBtn.getStyleClass().add("farm-success-btn");
        pdfBtn.setOnAction(e -> eksportujPdf(rx));

        HBox topRow = new HBox(10, kodBadge, statusBadge, spacer, kopiujBtn, pdfBtn);
        topRow.setAlignment(Pos.CENTER_LEFT);

        String pwz = rx.getNrPzwLekarza() != null ? " (PWZ: " + rx.getNrPzwLekarza() + ")" : "";
        Label meta = new Label("Recepta #" + rx.getIdRecepty()
                + "   •   Lekarz: " + safeStr(rx.getImieLekarza()) + " " + safeStr(rx.getNazwiskoLekarza()) + pwz
                + "   •   Wystawiona: " + safeStr(rx.getDataWystawienia())
                + "   •   Ważna do: " + safeStr(rx.getDataWaznosci()));
        meta.getStyleClass().add("farm-rx-meta");

        VBox medsBox = new VBox(6);
        List<ReceptaPozycjaSzczegolyResponse> pozycje = rx.getPozycje() != null ? rx.getPozycje() : List.of();
        for (int i = 0; i < pozycje.size(); i++) {
            ReceptaPozycjaSzczegolyResponse p = pozycje.get(i);
            HBox row = new HBox(12);
            row.getStyleClass().add("farm-med-row");
            row.setAlignment(Pos.CENTER_LEFT);

            Label name = new Label((i + 1) + ". " + safeStr(p.getNazwaLeku()));
            name.getStyleClass().add("farm-med-name");
            HBox.setHgrow(name, Priority.ALWAYS);

            Label info = new Label("Dawkowanie: " + safeStr(p.getDawkowanie())
                    + "  |  Przepisano: " + p.getLiczbaOpakowan() + " op."
                    + "  |  Pozostało do wykupienia: " + p.getPozostaloOpakowan() + " op."
                    + "  |  Odpłatność: " + safeStr(p.getOdplatnosc()));
            info.getStyleClass().add("farm-med-info");

            row.getChildren().addAll(name, info);
            medsBox.getChildren().add(row);
        }

        szczegolyContainer.getChildren().addAll(topRow, meta, new Separator(), medsBox);
    }

    private void eksportujPdf(ReceptaFarmaceutaResponse rx) {
        Window owner = Window.getWindows().stream().filter(Window::isShowing).findFirst().orElse(null);
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Zapisz wydruk informacyjny e-recepty (PDF)");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Dokument PDF (*.pdf)", "*.pdf"));
        chooser.setInitialFileName("erecepta_" + rx.getIdRecepty()
                + (rx.getKodDostepu() != null ? "_" + rx.getKodDostepu() : "") + ".pdf");

        File target = chooser.showSaveDialog(owner);
        if (target == null) {
            return;
        }
        try {
            byte[] pdf = pacjentController.pobierzPdfRecepty(rx.getIdRecepty());
            Files.write(target.toPath(), pdf);
            showAlert(Alert.AlertType.INFORMATION, "Zapisano PDF",
                    "Wydruk informacyjny e-recepty został zapisany w:\n" + target.getAbsolutePath());
        } catch (Exception ex) {
            showAlert(Alert.AlertType.ERROR, "Błąd eksportu PDF", RejestracjaService.extractErrorMessage(ex));
        }
    }

    private String formatLekiShort(ReceptaFarmaceutaResponse rx) {
        if (rx.getPozycje() == null || rx.getPozycje().isEmpty()) {
            return "-";
        }
        return rx.getPozycje().stream()
                .map(p -> safeStr(p.getNazwaLeku()) + " (" + p.getLiczbaOpakowan() + " op.)")
                .collect(Collectors.joining(", "));
    }

    private Label createStatusBadge(String status, boolean wygasla) {
        Label badge = new Label(formatStatus(status, wygasla));
        badge.getStyleClass().add("farm-badge");
        if (wygasla && !"zrealizowana".equalsIgnoreCase(status) && !"anulowana".equalsIgnoreCase(status)) {
            badge.getStyleClass().add("farm-badge-wygasla");
        } else if ("zrealizowana".equalsIgnoreCase(status)) {
            badge.getStyleClass().add("farm-badge-zrealizowana");
        } else if ("czesciowo".equalsIgnoreCase(status)) {
            badge.getStyleClass().add("farm-badge-czesciowo");
        } else if ("anulowana".equalsIgnoreCase(status)) {
            badge.getStyleClass().add("farm-badge-anulowana");
        } else {
            badge.getStyleClass().add("farm-badge-wystawiona");
        }
        return badge;
    }

    private String formatStatus(String status, boolean wygasla) {
        if (wygasla && !"zrealizowana".equalsIgnoreCase(status) && !"anulowana".equalsIgnoreCase(status)) {
            return "Wygasła";
        }
        if (status == null) return "Wystawiona";
        return switch (status.toLowerCase()) {
            case "wystawiona" -> "Wystawiona";
            case "czesciowo" -> "Częściowo zrealizowana";
            case "zrealizowana" -> "Zrealizowana";
            case "anulowana" -> "Anulowana";
            default -> status;
        };
    }

    private boolean contains(String value, String query) {
        return value != null && value.toLowerCase().contains(query);
    }

    private String safe(Object o) {
        return o != null ? String.valueOf(o) : "-";
    }

    private String safeStr(String s) {
        return s != null && !s.isBlank() ? s : "-";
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

    public Button getWyjdz() { return wyjdz; }
    public Parent getView() { return root; }
}
