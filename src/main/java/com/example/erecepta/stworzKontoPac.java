package com.example.erecepta;

import com.example.erecepta.backend.client.RejestracjaService;
import com.example.erecepta.backend.dto.request.RejestracjaPacjentRequest;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Window;

import java.time.LocalDate;
import java.time.Period;
import java.util.Arrays;
import java.util.List;

public class stworzKontoPac {
    private final VBox root = new VBox(20);
    private final RejestracjaService rejestracjaService = new RejestracjaService();

    public TextField textImie = new TextField();
    public TextField textNazwisko = new TextField();
    public TextField textPesel = new TextField();
    public DatePicker dateUrodzenia = new DatePicker();
    public TextField textWiek = new TextField();
    public ComboBox<String> plecBox = new ComboBox<>();
    public TextField textAdres = new TextField();
    public TextField textTelefon = new TextField();
    public TextField textEmail = new TextField();
    public TextField textAlergie = new TextField();

    private final Button buttonStworzKonto = new Button("Zarejestruj konto pacjenta");
    public final Button buttonWyloguj = new Button("Powrót do logowania");

    private Runnable onRegistrationSuccess;

    public stworzKontoPac() {
        root.setPadding(new Insets(24, 48, 24, 48));
        root.setAlignment(Pos.TOP_CENTER);
        root.getStyleClass().add("farm-history-root");

        Label labelTitle = new Label("Rejestracja konta pacjenta");
        labelTitle.getStyleClass().add("farm-center-title");

        Label subtitle = new Label("Wypełnij dane osobowe i kontaktowe, aby utworzyć konto w systemie E-Recepta");
        subtitle.getStyleClass().add("farm-rx-meta");

        // Konfiguracja pól
        textImie.setPromptText("Np. Jan");
        textNazwisko.setPromptText("Np. Kowalski");
        textPesel.setPromptText("11 cyfr");
        dateUrodzenia.setPromptText("Wybierz datę (opcjonalnie wyliczy wiek)");
        textWiek.setPromptText("Np. 32");
        plecBox.getItems().addAll("Kobieta", "Mężczyzna");
        plecBox.setPromptText("Wybierz płeć");
        plecBox.setMaxWidth(Double.MAX_VALUE);
        textAdres.setPromptText("Ulica, numer domu, miasto");
        textTelefon.setPromptText("9 cyfr (np. 600123456)");
        textEmail.setPromptText("pacjent@przyklad.pl");
        textAlergie.setPromptText("Opcjonalnie, oddzielone przecinkami (np. Penicylina, Pyłki)");

        for (TextField tf : List.of(textImie, textNazwisko, textPesel, textWiek, textAdres, textTelefon, textEmail, textAlergie)) {
            tf.getStyleClass().add("farm-text-field");
            tf.setMaxWidth(Double.MAX_VALUE);
        }
        dateUrodzenia.setMaxWidth(Double.MAX_VALUE);

        // Automatyczne wyliczanie wieku z daty urodzenia
        dateUrodzenia.valueProperty().addListener((obs, oldDate, newDate) -> {
            if (newDate != null && !newDate.isAfter(LocalDate.now())) {
                int age = Period.between(newDate, LocalDate.now()).getYears();
                textWiek.setText(String.valueOf(age));
            }
        });

        // Karta formularza
        VBox card = new VBox(16);
        card.getStyleClass().add("farm-card");
        card.setMaxWidth(820);

        Label daneHeader = new Label("Dane osobowe");
        daneHeader.getStyleClass().add("farm-section-title");

        GridPane daneGrid = new GridPane();
        daneGrid.setHgap(18);
        daneGrid.setVgap(10);
        ColumnConstraints c1 = new ColumnConstraints();
        c1.setPercentWidth(50);
        c1.setHgrow(Priority.ALWAYS);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setPercentWidth(50);
        c2.setHgrow(Priority.ALWAYS);
        daneGrid.getColumnConstraints().addAll(c1, c2);

        daneGrid.add(createFieldBox("IMIĘ *", textImie), 0, 0);
        daneGrid.add(createFieldBox("NAZWISKO *", textNazwisko), 1, 0);
        daneGrid.add(createFieldBox("PESEL (11 CYFR) *", textPesel), 0, 1);
        daneGrid.add(createFieldBox("PŁEĆ *", plecBox), 1, 1);
        daneGrid.add(createFieldBox("DATA URODZENIA (WYLICZA WIEK)", dateUrodzenia), 0, 2);
        daneGrid.add(createFieldBox("WIEK *", textWiek), 1, 2);
        daneGrid.add(createFieldBox("ADRES ZAMIESZKANIA *", textAdres), 0, 3, 2, 1);

        Label kontaktHeader = new Label("Kontakt i informacje medyczne");
        kontaktHeader.getStyleClass().add("farm-section-title");

        GridPane kontaktGrid = new GridPane();
        kontaktGrid.setHgap(18);
        kontaktGrid.setVgap(10);
        kontaktGrid.getColumnConstraints().addAll(c1, c2);

        kontaktGrid.add(createFieldBox("NUMER TELEFONU (9 CYFR) *", textTelefon), 0, 0);
        kontaktGrid.add(createFieldBox("ADRES E-MAIL *", textEmail), 1, 0);
        kontaktGrid.add(createFieldBox("ALERGIE (OPCJONALNIE)", textAlergie), 0, 1, 2, 1);

        buttonStworzKonto.getStyleClass().add("farm-success-btn");
        buttonWyloguj.getStyleClass().add("farm-secondary-btn");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox actions = new HBox(12, buttonWyloguj, spacer, buttonStworzKonto);
        actions.setAlignment(Pos.CENTER);
        actions.setPadding(new Insets(10, 0, 0, 0));

        card.getChildren().addAll(
                daneHeader, daneGrid,
                new Separator(),
                kontaktHeader, kontaktGrid,
                new Separator(),
                actions
        );

        ScrollPane scroll = new ScrollPane(card);
        scroll.getStyleClass().add("farm-scroll");
        scroll.setFitToWidth(true);
        VBox.setVgrow(scroll, Priority.ALWAYS);

        VBox centerWrapper = new VBox(card);
        centerWrapper.setAlignment(Pos.TOP_CENTER);
        scroll.setContent(centerWrapper);

        root.getChildren().addAll(labelTitle, subtitle, scroll);

        buttonStworzKonto.setOnAction(e -> zarejestrujPacjenta());
    }

