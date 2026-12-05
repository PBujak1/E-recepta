package com.example.erecepta;

import com.example.erecepta.backend.client.RejestracjaService;
import com.example.erecepta.backend.dto.request.RejestracjaFarmaceutaRequest;
import com.example.erecepta.backend.dto.response.AptekaResponse;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Window;

import java.util.List;

public class stworzKontoFarm {
    private final VBox root = new VBox(20);
    private final RejestracjaService rejestracjaService = new RejestracjaService();

    private final TextField imieField = new TextField();
    private final TextField nazwiskoField = new TextField();
    private final TextField pzwField = new TextField();

    private final RadioButton istniejacaAptekaRadio = new RadioButton("Wybierz istniejącą aptekę");
    private final RadioButton nowaAptekaRadio = new RadioButton("Dodaj nową aptekę");
    private final ComboBox<AptekaResponse> aptekaBox = new ComboBox<>();
    private final TextField adresAptekiField = new TextField();
    private final TextField telefonAptekiField = new TextField();

    private final Button wyjdzBtn = new Button("Powrót do logowania");
    private final Button zarejestrujBtn = new Button("Zarejestruj konto farmaceuty");

    private Runnable onRegistrationSuccess;

    public stworzKontoFarm() {
        root.setPadding(new Insets(24, 48, 24, 48));
        root.setAlignment(Pos.TOP_CENTER);
        root.getStyleClass().add("farm-history-root");

        Label title = new Label("Rejestracja konta farmaceuty");
        title.getStyleClass().add("farm-center-title");

        Label subtitle = new Label("Utwórz konto farmaceuty i przypisz je do istniejącej lub nowej apteki");
        subtitle.getStyleClass().add("farm-rx-meta");

        imieField.setPromptText("Np. Anna");
        nazwiskoField.setPromptText("Np. Nowak");
        pzwField.setPromptText("Numer PWZ farmaceuty (np. 555002)");
        adresAptekiField.setPromptText("Np. ul. Mickiewicza 10, Kraków");
        telefonAptekiField.setPromptText("Np. 123456789");

        for (TextField tf : List.of(imieField, nazwiskoField, pzwField, adresAptekiField, telefonAptekiField)) {
            tf.getStyleClass().add("farm-text-field");
            tf.setMaxWidth(Double.MAX_VALUE);
        }

        aptekaBox.setPromptText("Wybierz aptekę z listy");
        aptekaBox.setMaxWidth(Double.MAX_VALUE);

        List<AptekaResponse> apteki = List.of();
        try {
            apteki = rejestracjaService.getApteki();
            aptekaBox.getItems().addAll(apteki);
            if (!apteki.isEmpty()) {
                aptekaBox.getSelectionModel().selectFirst();
            }
        } catch (Exception ignored) {
            // Jeśli nie pobrano aptek, domyślnie pozwól utworzyć nową
        }

        ToggleGroup aptekaGroup = new ToggleGroup();
        istniejacaAptekaRadio.setToggleGroup(aptekaGroup);
        nowaAptekaRadio.setToggleGroup(aptekaGroup);

        VBox istniejacaBox = createFieldBox("APTEKA Z LISTY *", aptekaBox);
        VBox nowaBox = new VBox(10,
                createFieldBox("ADRES NOWEJ APTEKI *", adresAptekiField),
                createFieldBox("TELEFON KONTAKTOWY APTEKI *", telefonAptekiField)
        );

        Runnable updateAptekaVisibility = () -> {
            boolean useExisting = istniejacaAptekaRadio.isSelected();
            istniejacaBox.setDisable(!useExisting);
            nowaBox.setDisable(useExisting);
        };

        if (apteki.isEmpty()) {
            nowaAptekaRadio.setSelected(true);
            istniejacaAptekaRadio.setDisable(true);
        } else {
            istniejacaAptekaRadio.setSelected(true);
        }
        updateAptekaVisibility.run();

        istniejacaAptekaRadio.setOnAction(e -> updateAptekaVisibility.run());
        nowaAptekaRadio.setOnAction(e -> updateAptekaVisibility.run());

        VBox card = new VBox(16);
        card.getStyleClass().add("farm-card");
        card.setMaxWidth(760);

        Label daneTitle = new Label("Dane farmaceuty");
        daneTitle.getStyleClass().add("farm-section-title");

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

        daneGrid.add(createFieldBox("IMIĘ *", imieField), 0, 0);
        daneGrid.add(createFieldBox("NAZWISKO *", nazwiskoField), 1, 0);
        daneGrid.add(createFieldBox("NUMER PWZ *", pzwField), 0, 1, 2, 1);

        Label aptekaTitle = new Label("Przypisanie do apteki");
        aptekaTitle.getStyleClass().add("farm-section-title");

        HBox radioRow = new HBox(24, istniejacaAptekaRadio, nowaAptekaRadio);
        radioRow.setAlignment(Pos.CENTER_LEFT);

        zarejestrujBtn.getStyleClass().add("farm-success-btn");
        wyjdzBtn.getStyleClass().add("farm-secondary-btn");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox actions = new HBox(12, wyjdzBtn, spacer, zarejestrujBtn);
        actions.setAlignment(Pos.CENTER);
        actions.setPadding(new Insets(10, 0, 0, 0));

        card.getChildren().addAll(
                daneTitle, daneGrid,
                new Separator(),
                aptekaTitle, radioRow, istniejacaBox, nowaBox,
                new Separator(),
                actions
        );

        VBox wrapper = new VBox(card);
        wrapper.setAlignment(Pos.TOP_CENTER);
        ScrollPane scroll = new ScrollPane(wrapper);
        scroll.getStyleClass().add("farm-scroll");
        scroll.setFitToWidth(true);
        VBox.setVgrow(scroll, Priority.ALWAYS);

        root.getChildren().addAll(title, subtitle, scroll);

        zarejestrujBtn.setOnAction(e -> zarejestrujFarmaceute());
    }

    private VBox createFieldBox(String labelText, Control control) {
        Label lbl = new Label(labelText);
        lbl.getStyleClass().add("farm-input-label");
        return new VBox(4, lbl, control);
    }

    private void zarejestrujFarmaceute() {
        Integer nrPzw;
        try {
            nrPzw = Integer.parseInt(pzwField.getText().trim());
        } catch (NumberFormatException ex) {
            showAlert(Alert.AlertType.WARNING, "Błąd walidacji", "Numer PWZ musi być liczbą całkowitą.");
            return;
        }

        RejestracjaFarmaceutaRequest request = new RejestracjaFarmaceutaRequest();
        request.setImie(imieField.getText());
        request.setNazwisko(nazwiskoField.getText());
        request.setNrPzw(nrPzw);

        if (istniejacaAptekaRadio.isSelected()) {
            AptekaResponse wybrana = aptekaBox.getValue();
            if (wybrana == null) {
                showAlert(Alert.AlertType.WARNING, "Brak apteki", "Wybierz aptekę z listy lub dodaj nową.");
                return;
            }
            request.setIdApteki(wybrana.getIdApteki());
        } else {
            request.setAdresApteki(adresAptekiField.getText());
            request.setTelefonApteki(telefonAptekiField.getText());
        }

        try {
            rejestracjaService.zarejestrujFarmaceute(request);
            showAlert(Alert.AlertType.INFORMATION, "Rejestracja zakończona",
                    "Konto farmaceuty zostało utworzone!\nMożesz się teraz zalogować za pomocą nazwiska i numeru PWZ.");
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

    public Button getWyjdzBtn() { return wyjdzBtn; }
    public Parent getView() { return root; }
}
