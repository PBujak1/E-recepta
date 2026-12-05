package com.example.erecepta.lekarz;

import com.example.erecepta.backend.client.LekarzService;
import com.example.erecepta.backend.client.RejestracjaService;
import com.example.erecepta.backend.dto.request.PacjentAktualizacjaRequest;
import com.example.erecepta.backend.dto.request.RejestracjaPacjentRequest;
import com.example.erecepta.backend.dto.response.PacjentDaneResponse;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Window;

import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;

public class zarzadzajPacjentem {

    private final VBox root = new VBox(20);
    private final LekarzService lekarzService = new LekarzService();
    private final boolean trybEdycji;
    private final String edytowanyPesel;

    private final TextField imieField = new TextField();
    private final TextField nazwiskoField = new TextField();
    private final TextField peselField = new TextField();
    private final TextField wiekField = new TextField();
    private final ComboBox<String> plecBox = new ComboBox<>();
    private final TextField adresField = new TextField();
    private final TextField telefonField = new TextField();
    private final TextField emailField = new TextField();
    private final TextField alergieField = new TextField();

    private final Button zapiszBtn = new Button();
    private final Button anulujBtn = new Button("Anuluj i wróć");

    private Consumer<String> onSavedCallback;

    public zarzadzajPacjentem(PacjentDaneResponse istniejacyPacjent) {
        this.trybEdycji = (istniejacyPacjent != null);
        this.edytowanyPesel = trybEdycji ? istniejacyPacjent.getPesel() : null;

        root.setPadding(new Insets(28, 48, 28, 48));
        root.setAlignment(Pos.TOP_CENTER);
        root.getStyleClass().add("farm-history-root");

        Label title = new Label(trybEdycji ? "Edycja danych pacjenta" : "Wprowadzanie nowego pacjenta");
        title.getStyleClass().add("farm-center-title");

        Label subtitle = new Label(trybEdycji
                ? "Zaktualizuj dane osobowe i kontaktowe wybranego pacjenta"
                : "Dodaj nowego pacjenta do bazy systemu E-Recepta");
        subtitle.getStyleClass().add("farm-rx-meta");

        plecBox.getItems().addAll("Kobieta", "Mężczyzna");
        plecBox.setPromptText("Wybierz płeć");
        plecBox.setMaxWidth(Double.MAX_VALUE);

        imieField.setPromptText("Np. Anna");
        nazwiskoField.setPromptText("Np. Kowalska");
        peselField.setPromptText("11 cyfr");
        wiekField.setPromptText("Np. 35");
        adresField.setPromptText("Ulica, nr domu, miasto");
        telefonField.setPromptText("9 cyfr");
        emailField.setPromptText("pacjent@przyklad.pl");
        alergieField.setPromptText("Opcjonalnie, oddzielone przecinkami (np. Penicylina, Aspiryna)");

        for (TextField tf : List.of(imieField, nazwiskoField, peselField, wiekField, adresField, telefonField, emailField, alergieField)) {
            tf.getStyleClass().add("farm-text-field");
            tf.setMaxWidth(Double.MAX_VALUE);
        }

        if (trybEdycji) {
            imieField.setText(nullSafe(istniejacyPacjent.getImie()));
            nazwiskoField.setText(nullSafe(istniejacyPacjent.getNazwisko()));
            peselField.setText(nullSafe(istniejacyPacjent.getPesel()));
            peselField.setDisable(true);
            wiekField.setText(istniejacyPacjent.getWiek() != null ? String.valueOf(istniejacyPacjent.getWiek()) : "");
            if (istniejacyPacjent.getPlec() != null) {
                plecBox.setValue(istniejacyPacjent.getPlec());
            }
            adresField.setText(nullSafe(istniejacyPacjent.getAdres()));
            telefonField.setText(istniejacyPacjent.getNumerTelefonu() != null
                    ? String.valueOf(istniejacyPacjent.getNumerTelefonu()) : "");
            emailField.setText(nullSafe(istniejacyPacjent.getEmail()));
            zapiszBtn.setText("Zapisz zmiany");
        } else {
            zapiszBtn.setText("Dodaj pacjenta");
        }

        VBox card = new VBox(16);
        card.getStyleClass().add("farm-card");
        card.setMaxWidth(820);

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
        grid.add(createFieldBox("PESEL (11 CYFR) *", peselField), 0, 1);
        grid.add(createFieldBox("PŁEĆ *", plecBox), 1, 1);
        grid.add(createFieldBox("WIEK *", wiekField), 0, 2);
        grid.add(createFieldBox("TELEFON (9 CYFR) *", telefonField), 1, 2);
        grid.add(createFieldBox("E-MAIL *", emailField), 0, 3);
        grid.add(createFieldBox("ADRES ZAMIESZKANIA *", adresField), 1, 3);

        if (!trybEdycji) {
            grid.add(createFieldBox("ALERGIE (OPCJONALNIE)", alergieField), 0, 4, 2, 1);
        }

        zapiszBtn.getStyleClass().add("farm-success-btn");
        anulujBtn.getStyleClass().add("farm-secondary-btn");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox actions = new HBox(12, anulujBtn, spacer, zapiszBtn);
        actions.setAlignment(Pos.CENTER);

        card.getChildren().addAll(grid, new Separator(), actions);

        VBox wrapper = new VBox(card);
        wrapper.setAlignment(Pos.TOP_CENTER);
        ScrollPane scroll = new ScrollPane(wrapper);
        scroll.getStyleClass().add("farm-scroll");
        scroll.setFitToWidth(true);
        VBox.setVgrow(scroll, Priority.ALWAYS);

        root.getChildren().addAll(title, subtitle, scroll);

        zapiszBtn.setOnAction(e -> zapisz());
    }

