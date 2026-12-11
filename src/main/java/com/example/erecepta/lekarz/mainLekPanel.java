package com.example.erecepta.lekarz;

import com.example.erecepta.backend.client.LekarzService;
import com.example.erecepta.backend.dto.response.ProsbaEReceptaResponse;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIcon;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIconView;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static com.example.erecepta.pacjent.nowaWizyta.setImage;

public class mainLekPanel {
    private String imie;
    private String nazwisko;
    private String pesel;

    private final FontAwesomeIconView profileIcon = new FontAwesomeIconView(FontAwesomeIcon.USER_CIRCLE);

    //Zmienne lewego panelu
    private final Button nowaRecepta = new Button("NOWA E-RECEPTA");
    private final Button historia = new Button("Historia Pacjentów");
    private final Button mojeRecepty = new Button("Moje Recepty");
    private final Button ustawienia = new Button("Ustawienia");
    private final Button pomoc = new Button("Pomoc");
    private final Button wyloguj = new Button("Wyloguj");

    //Zmienne środkowego panelu
    private Label title = new Label("Wystawianie E-Recepty");
    private Label karta = new Label("Karta Pacjenta");
    private Label imieINazwiskoPacjenta = new Label("");
    private Label plecLabel = new Label("Płeć: ");
    private Label plec = new Label("");
    private Label wiekLabel = new Label("Wiek: ");
    private Label wiek = new Label("");
    private Label PESELLabel = new Label("PESEL: ");
    private Label PESELPacjenta = new Label("");
    private Label adresLabel = new Label("Adres: ");
    private Label adresPacjenta = new Label("");
    private Label typReceptyLabel = new Label("Prośby pacjentów o e-receptę");
    private final VBox prosbyContainer = new VBox(10);
    private final Button odswiezProsbyBtn = new Button("Odśwież");
    private final LekarzService lekarzService = new LekarzService();
    private Button wczytajBtn = new Button("Wczytaj");
    private Button wypiszBtn = new Button("Wypisz Receptę");
    private Button dodajLekBtn = new Button("Dodaj Lek");
    private final TextField searchField = new TextField();
    private final TextField lekField = new TextField();

    private final VBox allergyList = new VBox(12);
    ScrollPane contentPane = new ScrollPane();
    List<String> MedList = new ArrayList<>();

    //Zmienne prawej kolumny
    BorderPane root = new BorderPane();
    private Label alergieTitle = new Label("ALERGIE PACJENTA:");
    private final Label historiaTitle = new Label("Najbliższe E-wizyty:");
    private final Button zobaczWszystko = new Button("Zobacz Wszystko");
    VBox nowyLek = new VBox(10);

