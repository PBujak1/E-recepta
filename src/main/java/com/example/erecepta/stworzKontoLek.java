package com.example.erecepta;

import com.example.erecepta.backend.client.RejestracjaService;
import com.example.erecepta.backend.dto.request.RejestracjaLekarzRequest;
import com.example.erecepta.backend.dto.response.SpecjalizacjaResponse;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Window;

import java.util.List;

public class stworzKontoLek {
    private final VBox root = new VBox(20);
    private final RejestracjaService rejestracjaService = new RejestracjaService();

    private final TextField imieField = new TextField();
    private final TextField nazwiskoField = new TextField();
    private final TextField pzwField = new TextField();
    private final TextField peselField = new TextField();
    private final TextField adresField = new TextField();
    private final TextField telefonField = new TextField();
    private final TextField emailField = new TextField();
    private final TextField wiekField = new TextField();
    private final ComboBox<String> plecBox = new ComboBox<>();
    private final ComboBox<SpecjalizacjaResponse> specjalizacjaBox = new ComboBox<>();
    private final TextField opisField = new TextField();

    private final Button wyjdz = new Button("Powrót do logowania");
    private final Button akceptuj = new Button("Zarejestruj konto lekarza");

    private Runnable onRegistrationSuccess;

    public stworzKontoLek() {
        root.setPadding(new Insets(24, 48, 24, 48));
        root.setAlignment(Pos.TOP_CENTER);
        root.getStyleClass().add("farm-history-root");

        Label title = new Label("Rejestracja konta lekarza");
        title.getStyleClass().add("farm-center-title");

        Label subtitle = new Label("Wprowadź dane lekarza oraz numer Prawa Wykonywania Zawodu (PWZ)");
        subtitle.getStyleClass().add("farm-rx-meta");

        imieField.setPromptText("Np. Marek");
        nazwiskoField.setPromptText("Np. Zieliński");
        pzwField.setPromptText("Numer PWZ (np. 100501)");
        peselField.setPromptText("11 cyfr");
        wiekField.setPromptText("Np. 40");
        plecBox.getItems().addAll("Kobieta", "Mężczyzna");
        plecBox.setPromptText("Wybierz płeć");
        plecBox.setMaxWidth(Double.MAX_VALUE);
        specjalizacjaBox.setPromptText("Wybierz specjalizację (opcjonalnie)");
        specjalizacjaBox.setMaxWidth(Double.MAX_VALUE);
        adresField.setPromptText("Adres gabinetu / zamieszkania");
        telefonField.setPromptText("9 cyfr");
        emailField.setPromptText("lekarz@klinika.pl");
        opisField.setPromptText("Krótki opis praktyki (opcjonalnie)");

        for (TextField tf : List.of(imieField, nazwiskoField, pzwField, peselField, wiekField, adresField, telefonField, emailField, opisField)) {
            tf.getStyleClass().add("farm-text-field");
            tf.setMaxWidth(Double.MAX_VALUE);
        }

        // Pobranie listy specjalizacji z serwera
        try {
            List<SpecjalizacjaResponse> specjalizacje = rejestracjaService.getSpecjalizacje();
            specjalizacjaBox.getItems().addAll(specjalizacje);
        } catch (Exception ignored) {
            // Jeśli lista specjalizacji nie jest dostępna, pole pozostaje opcjonalne
        }

        VBox card = new VBox(16);
        card.getStyleClass().add("farm-card");
        card.setMaxWidth(840);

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
        grid.add(createFieldBox("NUMER PWZ *", pzwField), 0, 1);
        grid.add(createFieldBox("PESEL (11 CYFR) *", peselField), 1, 1);
        grid.add(createFieldBox("WIEK *", wiekField), 0, 2);
        grid.add(createFieldBox("PŁEĆ *", plecBox), 1, 2);
        grid.add(createFieldBox("TELEFON (9 CYFR) *", telefonField), 0, 3);
        grid.add(createFieldBox("E-MAIL *", emailField), 1, 3);
        grid.add(createFieldBox("ADRES *", adresField), 0, 4);
        grid.add(createFieldBox("SPECJALIZACJA", specjalizacjaBox), 1, 4);
        grid.add(createFieldBox("OPIS (OPCJONALNIE)", opisField), 0, 5, 2, 1);

        akceptuj.getStyleClass().add("farm-success-btn");
        wyjdz.getStyleClass().add("farm-secondary-btn");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox actions = new HBox(12, wyjdz, spacer, akceptuj);
        actions.setAlignment(Pos.CENTER);
        actions.setPadding(new Insets(10, 0, 0, 0));

        card.getChildren().addAll(grid, new Separator(), actions);

        VBox wrapper = new VBox(card);
        wrapper.setAlignment(Pos.TOP_CENTER);
        ScrollPane scroll = new ScrollPane(wrapper);
        scroll.getStyleClass().add("farm-scroll");
        scroll.setFitToWidth(true);
        VBox.setVgrow(scroll, Priority.ALWAYS);

        root.getChildren().addAll(title, subtitle, scroll);

        akceptuj.setOnAction(e -> zarejestrujLekarza());
    }

