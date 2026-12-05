package com.example.erecepta.farmaceuta;

import com.example.erecepta.backend.client.FarmaceutaService;
import com.example.erecepta.backend.dto.request.RealizacjaPozycjaRequest;
import com.example.erecepta.backend.dto.response.FarmaceutaDaneResponse;
import com.example.erecepta.backend.dto.response.RealizacjaHistoriaResponse;
import com.example.erecepta.backend.dto.response.ReceptaFarmaceutaResponse;
import com.example.erecepta.backend.dto.response.ReceptaPozycjaSzczegolyResponse;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIcon;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIconView;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Window;

import java.util.*;

public class mainFarmPanel {

    private final BorderPane root = new BorderPane();
    private final Integer idFarmaceuty;
    private final FarmaceutaService farmaceutaService = new FarmaceutaService();

    private final TextField peselField = new TextField();
    private final TextField kodField = new TextField();
    private final Button szukajBtn = new Button("Szukaj recept");
    private final Button wyczyscBtn = new Button("Wyczyść");

    private final VBox receptyListContainer = new VBox(10);
    private final VBox szczegolyContainer = new VBox(14);
    private final VBox historiaPreviewContainer = new VBox(10);

    private final Button historiaBtn = new Button("Historia realizacji");
    private final Button odswiezHistorieBtn = new Button("Odśwież historię");
    private final Button wylogujBtn = new Button("Wyloguj");

    private List<ReceptaFarmaceutaResponse> znalezioneRecepty = new ArrayList<>();
    private ReceptaFarmaceutaResponse wybranaRecepta;
    private final Map<Integer, Spinner<Integer>> pozycjaSpinnery = new LinkedHashMap<>();

    public mainFarmPanel(Integer idFarmaceuty, String imie, String nazwisko) {
        this.idFarmaceuty = idFarmaceuty;

        root.getStyleClass().add("farm-root");
        root.setPadding(new Insets(16));

        FarmaceutaDaneResponse daneFarmaceuty = null;
        try {
            if (idFarmaceuty != null) {
                daneFarmaceuty = farmaceutaService.getDaneFarmaceuty(idFarmaceuty);
            }
        } catch (Exception ignored) {
            // Jeśli serwer nie zwrócił dodatkowych danych apteki, wyświetlimy podstawowe dane z logowania
        }

        root.setLeft(buildLeftPanel(imie, nazwisko, daneFarmaceuty));
        root.setCenter(buildCenterPanel());
        root.setRight(buildRightPanel());

        BorderPane.setMargin(root.getLeft(), new Insets(0, 14, 0, 0));
        BorderPane.setMargin(root.getRight(), new Insets(0, 0, 0, 14));

        // Akcje wyszukiwania
        szukajBtn.setOnAction(e -> wykonajWyszukiwanie());
        peselField.setOnAction(e -> wykonajWyszukiwanie());
        kodField.setOnAction(e -> wykonajWyszukiwanie());
        wyczyscBtn.setOnAction(e -> {
            peselField.clear();
            kodField.clear();
            znalezioneRecepty.clear();
            wybranaRecepta = null;
            receptyListContainer.getChildren().setAll(createEmptyHint("Wpisz PESEL pacjenta (i opcjonalnie kod dostępu), aby wyszukać recepty."));
            pokazPustyWidokSzczegolow();
        });

        odswiezHistorieBtn.setOnAction(e -> zaladujPodgladHistorii());

        // Stan początkowy
        receptyListContainer.getChildren().add(createEmptyHint("Wpisz PESEL pacjenta (i opcjonalnie kod dostępu), aby wyszukać recepty."));
        pokazPustyWidokSzczegolow();
        zaladujPodgladHistorii();
    }