    public mainLekPanel(String imie, String nazwisko, String pesel) {
        this.pesel = pesel;
        this.imie = imie;
        this.nazwisko = nazwisko;

        /*
           LEWA KOLUMNA - MENU
        */
        VBox leftPanel = new VBox(15);
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        HBox docLeftPanel = new HBox(10);
        docLeftPanel.setAlignment(Pos.CENTER_LEFT);
        profileIcon.setGlyphSize(60);
        Label doctorInfo = new Label("Lekarz: " + imie + " " + nazwisko + " \nPWZ: 1234567");
        docLeftPanel.getChildren().addAll(profileIcon, doctorInfo);

        VBox leftPanelButtons = new VBox(15);

        nowaRecepta.setMaxWidth(Double.MAX_VALUE);
        historia.setMaxWidth(Double.MAX_VALUE);
        mojeRecepty.setMaxWidth(Double.MAX_VALUE);
        ustawienia.setMaxWidth(Double.MAX_VALUE);
        pomoc.setMaxWidth(Double.MAX_VALUE);
        wyloguj.setMaxWidth(Double.MAX_VALUE);


        leftPanelButtons.getChildren().addAll(
                nowaRecepta,
                historia,
                mojeRecepty,
                ustawienia,
                pomoc
        );

        leftPanel.getChildren().addAll(
                docLeftPanel, new Separator(),
                leftPanelButtons, new Separator(),
                spacer,
                wyloguj
        );


        /*
           ŚRODKOWA KOLUMNA
           Podzielona jest na trzy panele
           1.Górny zawierający wyszukiwanie pacjenta
           2.Wypisujące dane pacjęnta
           3.Wyszukujący dany lek i dodanie go do recepty
        */
        VBox centerPanel = new VBox(10);

        HBox titleBox = new HBox(10);
        titleBox.setAlignment(Pos.CENTER);
        titleBox.getChildren().addAll(
                title
        );

        Image searchImage = new Image(
                Objects.requireNonNull(getClass().getResourceAsStream("/icons/search.png"))
        );

        ImageView searchIcon = new ImageView(searchImage);
        searchIcon.setFitWidth(20);
        searchIcon.setFitHeight(20);
        searchIcon.setPreserveRatio(true);

        ImageView searchIcon2 = new ImageView(searchImage);
        searchIcon2.setFitWidth(20);
        searchIcon2.setFitHeight(20);
        searchIcon2.setPreserveRatio(true);

        HBox searchBox1 = new HBox(8);
        searchField.setPromptText("Wyszukaj Pacjenta (PESEL):");
        searchBox1.getChildren().addAll(searchIcon, searchField);
        searchBox1.setAlignment(Pos.CENTER_LEFT);

        HBox.setHgrow(searchField, Priority.ALWAYS);
        searchField.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(searchBox1, Priority.ALWAYS);

        HBox topBox = new HBox(10);
        topBox.setAlignment(Pos.CENTER);
        topBox.getChildren().addAll(
                searchBox1,
                wczytajBtn
        );

        /* Dane pacjenta */
        VBox titleMiddle = new VBox(10);
        titleMiddle.setAlignment(Pos.CENTER);

        GridPane danePacjenta = new GridPane();
        danePacjenta.setVgap(15);
        ColumnConstraints col1 = new ColumnConstraints();
        col1.setHalignment(HPos.RIGHT);
        col1.setPercentWidth(30);
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setHalignment(HPos.LEFT);
        col2.setPercentWidth(20);
        ColumnConstraints col3 = new ColumnConstraints();
        col3.setHalignment(HPos.RIGHT);
        col3.setPercentWidth(20);
        ColumnConstraints col4 = new ColumnConstraints();
        col4.setHalignment(HPos.LEFT);
        col4.setHgrow(Priority.ALWAYS);
        col4.setFillWidth(true);

        danePacjenta.getColumnConstraints().addAll(col1, col2, col3, col4);
        danePacjenta.add(PESELLabel, 0, 1);
        danePacjenta.add(PESELPacjenta, 1, 1);
        danePacjenta.add(plecLabel, 2, 1);
        danePacjenta.add(plec, 3, 1);
        danePacjenta.add(wiekLabel, 0, 2);
        danePacjenta.add(wiek, 1, 2);
        danePacjenta.add(adresLabel, 2, 2);
        danePacjenta.add(adresPacjenta, 3, 2);

        HBox cardHeader = new HBox(12, karta);
        cardHeader.setAlignment(Pos.CENTER);

        titleMiddle.getChildren().addAll(
                cardHeader,
                imieINazwiskoPacjenta,
                danePacjenta
        );

        /*
            PANEL PROŚB PACJENTÓW O E-RECEPTĘ (ZAMIAST SZYBKIEGO DODAWANIA LEKÓW)
        */
        VBox botBox = new VBox(10);
        botBox.setAlignment(Pos.TOP_CENTER);
        VBox.setVgrow(botBox, Priority.ALWAYS);

        Region spacer1 = new Region();

        odswiezProsbyBtn.getStyleClass().add("farm-secondary-btn");
        odswiezProsbyBtn.setOnAction(e -> odswiezProsby());

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);
        HBox prosbyHeader = new HBox(10, typReceptyLabel, headerSpacer, odswiezProsbyBtn);
        prosbyHeader.setAlignment(Pos.CENTER_LEFT);

