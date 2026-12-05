package com.example.erecepta.lekarz;

import com.example.erecepta.backend.client.LekarzService;
import com.example.erecepta.backend.client.RejestracjaService;
import com.example.erecepta.backend.dto.request.LekItemRequest;
import com.example.erecepta.backend.dto.request.ReceptaZbiorczaRequest;
import com.example.erecepta.backend.dto.response.ReceptaFarmaceutaResponse;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Side;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Window;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

public class nowaRecepta {

    private final VBox root = new VBox(18);
    private final String PESEL;
    private final String PESELLek;
    private final LekarzService lekarzService = new LekarzService();

    private final TextField nazwaLeku = new TextField();
    private final Spinner<Integer> liczbaOpakowanSpinner = new Spinner<>(1, 20, 1);
    private final ComboBox<String> odplatnoscBox = new ComboBox<>();
    private final Spinner<Integer> dawkowanieSpinner = new Spinner<>(1, 12, 1);
    private final ComboBox<String> waznoscBox = new ComboBox<>();

    private final Button dodajPozycjeBtn = new Button("+ Dodaj lek do recepty");
    private final VBox listaPozycjiBox = new VBox(8);
    private final List<LekItemRequest> pozycje = new ArrayList<>();

    private static Button wyjdz = new Button("Powrót do panelu lekarza");
    private final Button generujBtn = new Button("Generuj e-receptę");

    private Consumer<ReceptaFarmaceutaResponse> onReceptaGenerated;

    public nowaRecepta(String imie, String nazwisko, String PESEL, String PESELLek) {
        this.PESEL = PESEL;
        this.PESELLek = PESELLek;

        root.setPadding(new Insets(24, 48, 24, 48));
        root.setAlignment(Pos.TOP_CENTER);
        root.getStyleClass().add("farm-history-root");

        Label title = new Label("Generowanie nowej e-recepty");
        title.getStyleClass().add("farm-center-title");

        Label pacjentInfo = new Label("Pacjent: " + imie + " " + nazwisko + "  (PESEL: " + PESEL + ")");
        pacjentInfo.getStyleClass().add("farm-rx-code");

        // Konfiguracja pól dodawania leku
        nazwaLeku.setPromptText("Wpisz lub wybierz lek z bazy (np. Paracetamol, Amoksycylina)...");
        nazwaLeku.getStyleClass().add("farm-text-field");
        nazwaLeku.setMaxWidth(Double.MAX_VALUE);
        podlaczPodpowiedziLekow(nazwaLeku, lekarzService);

        liczbaOpakowanSpinner.setEditable(true);
        liczbaOpakowanSpinner.setMaxWidth(Double.MAX_VALUE);

        odplatnoscBox.getItems().addAll("100% (pełnopłatny)", "Refundowany");
        odplatnoscBox.getSelectionModel().selectFirst();
        odplatnoscBox.setMaxWidth(Double.MAX_VALUE);

        dawkowanieSpinner.setEditable(true);
        dawkowanieSpinner.setMaxWidth(Double.MAX_VALUE);

        waznoscBox.getItems().addAll(
                "30 dni (standardowa)",
                "7 dni (antybiotyk)",
                "120 dni (preparat immunologiczny)",
                "365 dni (recepta roczna)"
        );
        waznoscBox.getSelectionModel().selectFirst();
        waznoscBox.setMaxWidth(Double.MAX_VALUE);

        // Karta dodawania leków
        VBox card = new VBox(16);
        card.getStyleClass().add("farm-card");
        card.setMaxWidth(900);

        Label formTitle = new Label("Dodaj pozycję leku");
        formTitle.getStyleClass().add("farm-section-title");

        GridPane grid = new GridPane();
        grid.setHgap(16);
        grid.setVgap(10);
        ColumnConstraints c1 = new ColumnConstraints();
        c1.setPercentWidth(34);
        c1.setHgrow(Priority.ALWAYS);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setPercentWidth(33);
        c2.setHgrow(Priority.ALWAYS);
        ColumnConstraints c3 = new ColumnConstraints();
        c3.setPercentWidth(33);
        c3.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(c1, c2, c3);

        grid.add(createFieldBox("NAZWA LEKU (PODPOWIEDZI Z BAZY) *", nazwaLeku), 0, 0, 2, 1);
        grid.add(createFieldBox("OKRES WAŻNOŚCI RECEPTY", waznoscBox), 2, 0);
        grid.add(createFieldBox("LICZBA OPAKOWAŃ *", liczbaOpakowanSpinner), 0, 1);
        grid.add(createFieldBox("DAWKOWANIE (RAZY DZIENNIE) *", dawkowanieSpinner), 1, 1);
        grid.add(createFieldBox("ODPŁATNOŚĆ *", odplatnoscBox), 2, 1);

        dodajPozycjeBtn.getStyleClass().add("farm-primary-btn");
        HBox addRow = new HBox(dodajPozycjeBtn);
        addRow.setAlignment(Pos.CENTER_RIGHT);

        Label listTitle = new Label("Pozycje na recepcie");
        listTitle.getStyleClass().add("farm-section-title");

        ScrollPane listScroll = new ScrollPane(listaPozycjiBox);
        listScroll.getStyleClass().add("farm-scroll");
        listScroll.setFitToWidth(true);
        listScroll.setPrefHeight(200);
        listScroll.setMinHeight(140);

        wyjdz.getStyleClass().add("farm-secondary-btn");
        generujBtn.getStyleClass().add("farm-success-btn");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox bottomBar = new HBox(12, wyjdz, spacer, generujBtn);
        bottomBar.setAlignment(Pos.CENTER);

        card.getChildren().addAll(
                pacjentInfo, new Separator(),
                formTitle, grid, addRow, new Separator(),
                listTitle, listScroll, new Separator(),
                bottomBar
        );

        VBox wrapper = new VBox(card);
        wrapper.setAlignment(Pos.TOP_CENTER);
        ScrollPane pageScroll = new ScrollPane(wrapper);
        pageScroll.getStyleClass().add("farm-scroll");
        pageScroll.setFitToWidth(true);
        VBox.setVgrow(pageScroll, Priority.ALWAYS);

        root.getChildren().addAll(title, pageScroll);

        dodajPozycjeBtn.setOnAction(e -> dodajPozycjeDoListy());
        nazwaLeku.setOnAction(e -> dodajPozycjeDoListy());
        generujBtn.setOnAction(e -> generujRecepte());

        odswiezListePozycji();
    }