    private VBox buildLeftPanel(String imie, String nazwisko, FarmaceutaDaneResponse dane) {
        VBox leftPanel = new VBox(16);
        leftPanel.getStyleClass().add("farm-left-panel");
        leftPanel.setAlignment(Pos.TOP_CENTER);

        FontAwesomeIconView userIcon = new FontAwesomeIconView(FontAwesomeIcon.MEDKIT);
        userIcon.setGlyphSize(48);
        userIcon.setFill(Color.web("#34D399"));

        Label roleLabel = new Label("PANEL FARMACEUTY");
        roleLabel.setStyle("-fx-text-fill: #34D399; -fx-font-size: 12px; -fx-font-weight: bold;");

        Label nameLabel = new Label(imie + " " + nazwisko);
        nameLabel.getStyleClass().add("farm-profile-name");
        nameLabel.setWrapText(true);

        String pwzText = (dane != null && dane.getNrPzw() != null)
                ? "Nr PWZ: " + dane.getNrPzw()
                : "ID farmaceuty: " + idFarmaceuty;
        Label pwzLabel = new Label(pwzText);
        pwzLabel.getStyleClass().add("farm-profile-meta");

        VBox pharmacyBox = new VBox(5);
        pharmacyBox.getStyleClass().add("farm-pharmacy-card");
        Label aptekaTitle = new Label("APTEKA");
        aptekaTitle.getStyleClass().add("farm-pharmacy-title");
        Label aptekaAdres = new Label("Adres: " + (dane != null && dane.getAdresApteki() != null ? dane.getAdresApteki() : "-"));
        aptekaAdres.getStyleClass().add("farm-pharmacy-info");
        aptekaAdres.setWrapText(true);
        Label aptekaTel = new Label("Tel.: " + (dane != null && dane.getTelefonApteki() != null ? dane.getTelefonApteki() : "-"));
        aptekaTel.getStyleClass().add("farm-pharmacy-info");
        pharmacyBox.getChildren().addAll(aptekaTitle, aptekaAdres, aptekaTel);

        historiaBtn.getStyleClass().add("farm-nav-btn");
        historiaBtn.setMaxWidth(Double.MAX_VALUE);

        odswiezHistorieBtn.getStyleClass().add("farm-nav-btn");
        odswiezHistorieBtn.setMaxWidth(Double.MAX_VALUE);

        wylogujBtn.getStyleClass().add("farm-logout-btn");
        wylogujBtn.setMaxWidth(Double.MAX_VALUE);

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        leftPanel.getChildren().addAll(
                userIcon,
                roleLabel,
                nameLabel,
                pwzLabel,
                new Separator(),
                pharmacyBox,
                new Separator(),
                historiaBtn,
                odswiezHistorieBtn,
                spacer,
                wylogujBtn
        );

        return leftPanel;
    }

    private VBox buildCenterPanel() {
        VBox centerPanel = new VBox(16);
        centerPanel.getStyleClass().add("farm-center-panel");

        Label title = new Label("Realizacja E-Recepty");
        title.getStyleClass().add("farm-center-title");

        // Karta wyszukiwania recepty
        VBox searchCard = new VBox(12);
        searchCard.getStyleClass().add("farm-card");

        Label searchTitle = new Label("Wyszukaj receptę pacjenta");
        searchTitle.getStyleClass().add("farm-section-title");

        Label peselLbl = new Label("PESEL PACJENTA *");
        peselLbl.getStyleClass().add("farm-input-label");
        peselField.setPromptText("np. 90010112345");
        peselField.getStyleClass().add("farm-text-field");
        VBox peselBox = new VBox(4, peselLbl, peselField);
        HBox.setHgrow(peselBox, Priority.ALWAYS);

        Label kodLbl = new Label("KOD DOSTĘPU (4 CYFRY / ID — OPCJONALNIE)");
        kodLbl.getStyleClass().add("farm-input-label");
        kodField.setPromptText("np. 4821 (zostaw puste, aby pokazać wszystkie)");
        kodField.getStyleClass().add("farm-text-field");
        VBox kodBox = new VBox(4, kodLbl, kodField);
        HBox.setHgrow(kodBox, Priority.ALWAYS);

        szukajBtn.getStyleClass().add("farm-primary-btn");
        wyczyscBtn.getStyleClass().add("farm-secondary-btn");

        HBox searchRow = new HBox(12, peselBox, kodBox, szukajBtn, wyczyscBtn);
        searchRow.setAlignment(Pos.BOTTOM_LEFT);

        searchCard.getChildren().addAll(searchTitle, searchRow);

        // Karta wyników wyszukiwania (lista recept)
        VBox listCard = new VBox(10);
        listCard.getStyleClass().add("farm-card");
        Label listTitle = new Label("Znalezione recepty");
        listTitle.getStyleClass().add("farm-section-title");

        ScrollPane listScroll = new ScrollPane(receptyListContainer);
        listScroll.getStyleClass().add("farm-scroll");
        listScroll.setFitToWidth(true);
        listScroll.setPrefHeight(200);
        listScroll.setMaxHeight(220);

        listCard.getChildren().addAll(listTitle, listScroll);

        // Karta szczegółów wybranej recepty i realizacji
        VBox detailsCard = new VBox(12);
        detailsCard.getStyleClass().add("farm-card");
        VBox.setVgrow(detailsCard, Priority.ALWAYS);

        ScrollPane detailsScroll = new ScrollPane(szczegolyContainer);
        detailsScroll.getStyleClass().add("farm-scroll");
        detailsScroll.setFitToWidth(true);
        VBox.setVgrow(detailsScroll, Priority.ALWAYS);

        detailsCard.getChildren().add(detailsScroll);

        centerPanel.getChildren().addAll(title, searchCard, listCard, detailsCard);
        return centerPanel;
    }