        prosbyContainer.setPadding(new Insets(4));
        ScrollPane lekiScrollPane = new ScrollPane(prosbyContainer);
        lekiScrollPane.setFitToWidth(true);
        lekiScrollPane.setPrefHeight(300);
        VBox.setVgrow(lekiScrollPane, Priority.ALWAYS);
        lekiScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        lekiScrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        botBox.getChildren().addAll(
                prosbyHeader, new Separator(),
                lekiScrollPane
        );

        odswiezProsby();

        centerPanel.getChildren().addAll(
                titleBox,
                topBox, new Separator(),
                titleMiddle, new Separator(),
                spacer1,
                botBox
        );


        /*
           PRAWA KOLUMNA - INFORMACJE
        */
        Image warningImage = new Image(
                getClass().getResourceAsStream("/icons/exclamation.png")
        );

        ImageView warningIcon = new ImageView(warningImage);
        warningIcon.setFitWidth(50);
        warningIcon.setFitHeight(50);
        warningIcon.setPreserveRatio(true);

        Label allergyTitle = new Label("Alergie");

        HBox titleBoxP = new HBox(10);
        titleBoxP.setAlignment(Pos.CENTER);
        titleBoxP.getChildren().addAll(warningIcon, allergyTitle);


        ScrollPane contentPane2 = new ScrollPane(allergyList);
        contentPane2.setFitToWidth(true);
        contentPane2.setMaxHeight(Double.MAX_VALUE);

        VBox historyBox = new VBox(12);
        historyBox.setAlignment(Pos.CENTER);
        historyBox.getChildren().addAll(historiaTitle, zobaczWszystko);
        zobaczWszystko.setMaxWidth(Double.MAX_VALUE);

        VBox emptyPane = new VBox(new Label());
        emptyPane.setAlignment(Pos.TOP_CENTER);

        contentPane.setFitToWidth(true);
        VBox.setVgrow(contentPane, Priority.ALWAYS);
        contentPane.setMaxHeight(Double.MAX_VALUE);
        contentPane.setContent(emptyPane);

        VBox allergySection = new VBox(12, titleBoxP, contentPane2);
        VBox.setVgrow(contentPane2, Priority.ALWAYS);
        allergySection.setMinHeight(0);
        contentPane2.setMinHeight(0);

        // Sekcja historii (60% wysokości panelu)
        VBox historySection = new VBox(20, new Separator(), historyBox, contentPane);
        historySection.setMinHeight(0);
        contentPane.setMinHeight(0);

        RowConstraints allergyRow = new RowConstraints();
        allergyRow.setPercentHeight(40);
        allergyRow.setVgrow(Priority.ALWAYS);
        allergyRow.setFillHeight(true);

        RowConstraints historyRow = new RowConstraints();
        historyRow.setPercentHeight(60);
        historyRow.setVgrow(Priority.ALWAYS);
        historyRow.setFillHeight(true);

        ColumnConstraints rightCol = new ColumnConstraints();
        rightCol.setPercentWidth(100);
        rightCol.setFillWidth(true);

        GridPane rightPanel = new GridPane();
        rightPanel.setVgap(20);
        rightPanel.getRowConstraints().addAll(allergyRow, historyRow);
        rightPanel.getColumnConstraints().add(rightCol);
        rightPanel.add(allergySection, 0, 0);
        rightPanel.add(historySection, 0, 1);


        /*
           BORDERPANE — UŁOŻENIE 3 PANELI
        */

        root.setLeft(leftPanel);
        root.setCenter(centerPanel);
        root.setRight(rightPanel);

