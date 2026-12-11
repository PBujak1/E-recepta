package com.example.erecepta.pacjent;

import com.example.erecepta.backend.client.PacjentController;
import com.example.erecepta.backend.client.RejestracjaService;
import com.example.erecepta.backend.client.ServerConnection;
import com.example.erecepta.backend.dto.response.LekarzResponse;
import javafx.animation.PauseTransition;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Side;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.util.Duration;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Function;

public class nowaWizyta {

    private final BorderPane root = new BorderPane();
    private final String PESEL;
    private final String imie;
    private final PacjentController pacjentController = new PacjentController();

    private final TextField searchDoctorField = new TextField();
    private final ListView<LekarzResponse> doctorListView = new ListView<>();
    private final ObservableList<LekarzResponse> doctorItems = FXCollections.observableArrayList();
    private List<LekarzResponse> wszyscyLekarze = new ArrayList<>();
    private LekarzResponse wybranyLekarz = null;

    private final Label doctorNameLabel = new Label("Nie wybrano lekarza");
    private final Label doctorSpecLabel = new Label("-");
    private final Label doctorMetaLabel = new Label("Wybierz lekarza z listy powyżej.");
    private final Label doctorOpisLabel = new Label("");

    private final TextArea opisObjawowArea = new TextArea();
    private final Button wyslijBtn = new Button("Wyślij prośbę o e-receptę");
    private final Button exitButton = new Button("Powrót do panelu pacjenta");