    private VBox buildRightPanel() {
        VBox rightPanel = new VBox(14);
        rightPanel.getStyleClass().add("farm-right-panel");

        Label rightTitle = new Label("Ostatnie realizacje");
        rightTitle.getStyleClass().add("farm-right-title");

        ScrollPane historyScroll = new ScrollPane(historiaPreviewContainer);
        historyScroll.getStyleClass().add("farm-scroll");
        historyScroll.setFitToWidth(true);
        VBox.setVgrow(historyScroll, Priority.ALWAYS);

        rightPanel.getChildren().addAll(rightTitle, new Separator(), historyScroll);
        return rightPanel;
    }

    private void wykonajWyszukiwanie() {
        String pesel = peselField.getText() != null ? peselField.getText().trim() : "";
        String kod = kodField.getText() != null ? kodField.getText().trim() : "";

        if (pesel.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Brak danych", "Podaj numer PESEL pacjenta.");
            return;
        }

        try {
            znalezioneRecepty = farmaceutaService.szukajRecepty(pesel, kod);
            odswiezListeRecept();

            if (znalezioneRecepty.isEmpty()) {
                wybranaRecepta = null;
                pokazPustyWidokSzczegolow();
                showAlert(Alert.AlertType.INFORMATION, "Brak wyników",
                        "Nie znaleziono recept dla podanych kryteriów wyszukiwania.");
            } else {
                wybierzRecepte(znalezioneRecepty.get(0));
            }
        } catch (Exception ex) {
            showAlert(Alert.AlertType.ERROR, "Błąd wyszukiwania", farmaceutaService.extractErrorMessage(ex));
        }
    }

    private void odswiezListeRecept() {
        receptyListContainer.getChildren().clear();

        if (znalezioneRecepty.isEmpty()) {
            receptyListContainer.getChildren().add(createEmptyHint("Brak recept spełniających kryteria."));
            return;
        }

        for (ReceptaFarmaceutaResponse rx : znalezioneRecepty) {
            HBox row = new HBox(14);
            row.setAlignment(Pos.CENTER_LEFT);
            boolean isSelected = wybranaRecepta != null && Objects.equals(wybranaRecepta.getIdRecepty(), rx.getIdRecepty());
            row.getStyleClass().add(isSelected ? "farm-rx-item-selected" : "farm-rx-item");

            String kodText = (rx.getKodDostepu() != null && !rx.getKodDostepu().isBlank())
                    ? "Kod: " + rx.getKodDostepu()
                    : "Brak kodu";
            Label titleLbl = new Label("Recepta #" + rx.getIdRecepty() + "  |  " + kodText);
            titleLbl.getStyleClass().add("farm-rx-code");

            int liczbaLekow = rx.getPozycje() != null ? rx.getPozycje().size() : 0;
            Label metaLbl = new Label("Wystawiona: " + rx.getDataWystawienia()
                    + "   •   Ważna do: " + rx.getDataWaznosci()
                    + "   •   Lekarz: " + rx.getImieLekarza() + " " + rx.getNazwiskoLekarza()
                    + "   •   Pozycji: " + liczbaLekow);
            metaLbl.getStyleClass().add("farm-rx-meta");

            VBox infoBox = new VBox(4, titleLbl, metaLbl);
            HBox.setHgrow(infoBox, Priority.ALWAYS);

            Label badge = createStatusBadge(rx.getStatus(), rx.isWygasla());

            row.getChildren().addAll(infoBox, badge);
            row.setOnMouseClicked(e -> wybierzRecepte(rx));

            receptyListContainer.getChildren().add(row);
        }
    }

    private void wybierzRecepte(ReceptaFarmaceutaResponse rx) {
        this.wybranaRecepta = rx;
        odswiezListeRecept();
        pokazSzczegolyRecepty(rx);
    }