        /*
           SCENA
        */
        root.getStyleClass().add("mainLekPanel-root");
        doctorInfo.getStyleClass().add("mainLekPanel-doctor-info");
        wyloguj.getStyleClass().add("mainLekPanel-logout-btn");
        leftPanel.getStyleClass().add("mainLekPanel-left-panel");
        leftPanelButtons.getStyleClass().add("mainLekPanel-left-btn-panel");
        searchBox1.getStyleClass().add("mainLekPanel-search-box");
        karta.getStyleClass().add("mainLekPanel-karta");
        imieINazwiskoPacjenta.getStyleClass().add("mainLekPanel-imie-nazwisko");
        botBox.getStyleClass().add("mainLekPanel-bottom-btn");
        warningIcon.getStyleClass().add("mainLekPanel-allergy-alert-icon");
        allergyTitle.getStyleClass().add("mainLekPanel-allergy-title");
        allergyList.getStyleClass().add("mainLekPanel-allergy-container");
        contentPane2.getStyleClass().add("mainLekPanel-main-panel-content");
        historiaTitle.getStyleClass().add("mainLekPanel-historia-title");
        zobaczWszystko.getStyleClass().add("mainLekPanel-zobacz-wszystko");
        contentPane.getStyleClass().add("mainLekPanel-main-panel-content");
        rightPanel.getStyleClass().add("mainLekPanel-right-panel");
        alergieTitle.getStyleClass().add("mainLekPanel-subtitle");
        titleMiddle.getStyleClass().add("mainLekPanel-title-middle");
        centerPanel.getStyleClass().add("mainLekPanel-center-panel");
        title.getStyleClass().add("mainLekPanel-center-title");
        wczytajBtn.getStyleClass().add("mainLekPanel-blue-btn");
        typReceptyLabel.getStyleClass().add("mainLekPanel-subtitle");
        danePacjenta.getStyleClass().add("mainLekPanel-dane-pacjenta");
        dodajLekBtn.getStyleClass().add("mainLekPanel-blue-btn");
        searchField.getStyleClass().add("mainLekPanel-search-field");
        lekField.getStyleClass().add("mainLekPanel-search-field2");
        lekiScrollPane.getStyleClass().add("mainLekPanel-lek-scrollpane");

        nowaRecepta.setOnAction(a -> {
            Alert alert = new Alert(Alert.AlertType.WARNING, "Nie wybrano pacjenta!");
            alert.showAndWait();
        });

        zobaczWszystko.setOnAction(a -> {
            Alert alert = new Alert(Alert.AlertType.WARNING, "Nie wybrano pacjenta!");
            alert.showAndWait();
        });

        dodajLekBtn.setOnAction(a -> {
            Alert alert = new Alert(Alert.AlertType.WARNING, "Nie wybrano pacjenta!");
            alert.showAndWait();
        });

        wypiszBtn.setOnAction(a -> {
            Alert alert = new Alert(Alert.AlertType.WARNING, "Nie wybrano pacjenta!");
            alert.showAndWait();
        });