    // Konstruktor kompatybilny wstecznie
    public stworzKontoLek(String imie, String nazwisko, String PZW, String PESEL,
                          String adres, String telefon, String email, String wiek, String plec) {
        this();
    }

    private VBox createFieldBox(String labelText, Control control) {
        Label lbl = new Label(labelText);
        lbl.getStyleClass().add("farm-input-label");
        return new VBox(4, lbl, control);
    }

    private void zarejestrujLekarza() {
        Integer nrPzw;
        try {
            nrPzw = Integer.parseInt(pzwField.getText().trim());
        } catch (NumberFormatException ex) {
            showAlert(Alert.AlertType.WARNING, "Błąd walidacji", "Numer PWZ musi być liczbą całkowitą.");
            return;
        }

        Integer wiek;
        try {
            wiek = Integer.parseInt(wiekField.getText().trim());
        } catch (NumberFormatException ex) {
            showAlert(Alert.AlertType.WARNING, "Błąd walidacji", "Wiek musi być liczbą całkowitą.");
            return;
        }

        RejestracjaLekarzRequest request = new RejestracjaLekarzRequest();
        request.setImie(imieField.getText());
        request.setNazwisko(nazwiskoField.getText());
        request.setNrPzw(nrPzw);
        request.setPesel(peselField.getText());
        request.setWiek(wiek);
        request.setPlec(plecBox.getValue());
        request.setAdres(adresField.getText());
        request.setNumerTelefonu(telefonField.getText());
        request.setEmail(emailField.getText());
        request.setOpis(opisField.getText());

        SpecjalizacjaResponse wybranaSpec = specjalizacjaBox.getValue();
        if (wybranaSpec != null) {
            request.setIdSpecjalizacji(wybranaSpec.getIdSpecjalizacji());
            request.setSpecjalizacja(wybranaSpec.getSpecjalizacja());
        }

        try {
            rejestracjaService.zarejestrujLekarza(request);
            showAlert(Alert.AlertType.INFORMATION, "Rejestracja zakończona",
                    "Konto lekarza zostało utworzone!\nMożesz się teraz zalogować za pomocą nazwiska i numeru PESEL.");
            if (onRegistrationSuccess != null) {
                onRegistrationSuccess.run();
            }
        } catch (Exception ex) {
            showAlert(Alert.AlertType.ERROR, "Błąd rejestracji", RejestracjaService.extractErrorMessage(ex));
        }
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        Window activeWindow = Window.getWindows().stream().filter(Window::isShowing).findFirst().orElse(null);
        if (activeWindow != null) {
            alert.initOwner(activeWindow);
        }
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public void setOnRegistrationSuccess(Runnable onRegistrationSuccess) {
        this.onRegistrationSuccess = onRegistrationSuccess;
    }

    public Button getWyjdzBtn() { return wyjdz; }
    public Parent getView() { return root; }
}
