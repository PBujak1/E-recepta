package com.example.erecepta.pacjent;

import com.example.erecepta.backend.client.PacjentController;
import com.example.erecepta.backend.client.RejestracjaService;
import com.example.erecepta.backend.dto.request.PacjentAktualizacjaRequest;
import com.example.erecepta.backend.dto.response.PacjentFullResponse;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Window;

import java.util.List;

public class mojeDanePacjenta {

    private final VBox root = new VBox(20);
    private final String pesel;
    private final PacjentController pacjentController = new PacjentController();

    private final TextField imieField = new TextField();
    private final TextField nazwiskoField = new TextField();
    private final TextField peselField = new TextField();
    private final TextField wiekField = new TextField();
    private final ComboBox<String> plecBox = new ComboBox<>();
    private final TextField telefonField = new TextField();
    private final TextField emailField = new TextField();
    private final TextField adresField = new TextField();

    private final TextField nowaAlergiaField = new TextField();
    private final Button dodajAlergieBtn = new Button("Dodaj alergię");
    private final FlowPane alergieContainer = new FlowPane(10, 10);

    private final Button zapiszBtn = new Button("Zapisz zmiany");
    private final Button wyjdzBtn = new Button("Powrót do panelu pacjenta");

    public mojeDanePacjenta(String pesel) {
        this.pesel = pesel;

        root.setPadding(new Insets(24, 48, 24, 48));
        root.setAlignment(Pos.TOP_CENTER);
        root.getStyleClass().add("farm-history-root");

        Label title = new Label("Moje dane osobowe i alergie");
        title.getStyleClass().add("farm-center-title");

        plecBox.getItems().addAll("Kobieta", "Mężczyzna");
        plecBox.setMaxWidth(Double.MAX_VALUE);

        peselField.setDisable(true);
        nowaAlergiaField.setPromptText("Wpisz nazwę alergii (np. Penicylina)...");

        for (TextField tf : List.of(imieField, nazwiskoField, peselField, wiekField, telefonField, emailField, adresField, nowaAlergiaField)) {
            tf.getStyleClass().add("farm-text-field");
            tf.setMaxWidth(Double.MAX_VALUE);
        }

        // Karta danych osobowych
        VBox card = new VBox(16);
        card.getStyleClass().add("farm-card");
        card.setMaxWidth(840);

        Label daneHeader = new Label("Dane osobowe i kontaktowe");
        daneHeader.getStyleClass().add("farm-section-title");

        GridPane grid = new GridPane();
        grid.setHgap(18);
        grid.setVgap(10);
        ColumnConstraints c1 = new ColumnConstraints();
        c1.setPercentWidth(50);
        c1.setHgrow(Priority.ALWAYS);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setPercentWidth(50);
        c2.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(c1, c2);

        grid.add(createFieldBox("IMIĘ *", imieField), 0, 0);
        grid.add(createFieldBox("NAZWISKO *", nazwiskoField), 1, 0);
        grid.add(createFieldBox("PESEL", peselField), 0, 1);
        grid.add(createFieldBox("PŁEĆ *", plecBox), 1, 1);
        grid.add(createFieldBox("WIEK *", wiekField), 0, 2);
        grid.add(createFieldBox("NUMER TELEFONU (9 CYFR) *", telefonField), 1, 2);
        grid.add(createFieldBox("ADRES E-MAIL *", emailField), 0, 3);
        grid.add(createFieldBox("ADRES ZAMIESZKANIA *", adresField), 1, 3);

        zapiszBtn.getStyleClass().add("farm-success-btn");
        HBox saveRow = new HBox(zapiszBtn);
        saveRow.setAlignment(Pos.CENTER_RIGHT);

        // Sekcja alergii
        Label alergieHeader = new Label("Moje alergie");
        alergieHeader.getStyleClass().add("farm-section-title");

        dodajAlergieBtn.getStyleClass().add("farm-primary-btn");
        HBox.setHgrow(nowaAlergiaField, Priority.ALWAYS);
        HBox addAllergyRow = new HBox(10, nowaAlergiaField, dodajAlergieBtn);
        addAllergyRow.setAlignment(Pos.CENTER_LEFT);

        wyjdzBtn.getStyleClass().add("farm-secondary-btn");
        HBox bottomRow = new HBox(wyjdzBtn);
        bottomRow.setAlignment(Pos.CENTER_LEFT);

        card.getChildren().addAll(
                daneHeader, grid, saveRow,
                new Separator(),
                alergieHeader, addAllergyRow, alergieContainer,
                new Separator(),
                bottomRow
        );

        VBox wrapper = new VBox(card);
        wrapper.setAlignment(Pos.TOP_CENTER);
        ScrollPane scroll = new ScrollPane(wrapper);
        scroll.getStyleClass().add("farm-scroll");
        scroll.setFitToWidth(true);
        VBox.setVgrow(scroll, Priority.ALWAYS);

        root.getChildren().addAll(title, scroll);

        zapiszBtn.setOnAction(e -> zapiszDane());
        dodajAlergieBtn.setOnAction(e -> dodajAlergie());
        nowaAlergiaField.setOnAction(e -> dodajAlergie());

        zaladujDane();
    }