        profileIcon.setOnMouseClicked(event -> {
            System.out.print(nazwisko);
            setImage(pesel, nazwisko);
        });
    }

    public void odswiezProsby() {
        prosbyContainer.getChildren().clear();
        try {
            List<ProsbaEReceptaResponse> prosby = lekarzService.getProsbyLekarzaByPesel(pesel);
            if (prosby.isEmpty()) {
                Label empty = new Label("Brak próśb pacjentów o e-receptę.");
                empty.getStyleClass().add("farm-rx-meta");
                prosbyContainer.getChildren().add(empty);
                return;
            }

            for (ProsbaEReceptaResponse p : prosby) {
                VBox card = new VBox(6);
                card.getStyleClass().add("farm-rx-item");

                String pacjentNazwa = (p.getImiePacjenta() != null ? p.getImiePacjenta() : "")
                        + " " + (p.getNazwiskoPacjenta() != null ? p.getNazwiskoPacjenta() : "");
                String peselPacjenta = p.getPeselPacjenta() != null ? p.getPeselPacjenta() : "";
                Label header = new Label(pacjentNazwa.trim() + "  •  PESEL: " + peselPacjenta);
                header.getStyleClass().add("farm-med-name");

                String norm = p.getStatus() != null ? p.getStatus().trim().toLowerCase() : "oczekujaca";
                Label badge = new Label(switch (norm) {
                    case "zrealizowana" -> "Zrealizowana";
                    case "odrzucona" -> "Odrzucona";
                    default -> "Oczekująca";
                });
                badge.getStyleClass().add("farm-badge");
                switch (norm) {
                    case "zrealizowana" -> badge.getStyleClass().add("farm-badge-zrealizowana");
                    case "odrzucona" -> badge.getStyleClass().add("farm-badge-anulowana");
                    default -> badge.getStyleClass().add("farm-badge-wystawiona");
                }

                Region sp = new Region();
                HBox.setHgrow(sp, Priority.ALWAYS);
                HBox topRow = new HBox(8, header, sp, badge);
                topRow.setAlignment(Pos.CENTER_LEFT);

                Label date = new Label("Zgłoszono: " + (p.getDataZgloszenia() != null ? p.getDataZgloszenia() : "-"));
                date.getStyleClass().add("farm-rx-meta");

                Label opis = new Label(p.getOpisObjawow() != null ? p.getOpisObjawow() : "");
                opis.getStyleClass().add("farm-med-info");
                opis.setWrapText(true);

                HBox actionsRow = new HBox(8);
                actionsRow.setAlignment(Pos.CENTER_RIGHT);
                Label hint = new Label("Kliknij, aby wczytać pacjenta po PESEL");
                hint.setStyle("-fx-font-size: 11px; -fx-text-fill: #2563EB;");
                Region actSp = new Region();
                HBox.setHgrow(actSp, Priority.ALWAYS);
                actionsRow.getChildren().addAll(hint, actSp);

                if ("oczekujaca".equals(norm)) {
                    Button doneBtn = new Button("Oznacz jako zrealizowaną");
                    doneBtn.getStyleClass().add("farm-secondary-btn");
                    doneBtn.setStyle("-fx-padding: 5 10 5 10; -fx-font-size: 12px;");
                    doneBtn.setOnAction(ev -> {
                        ev.consume();
                        try {
                            lekarzService.zmienStatusProsby(p.getIdProsby(), "zrealizowana");
                            odswiezProsby();
                        } catch (Exception ex) {
                            new Alert(Alert.AlertType.ERROR, "Nie udało się zmienić statusu prośby.").showAndWait();
                        }
                    });
                    actionsRow.getChildren().add(doneBtn);
                }

                card.getChildren().addAll(topRow, date, opis, actionsRow);
                card.setOnMouseClicked(ev -> {
                    if (!peselPacjenta.isBlank()) {
                        searchField.setText(peselPacjenta);
                        wczytajBtn.fire();
                    }
                });

                prosbyContainer.getChildren().add(card);
            }
        } catch (Exception ex) {
            Label err = new Label("Nie udało się pobrać próśb pacjentów.");
            err.getStyleClass().add("farm-rx-meta");
            prosbyContainer.getChildren().add(err);
        }
    }

    public Button getHistoryBtn() {return historia;}
    public Button getMojeReceptaBtn() { return mojeRecepty; }
    public Button getUstawieniaLek() { return ustawienia; }
    public Button getPomoc() { return pomoc; }
    public Button getZobaczWszystko() { return zobaczWszystko; }
    public Button getWyloguj() { return wyloguj; }
    public Button getWczytajBtn() { return wczytajBtn; }
    public Button getNowaRecepta() { return nowaRecepta; }

    public TextField getSearchField() { return searchField; }

    public Label getImieINazwiskoPacjenta() { return imieINazwiskoPacjenta;}
    public Label getPESELPacjenta() { return PESELPacjenta; }
    public Label getAdresPacjenta() { return adresPacjenta; }
    public Label getPlec() { return plec; }
    public Label getWiek() { return wiek; }

    public VBox getAllergyList() { return allergyList; }

    public Parent getView() { return root; }

    public Button getDodajLekBtn() { return dodajLekBtn; }
    public TextField getLekField() { return lekField; }

    public Button getWypiszBtn() { return wypiszBtn; }
    public ScrollPane getContentPane() { return contentPane; }
    public List<String> getMedList() { return MedList; }
    public VBox getNowyLek() { return nowyLek; }
}