    private VBox createFieldBox(String labelText, Control control) {
        Label lbl = new Label(labelText);
        lbl.getStyleClass().add("farm-input-label");
        return new VBox(4, lbl, control);
    }

    private void dodajPozycjeDoListy() {
        String nazwa = nazwaLeku.getText() != null ? nazwaLeku.getText().trim() : "";
        if (nazwa.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Brak nazwy leku", "Wpisz lub wybierz nazwę leku.");
            return;
        }

        int opakowania = liczbaOpakowanSpinner.getValue() != null ? liczbaOpakowanSpinner.getValue() : 1;
        int dawkowanie = dawkowanieSpinner.getValue() != null ? dawkowanieSpinner.getValue() : 1;
        int odplatnosc = "Refundowany".equals(odplatnoscBox.getValue()) ? 1 : 0;

        pozycje.add(new LekItemRequest(nazwa, opakowania, odplatnosc, dawkowanie));
        nazwaLeku.clear();
        liczbaOpakowanSpinner.getValueFactory().setValue(1);
        dawkowanieSpinner.getValueFactory().setValue(1);
        odswiezListePozycji();
    }

    private void odswiezListePozycji() {
        listaPozycjiBox.getChildren().clear();
        if (pozycje.isEmpty()) {
            Label empty = new Label("Brak dodanych leków. Wpisz lek powyżej i kliknij '+ Dodaj lek do recepty' (lub od razu 'Generuj e-receptę' dla wpisanego leku).");
            empty.getStyleClass().add("farm-rx-meta");
            empty.setWrapText(true);
            listaPozycjiBox.getChildren().add(empty);
            return;
        }

        for (int i = 0; i < pozycje.size(); i++) {
            final int index = i;
            LekItemRequest item = pozycje.get(i);

            HBox row = new HBox(12);
            row.getStyleClass().add("farm-med-row");
            row.setAlignment(Pos.CENTER_LEFT);

            Label nameLbl = new Label((i + 1) + ". " + item.getNazwaLeku());
            nameLbl.getStyleClass().add("farm-med-name");

            String odplStr = item.getOdplatnosc() != null && item.getOdplatnosc() == 1 ? "Refundowany" : "100%";
            Label infoLbl = new Label("Opakowań: " + item.getLiczbaOpakowan()
                    + "   •   Dawkowanie: " + item.getDawkowanie() + "x dziennie"
                    + "   •   Odpłatność: " + odplStr);
            infoLbl.getStyleClass().add("farm-med-info");

            VBox infoBox = new VBox(2, nameLbl, infoLbl);
            HBox.setHgrow(infoBox, Priority.ALWAYS);

            Button removeBtn = new Button("Usuń");
            removeBtn.getStyleClass().add("farm-secondary-btn");
            removeBtn.setOnAction(e -> {
                pozycje.remove(index);
                odswiezListePozycji();
            });

            row.getChildren().addAll(infoBox, removeBtn);
            listaPozycjiBox.getChildren().add(row);
        }
    }

