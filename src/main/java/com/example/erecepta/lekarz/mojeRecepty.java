package com.example.erecepta.lekarz;

import com.example.erecepta.backend.client.LekarzService;
import com.example.erecepta.backend.client.RejestracjaService;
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
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

public class mojeRecepty {

    private final BorderPane root = new BorderPane();
    private final String idLekarza;
    private final LekarzService lekarzService = new LekarzService();

    private final TextField searchField = new TextField();
    private final ComboBox<String> statusFilter = new ComboBox<>();
    private final Label counterLabel = new Label();
    private final Button odswiezBtn = new Button("Odśwież");
    private final Button wyjdz = new Button("Powrót do panelu lekarza");

    private final TableView<ReceptaFarmaceutaResponse> table = new TableView<>();
    private final ObservableList<ReceptaFarmaceutaResponse> tableItems = FXCollections.observableArrayList();
    private List<ReceptaFarmaceutaResponse> wszystkieRecepty = new ArrayList<>();

    private final VBox szczegolyContainer = new VBox(12);

    public mojeRecepty(String idLekarza) {
        this.idLekarza = idLekarza;

        root.getStyleClass().add("farm-history-root");

        // Górny pasek: tytuł + wyszukiwarka + filtr statusu + odśwież
        Label titleLabel = new Label("Moje wystawione e-recepty");
        titleLabel.getStyleClass().add("farm-center-title");

        searchField.setPromptText("Szukaj po pacjencie, PESEL, kodzie dostępu, nr recepty lub nazwie leku...");
        searchField.getStyleClass().add("farm-text-field");
        HBox.setHgrow(searchField, Priority.ALWAYS);

        statusFilter.getItems().addAll(
                "Wszystkie statusy",
                "Wystawiona",
                "Częściowo zrealizowana",
                "Zrealizowana",
                "Anulowana",
                "Wygasła"
        );
        statusFilter.getSelectionModel().selectFirst();
        statusFilter.setPrefWidth(210);

        odswiezBtn.getStyleClass().add("farm-primary-btn");
        counterLabel.getStyleClass().add("farm-rx-meta");

        HBox filterBar = new HBox(12, searchField, statusFilter, odswiezBtn);
        filterBar.setAlignment(Pos.CENTER_LEFT);

        VBox topBox = new VBox(12, titleLabel, filterBar, counterLabel);
        topBox.setPadding(new Insets(0, 0, 16, 0));

        // Tabela recept
        configureTable();

        VBox tableCard = new VBox(table);
        tableCard.getStyleClass().add("farm-card");
        VBox.setVgrow(table, Priority.ALWAYS);
        VBox.setVgrow(tableCard, Priority.ALWAYS);

        // Karta szczegółów zaznaczonej recepty
        VBox detailsCard = new VBox(szczegolyContainer);
        detailsCard.getStyleClass().add("farm-card");
        detailsCard.setMinHeight(210);
        detailsCard.setPrefHeight(245);

        ScrollPane detailsScroll = new ScrollPane(szczegolyContainer);
        detailsScroll.getStyleClass().add("farm-scroll");
        detailsScroll.setFitToWidth(true);
        VBox.setVgrow(detailsScroll, Priority.ALWAYS);
        detailsCard.getChildren().setAll(detailsScroll);

        VBox centerBox = new VBox(14, tableCard, detailsCard);
        VBox.setVgrow(tableCard, Priority.ALWAYS);

        // Dolny pasek
        wyjdz.getStyleClass().add("farm-secondary-btn");
        HBox bottomBox = new HBox(wyjdz);
        bottomBox.setAlignment(Pos.CENTER_RIGHT);
        bottomBox.setPadding(new Insets(16, 0, 0, 0));

        root.setTop(topBox);
        root.setCenter(centerBox);
        root.setBottom(bottomBox);

        // Zdarzenia
        searchField.textProperty().addListener((obs, o, n) -> zastosujFiltry());
        statusFilter.setOnAction(e -> zastosujFiltry());
        odswiezBtn.setOnAction(e -> zaladujDane(null));

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                pokazSzczegoly(newSel);
            } else {
                pokazPusteSzczegoly();
            }
        });

        pokazPusteSzczegoly();
        zaladujDane(null);
    }

    @SuppressWarnings("unchecked")
    private void configureTable() {
        table.setItems(tableItems);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("Brak recept spełniających kryteria wyszukiwania."));

        TableColumn<ReceptaFarmaceutaResponse, String> idCol = new TableColumn<>("Nr");
        idCol.setCellValueFactory(d -> new SimpleStringProperty("#" + safe(d.getValue().getIdRecepty())));
        idCol.setMinWidth(65);
        idCol.setMaxWidth(85);

        TableColumn<ReceptaFarmaceutaResponse, String> kodCol = new TableColumn<>("Kod dostępu");
        kodCol.setCellValueFactory(d -> new SimpleStringProperty(safeStr(d.getValue().getKodDostepu())));
        kodCol.setMinWidth(100);
        kodCol.setMaxWidth(120);

        TableColumn<ReceptaFarmaceutaResponse, String> pacjentCol = new TableColumn<>("Pacjent");
        pacjentCol.setCellValueFactory(d -> new SimpleStringProperty(
                safeStr(d.getValue().getImiePacjenta()) + " " + safeStr(d.getValue().getNazwiskoPacjenta())
        ));
        pacjentCol.setMinWidth(150);

        TableColumn<ReceptaFarmaceutaResponse, String> peselCol = new TableColumn<>("PESEL");
        peselCol.setCellValueFactory(d -> new SimpleStringProperty(safeStr(d.getValue().getPeselPacjenta())));
        peselCol.setMinWidth(115);
        peselCol.setMaxWidth(135);

        TableColumn<ReceptaFarmaceutaResponse, String> dataWystCol = new TableColumn<>("Wystawiona");
        dataWystCol.setCellValueFactory(d -> new SimpleStringProperty(safeStr(d.getValue().getDataWystawienia())));
        dataWystCol.setMinWidth(100);
        dataWystCol.setMaxWidth(120);

        TableColumn<ReceptaFarmaceutaResponse, String> dataWazCol = new TableColumn<>("Ważna do");
        dataWazCol.setCellValueFactory(d -> new SimpleStringProperty(safeStr(d.getValue().getDataWaznosci())));
        dataWazCol.setMinWidth(100);
        dataWazCol.setMaxWidth(120);

        TableColumn<ReceptaFarmaceutaResponse, String> lekiCol = new TableColumn<>("Przepisane leki");
        lekiCol.setCellValueFactory(d -> new SimpleStringProperty(formatLekiShort(d.getValue())));
        lekiCol.setMinWidth(200);

        TableColumn<ReceptaFarmaceutaResponse, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(d -> new SimpleStringProperty(
                formatStatus(d.getValue().getStatus(), d.getValue().isWygasla())
        ));
        statusCol.setMinWidth(150);
        statusCol.setMaxWidth(185);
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

        table.getColumns().setAll(idCol, kodCol, pacjentCol, peselCol, dataWystCol, dataWazCol, lekiCol, statusCol);
    }

    private void zaladujDane(Integer selectId) {
        try {
            wszystkieRecepty = lekarzService.getPelneReceptyLekarza(idLekarza);
            zastosujFiltry();

            if (selectId != null) {
                for (ReceptaFarmaceutaResponse r : tableItems) {
                    if (Objects.equals(r.getIdRecepty(), selectId)) {
                        table.getSelectionModel().select(r);
                        break;
                    }
                }
            } else if (!tableItems.isEmpty()) {
                table.getSelectionModel().selectFirst();
            } else {
                pokazPusteSzczegoly();
            }
        } catch (Exception ex) {
            showAlert(Alert.AlertType.ERROR, "Błąd ładowania", RejestracjaService.extractErrorMessage(ex));
        }
    }

    private void zastosujFiltry() {
        String q = searchField.getText() != null ? searchField.getText().trim().toLowerCase() : "";
        String wybranyStatus = statusFilter.getValue();

        List<ReceptaFarmaceutaResponse> filtered = wszystkieRecepty.stream()
                .filter(rx -> pasujeDoStatusu(rx, wybranyStatus))
                .filter(rx -> q.isEmpty()
                        || contains(rx.getImiePacjenta() + " " + rx.getNazwiskoPacjenta(), q)
                        || contains(rx.getPeselPacjenta(), q)
                        || contains(rx.getKodDostepu(), q)
                        || contains(String.valueOf(rx.getIdRecepty()), q)
                        || contains(formatLekiShort(rx), q))
                .toList();

        tableItems.setAll(filtered);
        counterLabel.setText("Wyświetlane recepty: " + filtered.size() + " z " + wszystkieRecepty.size());
    }

    private boolean pasujeDoStatusu(ReceptaFarmaceutaResponse rx, String filtr) {
        if (filtr == null || "Wszystkie statusy".equals(filtr)) {
            return true;
        }
        String label = formatStatus(rx.getStatus(), rx.isWygasla());
        return label.equalsIgnoreCase(filtr);
    }

    private void pokazPusteSzczegoly() {
        Label hint = new Label("Wybierz receptę z tabeli powyżej, aby zobaczyć jej szczegóły, pobrać PDF lub ją anulować.");
        hint.getStyleClass().add("farm-rx-meta");
        szczegolyContainer.getChildren().setAll(hint);
    }

    private void pokazSzczegoly(ReceptaFarmaceutaResponse rx) {
        szczegolyContainer.getChildren().clear();

        String kod = safeStr(rx.getKodDostepu());
        Label header = new Label("Recepta #" + rx.getIdRecepty() + "   |   Kod dostępu: " + kod);
        header.getStyleClass().add("farm-section-title");
        HBox.setHgrow(header, Priority.ALWAYS);

        Label badge = createStatusBadge(rx.getStatus(), rx.isWygasla());

        Button kopiujKodBtn = new Button("Kopiuj kod");
        kopiujKodBtn.getStyleClass().add("farm-secondary-btn");
        kopiujKodBtn.setDisable("-".equals(kod));
        kopiujKodBtn.setOnAction(e -> {
            ClipboardContent cc = new ClipboardContent();
            cc.putString(kod);
            Clipboard.getSystemClipboard().setContent(cc);
            showAlert(Alert.AlertType.INFORMATION, "Skopiowano", "Kod dostępu (" + kod + ") skopiowano do schowka.");
        });

        Button pdfBtn = new Button("Eksportuj PDF");
        pdfBtn.getStyleClass().add("farm-primary-btn");
        pdfBtn.setOnAction(e -> eksportujPdf(rx));

        boolean moznaAnulowac = "wystawiona".equalsIgnoreCase(rx.getStatus());
        Button anulujBtn = new Button("Anuluj receptę");
        anulujBtn.getStyleClass().add("farm-logout-btn");
        anulujBtn.setDisable(!moznaAnulowac);
        anulujBtn.setOnAction(e -> wykonajAnulowanie(rx));

        HBox topRow = new HBox(10, header, badge, kopiujKodBtn, pdfBtn, anulujBtn);
        topRow.setAlignment(Pos.CENTER_LEFT);

        Label meta = new Label("Pacjent: " + safeStr(rx.getImiePacjenta()) + " " + safeStr(rx.getNazwiskoPacjenta())
                + " (PESEL: " + safeStr(rx.getPeselPacjenta()) + ")"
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

            Label info = new Label("Przepisano: " + p.getLiczbaOpakowan() + " op."
                    + "  |  Wydano: " + p.getWydaneOpakowania() + " op."
                    + "  |  Dawkowanie: " + safeStr(p.getDawkowanie())
                    + "  |  Odpłatność: " + safeStr(p.getOdplatnosc()));
            info.getStyleClass().add("farm-med-info");

            row.getChildren().addAll(name, info);
            medsBox.getChildren().add(row);
        }

        szczegolyContainer.getChildren().addAll(topRow, meta, new Separator(), medsBox);
    }

    private void wykonajAnulowanie(ReceptaFarmaceutaResponse rx) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        initOwner(confirm);
        confirm.setTitle("Anulowanie recepty");
        confirm.setHeaderText("Czy na pewno chcesz anulować receptę #" + rx.getIdRecepty() + "?");
        confirm.setContentText("Po anulowaniu pacjent nie będzie mógł zrealizować tej recepty w aptece.");

        Optional<ButtonType> res = confirm.showAndWait();
        if (res.isEmpty() || res.get() != ButtonType.OK) {
            return;
        }

        try {
            Integer lekarzIdInt = null;
            try {
                lekarzIdInt = Integer.valueOf(idLekarza);
            } catch (NumberFormatException ignored) {
            }
            lekarzService.anulujRecepte(rx.getIdRecepty(), lekarzIdInt);
            showAlert(Alert.AlertType.INFORMATION, "Anulowano",
                    "Recepta #" + rx.getIdRecepty() + " została anulowana.");
            zaladujDane(rx.getIdRecepty());
        } catch (Exception ex) {
            showAlert(Alert.AlertType.ERROR, "Nie można anulować", RejestracjaService.extractErrorMessage(ex));
        }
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
            byte[] pdf = lekarzService.pobierzPdfRecepty(rx.getIdRecepty());
            Files.write(target.toPath(), pdf);
            showAlert(Alert.AlertType.INFORMATION, "Zapisano PDF",
                    "Plik PDF został zapisany w:\n" + target.getAbsolutePath());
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
        initOwner(alert);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    private void initOwner(Alert alert) {
        Window activeWindow = Window.getWindows().stream().filter(Window::isShowing).findFirst().orElse(null);
        if (activeWindow != null) {
            alert.initOwner(activeWindow);
        }
    }

    public Button getWyjdz() { return wyjdz; }
    public Parent getView() { return root; }
}