    private VBox createFieldBox(String labelText, Control control) {
        Label lbl = new Label(labelText);
        lbl.getStyleClass().add("farm-input-label");
        return new VBox(4, lbl, control);
    }

    private void zarejestrujPacjenta() {
        Integer wiek;
        try {
            wiek = Integer.parseInt(textWiek.getText().trim());
        } catch (NumberFormatException ex) {
            showAlert(Alert.AlertType.WARNING, "Błąd walidacji", "Wiek musi być poprawną liczbą całkowitą.");
            return;
        }

        List<String> alergie = textAlergie.getText() == null || textAlergie.getText().isBlank()
                ? List.of()
                : Arrays.stream(textAlergie.getText().split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();

        RejestracjaPacjentRequest request = new RejestracjaPacjentRequest(
                textImie.getText(),
                textNazwisko.getText(),
                textPesel.getText(),
                wiek,
                plecBox.getValue(),
                textTelefon.getText(),
                textEmail.getText(),
                textAdres.getText(),
                alergie
        );

        try {
            rejestracjaService.zarejestrujPacjenta(request);
            showAlert(Alert.AlertType.INFORMATION, "Rejestracja zakończona",
                    "Konto pacjenta zostało utworzone!\nMożesz się teraz zalogować za pomocą nazwiska i numeru PESEL.");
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

    public String getImie() { return textImie.getText(); }
    public String getNazwisko() { return textNazwisko.getText(); }
    public String getPesel() { return textPesel.getText(); }
    public String getAdres() { return textAdres.getText(); }
    public String getTelefon() { return textTelefon.getText(); }
    public String getEmail() { return textEmail.getText(); }
    public Button getClearButton() { return buttonStworzKonto; }
    public Button getExitButton() { return buttonWyloguj; }
    public Parent getView() { return root; }
}