    private void generujRecepte() {
        // Jeśli lekarz wpisał lek w polu, ale nie kliknął wcześniej "+ Dodaj", dodajmy go automatycznie
        if (pozycje.isEmpty() && nazwaLeku.getText() != null && !nazwaLeku.getText().isBlank()) {
            dodajPozycjeDoListy();
        }

        if (pozycje.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Pusta recepta", "Dodaj co najmniej jeden lek przed wygenerowaniem recepty.");
            return;
        }

        int dniWaznosci = parseDniWaznosci(waznoscBox.getValue());
        ReceptaZbiorczaRequest request = new ReceptaZbiorczaRequest(PESELLek, dniWaznosci, new ArrayList<>(pozycje));

        try {
            ReceptaFarmaceutaResponse wygenerowana = lekarzService.dodajRecepte(PESEL, request);
            pozycje.clear();
            odswiezListePozycji();

            if (onReceptaGenerated != null) {
                onReceptaGenerated.accept(wygenerowana);
            } else {
                showAlert(Alert.AlertType.INFORMATION, "Wygenerowano e-receptę",
                        "Kod dostępu: " + wygenerowana.getKodDostepu()
                                + "\nWażna do: " + wygenerowana.getDataWaznosci());
            }
        } catch (Exception ex) {
            showAlert(Alert.AlertType.ERROR, "Błąd generowania recepty", RejestracjaService.extractErrorMessage(ex));
        }
    }

    private int parseDniWaznosci(String selected) {
        if (selected == null) return 30;
        if (selected.startsWith("7")) return 7;
        if (selected.startsWith("120")) return 120;
        if (selected.startsWith("365")) return 365;
        return 30;
    }

    public static void podlaczPodpowiedziLekow(TextField field, LekarzService service) {
        ContextMenu menu = new ContextMenu();
        PauseTransition debounce = new PauseTransition(Duration.millis(220));

        field.textProperty().addListener((obs, oldText, newText) -> {
            debounce.stop();
            String query = newText != null ? newText.trim() : "";
            if (query.isEmpty()) {
                menu.hide();
                return;
            }
            debounce.setOnFinished(ev -> CompletableFuture.supplyAsync(() -> {
                try {
                    return service.szukajLekow(query);
                } catch (Exception ex) {
                    return List.<String>of();
                }
            }).thenAccept(leki -> Platform.runLater(() -> {
                if (leki.isEmpty() || !field.isFocused()) {
                    menu.hide();
                    return;
                }
                List<MenuItem> items = new ArrayList<>();
                for (String nazwa : leki) {
                    MenuItem item = new MenuItem(nazwa);
                    item.setOnAction(a -> {
                        field.setText(nazwa);
                        field.positionCaret(nazwa.length());
                        menu.hide();
                    });
                    items.add(item);
                }
                menu.getItems().setAll(items);
                if (!menu.isShowing() && field.getScene() != null && field.getScene().getWindow() != null) {
                    menu.show(field, Side.BOTTOM, 0, 2);
                }
            })));
            debounce.playFromStart();
        });

        field.focusedProperty().addListener((obs, oldFocus, newFocus) -> {
            if (!newFocus) {
                menu.hide();
            }
        });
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

    public void setOnReceptaGenerated(Consumer<ReceptaFarmaceutaResponse> onReceptaGenerated) {
        this.onReceptaGenerated = onReceptaGenerated;
    }

    public static Button getWyjdzBtn() { return wyjdz; }
    public Parent getView() { return root; }
    public Button getDodaj() { return generujBtn; }
    public TextField getNazwaLeku() { return nazwaLeku; }
}