    private void pokazPustyWidokSzczegolow() {
        szczegolyContainer.getChildren().setAll(
                createEmptyHint("Wybierz receptę z listy powyżej, aby zobaczyć pozycje leków i ją zrealizować.")
        );
    }

    private void pokazSzczegolyRecepty(ReceptaFarmaceutaResponse rx) {
        szczegolyContainer.getChildren().clear();
        pozycjaSpinnery.clear();

        // Nagłówek recepty
        HBox header = new HBox(14);
        header.setAlignment(Pos.CENTER_LEFT);

        String kod = (rx.getKodDostepu() != null && !rx.getKodDostepu().isBlank()) ? rx.getKodDostepu() : "-";
        Label title = new Label("Szczegóły recepty #" + rx.getIdRecepty() + " (Kod dostępu: " + kod + ")");
        title.getStyleClass().add("farm-section-title");
        HBox.setHgrow(title, Priority.ALWAYS);

        Label statusBadge = createStatusBadge(rx.getStatus(), rx.isWygasla());
        header.getChildren().addAll(title, statusBadge);

        // Dane pacjenta i lekarza
        GridPane metaGrid = new GridPane();
        metaGrid.setHgap(24);
        metaGrid.setVgap(6);

        Label pacjentLbl = new Label("Pacjent: " + rx.getImiePacjenta() + " " + rx.getNazwiskoPacjenta()
                + " (PESEL: " + rx.getPeselPacjenta() + ")");
        pacjentLbl.getStyleClass().add("farm-rx-meta");

        String lekarzPwz = rx.getNrPzwLekarza() != null ? " (PWZ: " + rx.getNrPzwLekarza() + ")" : "";
        Label lekarzLbl = new Label("Lekarz: " + rx.getImieLekarza() + " " + rx.getNazwiskoLekarza() + lekarzPwz);
        lekarzLbl.getStyleClass().add("farm-rx-meta");

        Label datyLbl = new Label("Data wystawienia: " + rx.getDataWystawienia()
                + "   |   Data ważności: " + rx.getDataWaznosci());
        datyLbl.getStyleClass().add("farm-rx-meta");

        metaGrid.add(pacjentLbl, 0, 0);
        metaGrid.add(lekarzLbl, 1, 0);
        metaGrid.add(datyLbl, 0, 1, 2, 1);

        szczegolyContainer.getChildren().addAll(header, metaGrid, new Separator());

        boolean moznaRealizowac = !"zrealizowana".equalsIgnoreCase(rx.getStatus())
                && !"anulowana".equalsIgnoreCase(rx.getStatus())
                && !rx.isWygasla();

        if (!moznaRealizowac) {
            String powod;
            if ("zrealizowana".equalsIgnoreCase(rx.getStatus())) {
                powod = "Ta recepta została już w całości zrealizowana.";
            } else if ("anulowana".equalsIgnoreCase(rx.getStatus())) {
                powod = "Ta recepta została anulowana przez lekarza i nie może być zrealizowana.";
            } else {
                powod = "Ta recepta utraciła ważność (" + rx.getDataWaznosci() + ") i nie może być zrealizowana.";
            }
            Label banner = new Label(powod);
            banner.getStyleClass().add("farm-warning-banner");
            banner.setMaxWidth(Double.MAX_VALUE);
            szczegolyContainer.getChildren().add(banner);
        }

        // Pozycje leków
        Label medsTitle = new Label("Przepisane leki (wskaż liczbę opakowań do wydania):");
        medsTitle.getStyleClass().add("farm-input-label");
        szczegolyContainer.getChildren().add(medsTitle);

        VBox medsBox = new VBox(8);
        List<ReceptaPozycjaSzczegolyResponse> pozycje = rx.getPozycje() != null ? rx.getPozycje() : List.of();

        if (pozycje.isEmpty()) {
            medsBox.getChildren().add(createEmptyHint("Brak pozycji leków na tej recepcie."));
        } else {
            for (ReceptaPozycjaSzczegolyResponse poz : pozycje) {
                HBox medRow = new HBox(14);
                medRow.getStyleClass().add("farm-med-row");
                medRow.setAlignment(Pos.CENTER_LEFT);

                Label nameLbl = new Label(poz.getNazwaLeku());
                nameLbl.getStyleClass().add("farm-med-name");

                Label infoLbl = new Label("Dawkowanie: " + poz.getDawkowanie()
                        + "   •   Odpłatność: " + poz.getOdplatnosc()
                        + "   •   Przepisano: " + poz.getLiczbaOpakowan() + " op."
                        + "   •   Wydano: " + poz.getWydaneOpakowania() + " op."
                        + "   •   Pozostało: " + poz.getPozostaloOpakowan() + " op.");
                infoLbl.getStyleClass().add("farm-med-info");

                VBox leftInfo = new VBox(3, nameLbl, infoLbl);
                HBox.setHgrow(leftInfo, Priority.ALWAYS);

                int pozostalo = poz.getPozostaloOpakowan() != null ? poz.getPozostaloOpakowan() : 0;
                Label wydacLbl = new Label("Do wydania:");
                wydacLbl.getStyleClass().add("farm-med-info");

                Spinner<Integer> spinner = new Spinner<>(0, Math.max(0, pozostalo), moznaRealizowac ? pozostalo : 0);
                spinner.setPrefWidth(85);
                spinner.setDisable(!moznaRealizowac || pozostalo <= 0);
                pozycjaSpinnery.put(poz.getIdPozycji(), spinner);

                medRow.getChildren().addAll(leftInfo, wydacLbl, spinner);
                medsBox.getChildren().add(medRow);
            }
        }

        szczegolyContainer.getChildren().add(medsBox);

        // Przyciski realizacji
        Button realizujCzesciowoBtn = new Button("Zrealizuj wybrane (częściowo)");
        realizujCzesciowoBtn.getStyleClass().add("farm-partial-btn");
        realizujCzesciowoBtn.setDisable(!moznaRealizowac || pozycje.isEmpty());

        Button realizujCalaBtn = new Button("Zrealizuj całą receptę");
        realizujCalaBtn.getStyleClass().add("farm-success-btn");
        realizujCalaBtn.setDisable(!moznaRealizowac || pozycje.isEmpty());

        realizujCzesciowoBtn.setOnAction(e -> wykonajRealizacjeCzesciowa(rx));
        realizujCalaBtn.setOnAction(e -> wykonajRealizacjePelna(rx));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox actionsBar = new HBox(12, spacer, realizujCzesciowoBtn, realizujCalaBtn);
        actionsBar.setAlignment(Pos.CENTER_RIGHT);
        actionsBar.setPadding(new Insets(8, 0, 0, 0));

        szczegolyContainer.getChildren().add(actionsBar);
    }