    public nowaWizyta(String PESEL, String imie) throws IOException {
        this.PESEL = PESEL;
        this.imie = imie;

        root.getStyleClass().add("farm-history-root");

        // Nagłówek
        Label titleLabel = new Label("Prośba o e-receptę ");
        titleLabel.getStyleClass().add("farm-center-title");

        VBox topBox = new VBox(6, titleLabel);
        topBox.setPadding(new Insets(0, 0, 16, 0));

        // LEWA KARTA: Wyszukiwanie i wybór lekarza
        Label leftTitle = new Label("1. Wybierz lekarza");
        leftTitle.getStyleClass().add("farm-section-title");

        searchDoctorField.setPromptText("Szukaj po imieniu, nazwisku lub specjalizacji...");
        searchDoctorField.getStyleClass().add("farm-text-field");

        doctorListView.setItems(doctorItems);
        doctorListView.setPlaceholder(new Label("Brak lekarzy spełniających kryteria."));
        doctorListView.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #E2E8F0; -fx-border-radius: 8; -fx-background-radius: 8;");
        doctorListView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(LekarzResponse l, boolean empty) {
                super.updateItem(l, empty);
                if (empty || l == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    VBox cell = new VBox(2);
                    cell.setPadding(new Insets(4, 6, 4, 6));
                    Label name = new Label("lek. " + safe(l.getImie()) + " " + safe(l.getNazwisko()));
                    name.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #0F172A;");
                    String spec = l.getSpecjalizacja() != null && !l.getSpecjalizacja().isBlank()
                            ? l.getSpecjalizacja() : "Lekarz";
                    String pzw = l.getNrPzw() != null ? "  •  PWZ: " + l.getNrPzw() : "";
                    Label meta = new Label(spec + pzw);
                    meta.setStyle("-fx-font-size: 12px; -fx-text-fill: #475569;");
                    cell.getChildren().addAll(name, meta);
                    setGraphic(cell);
                    setText(null);
                }
            }
        });
        VBox.setVgrow(doctorListView, Priority.ALWAYS);

        // Karta wybranego lekarza
        doctorNameLabel.getStyleClass().add("farm-med-name");
        doctorSpecLabel.getStyleClass().addAll("farm-badge", "farm-badge-wystawiona");
        doctorMetaLabel.getStyleClass().add("farm-med-info");
        doctorMetaLabel.setWrapText(true);
        doctorOpisLabel.getStyleClass().add("farm-rx-meta");
        doctorOpisLabel.setWrapText(true);

        HBox docHeader = new HBox(10, doctorNameLabel, doctorSpecLabel);
        docHeader.setAlignment(Pos.CENTER_LEFT);

        VBox selectedDoctorBox = new VBox(6, docHeader, doctorMetaLabel, doctorOpisLabel);
        selectedDoctorBox.getStyleClass().add("farm-med-row");

        VBox leftCard = new VBox(12, leftTitle, searchDoctorField, doctorListView, selectedDoctorBox);
        leftCard.getStyleClass().add("farm-card");
        leftCard.setPrefWidth(460);
        HBox.setHgrow(leftCard, Priority.ALWAYS);

        // PRAWA KARTA: Opis objawów + wysłanie + historia próśb
        Label rightTitle = new Label("2. Opisz co Ci się dzieje");
        rightTitle.getStyleClass().add("farm-section-title");

        Label opisHint = new Label("Opisz objawy, czas ich trwania oraz nazwę potrzebnego leku (jeśli dotyczy):");
        opisHint.getStyleClass().add("farm-input-label");

        opisObjawowArea.setPromptText("Np. Od 3 dni mam silny kaszel i gorączkę 38.5°C. Proszę o przedłużenie leku...");
        opisObjawowArea.setWrapText(true);
        opisObjawowArea.setPrefRowCount(8);
        VBox.setVgrow(opisObjawowArea, Priority.ALWAYS);
        opisObjawowArea.setStyle(
                "-fx-background-color: #F8FAFC; -fx-border-color: #CBD5E1; -fx-border-width: 1.5; "
                + "-fx-border-radius: 8; -fx-background-radius: 8; -fx-font-size: 14px; -fx-text-fill: #0F172A;"
        );

        wyslijBtn.getStyleClass().add("farm-success-btn");
        wyslijBtn.setMaxWidth(Double.MAX_VALUE);

        VBox rightCard = new VBox(14, rightTitle, opisHint, opisObjawowArea, wyslijBtn);
        rightCard.getStyleClass().add("farm-card");
        rightCard.setPrefWidth(520);
        HBox.setHgrow(rightCard, Priority.ALWAYS);

        HBox centerBox = new HBox(16, leftCard, rightCard);
        VBox.setVgrow(centerBox, Priority.ALWAYS);

        // Dolny pasek
        exitButton.getStyleClass().add("farm-secondary-btn");
        HBox bottomBox = new HBox(exitButton);
        bottomBox.setAlignment(Pos.CENTER_RIGHT);
        bottomBox.setPadding(new Insets(16, 0, 0, 0));

        root.setTop(topBox);
        root.setCenter(centerBox);
        root.setBottom(bottomBox);

        // Zdarzenia
        searchDoctorField.textProperty().addListener((obs, o, n) -> filtrujLekarzy());

        doctorListView.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            wybranyLekarz = newSel;
            aktualizujPodgladLekarza(newSel);
        });

        wyslijBtn.setOnAction(e -> wyslijProsbe());

        zaladujLekarzy();
    }

    private void zaladujLekarzy() {
        try {
            wszyscyLekarze = pacjentController.getWszyscyLekarze();
            filtrujLekarzy();
            if (!doctorItems.isEmpty()) {
                doctorListView.getSelectionModel().selectFirst();
            }
        } catch (Exception ex) {
            showAlert(Alert.AlertType.ERROR, "Błąd ładowania lekarzy", RejestracjaService.extractErrorMessage(ex));
        }
    }

    private void filtrujLekarzy() {
        String q = searchDoctorField.getText() != null ? searchDoctorField.getText().trim().toLowerCase() : "";
        List<LekarzResponse> filtered = wszyscyLekarze.stream()
                .filter(l -> q.isEmpty()
                        || safe(l.getImie()).toLowerCase().contains(q)
                        || safe(l.getNazwisko()).toLowerCase().contains(q)
                        || safe(l.getSpecjalizacja()).toLowerCase().contains(q))
                .toList();
        doctorItems.setAll(filtered);
    }

    private void aktualizujPodgladLekarza(LekarzResponse l) {
        if (l == null) {
            doctorNameLabel.setText("Nie wybrano lekarza");
            doctorSpecLabel.setText("-");
            doctorMetaLabel.setText("Wybierz lekarza z listy powyżej.");
            doctorOpisLabel.setText("");
            return;
        }
        doctorNameLabel.setText("lek. " + safe(l.getImie()) + " " + safe(l.getNazwisko()));
        doctorSpecLabel.setText(l.getSpecjalizacja() != null && !l.getSpecjalizacja().isBlank()
                ? l.getSpecjalizacja() : "Lekarz");
        String pzw = l.getNrPzw() != null ? "PWZ: " + l.getNrPzw() : "PWZ: -";
        String email = l.getEmail() != null && !l.getEmail().isBlank() ? "  •  " + l.getEmail() : "";
        String tel = l.getNumerTelefonu() != null && !l.getNumerTelefonu().isBlank() ? "  •  tel. " + l.getNumerTelefonu() : "";
        doctorMetaLabel.setText(pzw + email + tel);
        doctorOpisLabel.setText(l.getOpis() != null && !l.getOpis().isBlank() ? l.getOpis() : "");
    }

    private void wyslijProsbe() {
        if (wybranyLekarz == null || wybranyLekarz.getIdLekarza() == null) {
            showAlert(Alert.AlertType.WARNING, "Brak lekarza", "Wybierz lekarza z listy po lewej stronie.");
            return;
        }
        String opis = opisObjawowArea.getText() != null ? opisObjawowArea.getText().trim() : "";
        if (opis.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Brak opisu", "Napisz, co Ci się dzieje i jakiego leku potrzebujesz.");
            return;
        }

        try {
            pacjentController.wyslijProsbeORecepte(PESEL, wybranyLekarz.getIdLekarza(), opis);
            opisObjawowArea.clear();
            showAlert(Alert.AlertType.INFORMATION, "Wysłano prośbę",
                    "Twoja prośba o e-receptę została wysłana do lek. "
                            + safe(wybranyLekarz.getImie()) + " " + safe(wybranyLekarz.getNazwisko()) + ".");
        } catch (Exception ex) {
            showAlert(Alert.AlertType.ERROR, "Błąd wysyłania", RejestracjaService.extractErrorMessage(ex));
        }
    }

    private String safe(String s) {
        return s != null && !s.isBlank() ? s : "-";
    }

    private void showAlert(Alert.AlertType type, String title, String msg) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        if (root.getScene() != null) {
            alert.initOwner(root.getScene().getWindow());
        }
        alert.showAndWait();
    }

    public static void suggestions(TextField searchField, Function<String, List<String>> dbSearch) {
        ContextMenu menu = new ContextMenu();
        PauseTransition debounce = new PauseTransition(Duration.millis(250));
        AtomicLong requestId = new AtomicLong();
        AtomicBoolean ignoreChange = new AtomicBoolean(false);

        searchField.textProperty().addListener((obs, oldText, newText) -> {
            if (ignoreChange.get()) return;

            String query = newText == null ? "" : newText.trim();
            if (query.length() < 2) {
                debounce.stop();
                menu.hide();
                return;
            }

            debounce.setOnFinished(e -> {
                long id = requestId.incrementAndGet();

                Task<List<String>> task = new Task<>() {
                    @Override
                    protected List<String> call() {
                        return dbSearch.apply(query);
                    }
                };

                task.setOnSucceeded(ev -> {
                    if (id != requestId.get()) return;
                    List<String> results = task.getValue();

                    if (results.isEmpty() || !searchField.isFocused()) {
                        menu.hide();
                        return;
                    }

                    menu.getItems().clear();
                    for (String match : results) {
                        MenuItem item = new MenuItem(match);
                        item.setOnAction(a -> {
                            ignoreChange.set(true);
                            searchField.setText(match);
                            searchField.positionCaret(match.length());
                            ignoreChange.set(false);
                            menu.hide();
                        });
                        menu.getItems().add(item);
                    }
                    if (!menu.isShowing()) {
                        menu.show(searchField, Side.BOTTOM, 0, 0);
                    }
                });
                task.setOnFailed(ev -> menu.hide());

                Thread t = new Thread(task);
                t.setDaemon(true);
                t.start();
            });

            debounce.playFromStart();
        });
    }

    public static void setImage(String naziwsko, String pesel) {
        ServerConnection serverConnection = new ServerConnection(naziwsko, pesel);
        FileChooser chooser = new FileChooser();
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Obrazy", "*.png", "*.jpg", "*.jpeg")
        );

        File selectedFile = chooser.showOpenDialog(null);
        if (selectedFile != null) {
            try {
                serverConnection.setImage("imageSetter", selectedFile, 11);
                new Alert(Alert.AlertType.INFORMATION, "Plik został wysłany").showAndWait();
            } catch (IOException e) {
                new Alert(Alert.AlertType.ERROR, "Nie udało się wysłać pliku").showAndWait();
            }
        }
    }

    public Button getWyjdzButton() {
        return exitButton;
    }

    public Parent getView() {
        return root;
    }
}