    private VBox createFieldBox(String labelText, Control control) {
        Label lbl = new Label(labelText);
        lbl.getStyleClass().add("farm-input-label");
        return new VBox(4, lbl, control);
    }

    private void zaladujDane() {
        try {
            PacjentFullResponse dane = pacjentController.getDanePacjenta(pesel);
            imieField.setText(nullSafe(dane.getImie()));
            nazwiskoField.setText(nullSafe(dane.getNazwisko()));
            peselField.setText(nullSafe(dane.getPesel()));
            wiekField.setText(dane.getWiek() != null ? String.valueOf(dane.getWiek()) : "");
            if (dane.getPlec() != null) {
                plecBox.setValue(dane.getPlec());
            }
            telefonField.setText(dane.getNumerTelefonu() != null ? String.valueOf(dane.getNumerTelefonu()) : "");
            emailField.setText(nullSafe(dane.getEmail()));
            adresField.setText(nullSafe(dane.getAdres()));

            renderAlergie(pacjentController.getAlergie(pesel));
        } catch (Exception ex) {
            showAlert(Alert.AlertType.ERROR, "Błąd ładowania", RejestracjaService.extractErrorMessage(ex));
        }
    }

    private void zapiszDane() {
        Integer wiek;
        try {
            wiek = Integer.parseInt(wiekField.getText().trim());
        } catch (NumberFormatException ex) {
            showAlert(Alert.AlertType.WARNING, "Błąd walidacji", "Wiek musi być poprawną liczbą całkowitą.");
            return;
        }

        try {
            PacjentAktualizacjaRequest req = new PacjentAktualizacjaRequest(
                    imieField.getText(),
                    nazwiskoField.getText(),
                    wiek,
                    plecBox.getValue(),
                    telefonField.getText(),
                    emailField.getText(),
                    adresField.getText()
            );
            pacjentController.aktualizujDanePacjenta(pesel, req);
            showAlert(Alert.AlertType.INFORMATION, "Zapisano", "Twoje dane zostały pomyślnie zaktualizowane.");
        } catch (Exception ex) {
            showAlert(Alert.AlertType.ERROR, "Błąd aktualizacji", RejestracjaService.extractErrorMessage(ex));
        }
    }

    private void dodajAlergie() {
        String nazwa = nowaAlergiaField.getText() != null ? nowaAlergiaField.getText().trim() : "";
        if (nazwa.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Brak danych", "Wpisz nazwę alergii.");
            return;
        }
        try {
            List<String> zaktualizowane = pacjentController.dodajAlergie(pesel, nazwa);
            nowaAlergiaField.clear();
            renderAlergie(zaktualizowane);
        } catch (Exception ex) {
            showAlert(Alert.AlertType.ERROR, "Błąd", RejestracjaService.extractErrorMessage(ex));
        }
    }

    private void renderAlergie(List<String> alergie) {
        alergieContainer.getChildren().clear();
        if (alergie == null || alergie.isEmpty()) {
            Label empty = new Label("Brak zapisanych alergii.");
            empty.getStyleClass().add("farm-rx-meta");
            alergieContainer.getChildren().add(empty);
            return;
        }
        for (String nazwa : alergie) {
            Label lbl = new Label(nazwa);
            lbl.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 13px;");
            Button delBtn = new Button("✕");
            delBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand; -fx-padding: 0 2 0 6;");
            delBtn.setOnAction(e -> {
                try {
                    renderAlergie(pacjentController.usunAlergie(pesel, nazwa));
                } catch (Exception ex) {
                    showAlert(Alert.AlertType.ERROR, "Błąd", RejestracjaService.extractErrorMessage(ex));
                }
            });
            HBox chip = new HBox(4, lbl, delBtn);
            chip.setAlignment(Pos.CENTER);
            chip.getStyleClass().add("allergy-chip1");
            alergieContainer.getChildren().add(chip);
        }
    }

    private String nullSafe(String s) {
        return s != null ? s : "";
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

    public Button getWyjdzBtn() { return wyjdzBtn; }
    public Parent getView() { return root; }
}