    private void wykonajRealizacjePelna(ReceptaFarmaceutaResponse rx) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        initOwner(confirm);
        confirm.setTitle("Potwierdzenie realizacji");
        confirm.setHeaderText("Zrealizować całą receptę #" + rx.getIdRecepty() + "?");
        confirm.setContentText("Wszystkie pozostałe opakowania leków zostaną oznaczone jako wydane.");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isEmpty() || result.get() != ButtonType.OK) {
            return;
        }

        try {
            ReceptaFarmaceutaResponse zaktualizowana = farmaceutaService.zrealizujCalaRecepte(rx.getIdRecepty(), idFarmaceuty);
            zaktualizujWidokPoRealizacji(zaktualizowana);
            showAlert(Alert.AlertType.INFORMATION, "Sukces",
                    "Recepta #" + zaktualizowana.getIdRecepty() + " została w całości zrealizowana.");
        } catch (Exception ex) {
            showAlert(Alert.AlertType.ERROR, "Błąd realizacji", farmaceutaService.extractErrorMessage(ex));
        }
    }

    private void wykonajRealizacjeCzesciowa(ReceptaFarmaceutaResponse rx) {
        List<RealizacjaPozycjaRequest> doWydania = new ArrayList<>();
        int suma = 0;
        for (Map.Entry<Integer, Spinner<Integer>> entry : pozycjaSpinnery.entrySet()) {
            Integer val = entry.getValue().getValue();
            if (val != null && val > 0) {
                doWydania.add(new RealizacjaPozycjaRequest(entry.getKey(), val));
                suma += val;
            }
        }

        if (suma <= 0) {
            showAlert(Alert.AlertType.WARNING, "Brak wybranych leków",
                    "Wybierz liczbę opakowań (większą niż 0) dla co najmniej jednego leku.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        initOwner(confirm);
        confirm.setTitle("Potwierdzenie wydania");
        confirm.setHeaderText("Wydać wybrane pozycje z recepty #" + rx.getIdRecepty() + "?");
        confirm.setContentText("Łączna liczba wydawanych opakowań: " + suma);

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isEmpty() || result.get() != ButtonType.OK) {
            return;
        }

        try {
            ReceptaFarmaceutaResponse zaktualizowana = farmaceutaService.zrealizujCzesciowo(
                    rx.getIdRecepty(), idFarmaceuty, doWydania
            );
            zaktualizujWidokPoRealizacji(zaktualizowana);
            String statusOpis = "zrealizowana".equalsIgnoreCase(zaktualizowana.getStatus())
                    ? "Recepta została w całości zrealizowana."
                    : "Wydano wybrane opakowania — status recepty: częściowo zrealizowana.";
            showAlert(Alert.AlertType.INFORMATION, "Sukces", statusOpis);
        } catch (Exception ex) {
            showAlert(Alert.AlertType.ERROR, "Błąd realizacji", farmaceutaService.extractErrorMessage(ex));
        }
    }

    private void zaktualizujWidokPoRealizacji(ReceptaFarmaceutaResponse zaktualizowana) {
        for (int i = 0; i < znalezioneRecepty.size(); i++) {
            if (Objects.equals(znalezioneRecepty.get(i).getIdRecepty(), zaktualizowana.getIdRecepty())) {
                znalezioneRecepty.set(i, zaktualizowana);
                break;
            }
        }
        wybierzRecepte(zaktualizowana);
        zaladujPodgladHistorii();
    }

    public void zaladujPodgladHistorii() {
        historiaPreviewContainer.getChildren().clear();
        try {
            List<RealizacjaHistoriaResponse> historia = farmaceutaService.getHistoriaRealizacji(idFarmaceuty);
            if (historia.isEmpty()) {
                Label empty = new Label("Brak zrealizowanych recept.");
                empty.getStyleClass().add("farm-history-card-meta");
                historiaPreviewContainer.getChildren().add(empty);
                return;
            }

            int limit = Math.min(historia.size(), 10);
            for (int i = 0; i < limit; i++) {
                RealizacjaHistoriaResponse item = historia.get(i);
                VBox card = new VBox(4);
                card.getStyleClass().add("farm-history-card");

                Label title = new Label("Recepta #" + item.getIdRecepty() + " (kod: " + item.getKodDostepu() + ")");
                title.getStyleClass().add("farm-history-card-title");

                Label patient = new Label("Pacjent: " + item.getPacjent());
                patient.getStyleClass().add("farm-history-card-meta");

                Label dateAndStatus = new Label(item.getDataRealizacji() + "  •  " + formatStatusLabel(item.getStatusRecepty(), false));
                dateAndStatus.getStyleClass().add("farm-history-card-meta");

                Label meds = new Label(item.getLekiPodsumowanie());
                meds.getStyleClass().add("farm-history-card-meta");
                meds.setWrapText(true);

                card.getChildren().addAll(title, patient, dateAndStatus, meds);
                historiaPreviewContainer.getChildren().add(card);
            }
        } catch (Exception ex) {
            Label err = new Label("Nie udało się wczytać historii.");
            err.getStyleClass().add("farm-history-card-meta");
            historiaPreviewContainer.getChildren().add(err);
        }
    }

    private Label createStatusBadge(String status, boolean wygasla) {
        Label badge = new Label(formatStatusLabel(status, wygasla));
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

    private String formatStatusLabel(String status, boolean wygasla) {
        if (wygasla && !"zrealizowana".equalsIgnoreCase(status) && !"anulowana".equalsIgnoreCase(status)) {
            return "Wygasła";
        }
        if (status == null) {
            return "Wystawiona";
        }
        return switch (status.toLowerCase()) {
            case "wystawiona" -> "Wystawiona";
            case "czesciowo" -> "Częściowo zrealizowana";
            case "zrealizowana" -> "Zrealizowana";
            case "anulowana" -> "Anulowana";
            default -> status;
        };
    }

    private Label createEmptyHint(String text) {
        Label lbl = new Label(text);
        lbl.getStyleClass().add("farm-rx-meta");
        lbl.setWrapText(true);
        return lbl;
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        initOwner(alert);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private void initOwner(Alert alert) {
        Window activeWindow = Window.getWindows().stream()
                .filter(Window::isShowing)
                .findFirst()
                .orElse(null);
        if (activeWindow != null) {
            alert.initOwner(activeWindow);
        }
    }

    public Button getHistoriaBtn() { return historiaBtn; }
    public Button getWylogujBtn() { return wylogujBtn; }
    public FarmaceutaService getFarmaceutaService() { return farmaceutaService; }
    public Parent getView() { return root; }
}