    private VBox createFieldBox(String labelText, Control control) {
        Label lbl = new Label(labelText);
        lbl.getStyleClass().add("farm-input-label");
        return new VBox(4, lbl, control);
    }

    private void zapisz() {
        Integer wiek;
        try {
            wiek = Integer.parseInt(wiekField.getText().trim());
        } catch (NumberFormatException ex) {
            showAlert(Alert.AlertType.WARNING, "Błąd walidacji", "Wiek musi być poprawną liczbą całkowitą.");
            return;
        }

        try {
            String wynikowyPesel;
            if (trybEdycji) {
                PacjentAktualizacjaRequest req = new PacjentAktualizacjaRequest(
                        imieField.getText(),
                        nazwiskoField.getText(),
                        wiek,
                        plecBox.getValue(),
                        telefonField.getText(),
                        emailField.getText(),
                        adresField.getText()
                );
                lekarzService.aktualizujDanePacjenta(edytowanyPesel, req);
                wynikowyPesel = edytowanyPesel;
                showAlert(Alert.AlertType.INFORMATION, "Zapisano", "Dane pacjenta zostały zaktualizowane.");
            } else {
                List<String> alergie = alergieField.getText() == null || alergieField.getText().isBlank()
                        ? List.of()
                        : Arrays.stream(alergieField.getText().split(","))
                        .map(String::trim)
                        .filter(s -> !s.isEmpty())
                        .toList();

                RejestracjaPacjentRequest req = new RejestracjaPacjentRequest(
                        imieField.getText(),
                        nazwiskoField.getText(),
                        peselField.getText(),
                        wiek,
                        plecBox.getValue(),
                        telefonField.getText(),
                        emailField.getText(),
                        adresField.getText(),
                        alergie
                );
                lekarzService.dodajPacjenta(req);
                wynikowyPesel = peselField.getText().trim();
                showAlert(Alert.AlertType.INFORMATION, "Dodano pacjenta",
                        "Nowy pacjent został dodany do bazy i załadowany do karty pacjenta.");
            }

            if (onSavedCallback != null) {
                onSavedCallback.accept(wynikowyPesel);
            }
        } catch (Exception ex) {
            showAlert(Alert.AlertType.ERROR, "Błąd zapisu", RejestracjaService.extractErrorMessage(ex));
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

    public void setOnSavedCallback(Consumer<String> onSavedCallback) {
        this.onSavedCallback = onSavedCallback;
    }

    public Button getAnulujBtn() { return anulujBtn; }
    public Parent getView() { return root; }
}
