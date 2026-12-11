package com.example.erecepta.pacjent;

import com.example.erecepta.backend.client.PacjentController;
import com.example.erecepta.backend.dto.response.PacjentLekarzResponse;
import com.example.erecepta.backend.dto.response.ReceptaFarmaceutaResponse;
import com.example.erecepta.backend.dto.response.WizytaPacjentaResponse;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIcon;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIconView;
import javafx.geometry.HPos;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static com.example.erecepta.pacjent.nowaWizyta.setImage;

public class mainPacPanel {

    HBox root = new HBox(1);
    String nazwisko;
    String imie;
    String pesel;
    String nazwa;

    private final FontAwesomeIconView profileIcon = new FontAwesomeIconView(FontAwesomeIcon.USER_CIRCLE);
    private final FontAwesomeIconView belloIcon = new FontAwesomeIconView(FontAwesomeIcon.BELL);

    //Guziki z panelem z guziczkami
    private final Button wizyta = new Button("Prośba o E-receptę");
    private final Button historia = new Button("Historia wizyt");
    private final Button nadchodzaceWizyty = new Button("Nadchodzace wizyty");
    private final Button dawkowanie = new Button("Moje Recepty i Dawkowanie");
    private final Button mojeDane = new Button("Moje dane i alergie");

    private final Button wyloguj = new Button("Wyloguj") ;

    public mainPacPanel(String imie, String nazwisko, String pesel) throws Exception {
        this.imie = imie; //imie
        this.pesel = pesel; //PESEL
        this.nazwisko = nazwisko; //nazwisko

        nazwa = imie + " " + nazwisko;

        VBox boczek = new VBox();
        HBox.setHgrow(boczek, Priority.ALWAYS);

        PacjentController danePacjenta = new PacjentController();
        List<WizytaPacjentaResponse> wizyty = danePacjenta.getWizytyPacjenta(pesel);
        String[] daty = new String[wizyty.size()];

        for (int i = 0; i < wizyty.size(); i++) {
            daty[i] = wizyty.get(i).getDataWizyty().substring(0, 4);
        }

        List<PacjentLekarzResponse> lekarze = danePacjenta.getLekarzePacjenta(pesel);

        List<ReceptaFarmaceutaResponse> recepty;
        try {
            recepty = danePacjenta.getPelneReceptyPacjenta(pesel);
        } catch (Exception ex) {
            recepty = List.of();
        }

        LocalDate dzisiaj = LocalDate.now();
        List<ReceptaFarmaceutaResponse> aktywneRecepty = recepty.stream()
                .filter(rx -> !rx.isWygasla())
                .filter(rx -> "wystawiona".equalsIgnoreCase(rx.getStatus())
                        || "czesciowo".equalsIgnoreCase(rx.getStatus()))
                .sorted(Comparator.comparing(
                        (ReceptaFarmaceutaResponse rx) -> rx.getIdRecepty() != null ? rx.getIdRecepty() : 0
                ).reversed())
                .toList();

        List<String> ostrzezenia = new ArrayList<>();
        aktywneRecepty.stream()
                .filter(rx -> rx.getDataWaznosci() != null && !rx.getDataWaznosci().isBlank())
                .map(rx -> {
                    try {
                        LocalDate waznaDo = LocalDate.parse(rx.getDataWaznosci().trim());
                        long dni = ChronoUnit.DAYS.between(dzisiaj, waznaDo);
                        return new Object[]{rx, dni};
                    } catch (Exception e) {
                        return null;
                    }
                })
                .filter(pair -> pair != null && (long) pair[1] >= 0 && (long) pair[1] <= 7)
                .sorted(Comparator.comparingLong(pair -> (long) pair[1]))
                .forEach(pair -> {
                    ReceptaFarmaceutaResponse rx = (ReceptaFarmaceutaResponse) pair[0];
                    long dni = (long) pair[1];
                    String nr = rx.getIdRecepty() != null ? "#" + rx.getIdRecepty() : "";
                    if (dni == 0) {
                        ostrzezenia.add("Recepta " + nr + " wygasa dzisiaj!");
                    } else if (dni == 1) {
                        ostrzezenia.add("Recepta " + nr + " kończy się jutro!");
                    } else {
                        ostrzezenia.add("Recepta " + nr + " kończy się za " + dni + " dni!");
                    }
                });

        /*
        Panel górny który zawiera ikonki, powiadomienia oraz nazwę profilu użytkownika
         */
        Region spacer = new Region();
        HBox nameBox = new HBox(20);
        HBox.setHgrow(spacer, Priority.ALWAYS);

        if (!ostrzezenia.isEmpty() || !aktywneRecepty.isEmpty()) {
            Label imieNazwisko = new Label(nazwa);

            nameBox.setAlignment(Pos.CENTER_LEFT);

            nameBox.getChildren().addAll(
                    profileIcon,
                    imieNazwisko,
                    spacer,
                    belloIcon
            );
        } else {
            Image notificationImage = new Image(
                    getClass().getResourceAsStream("/icons/notification-bell.png")
            );

            ImageView notificationIcon = new ImageView(notificationImage);
            notificationIcon.setFitWidth(50);
            notificationIcon.setFitHeight(50);
            notificationIcon.setPreserveRatio(true);

            Label imieNazwisko = new Label(nazwa);

            nameBox.setAlignment(Pos.CENTER_LEFT);

            nameBox.getChildren().addAll(
                    profileIcon,
                    imieNazwisko,
                    spacer,
                    notificationIcon
            );
        }

        /*
        Kolejny panel górny który zawiera powiadomienia oraz przycisk do wypisywania e-recepty
         */
        VBox warningsBox = new VBox(10);

        if (ostrzezenia.isEmpty()) {
            Label brakOstrzezen = new Label("Brak recept bliskich wygaśnięcia");
            brakOstrzezen.setStyle("-fx-text-fill: #CBD5E1; -fx-font-size: 13px;");
            warningsBox.getChildren().add(brakOstrzezen);
        } else {
            for (String tekst : ostrzezenia) {
                HBox warningBox = new HBox(10);
                warningBox.setAlignment(Pos.CENTER_LEFT);
                warningBox.getStyleClass().add("mainPacPanel-warningBox");

                FontAwesomeIconView warningIcon = new FontAwesomeIconView(FontAwesomeIcon.WARNING);
                warningIcon.getStyleClass().add("mainPacPanel-warningIcon");
                warningIcon.setFill(Color.ORANGE);

                Label warningText = new Label(tekst);
                warningText.setWrapText(true);
                warningBox.getChildren().addAll(warningIcon, warningText);
                warningsBox.getChildren().add(warningBox);
            }
        }

        // Lista aktywnych / nowych e-recept pacjenta
        VBox nowaReceptaBox = new VBox(10);
        VBox.setVgrow(nowaReceptaBox, Priority.ALWAYS);

        if (aktywneRecepty.isEmpty()) {
            Label brakRecept = new Label("Brak aktywnych e-recept do realizacji");
            brakRecept.setStyle("-fx-text-fill: #CBD5E1; -fx-font-size: 13px;");
            nowaReceptaBox.getChildren().add(brakRecept);
        } else {
            for (ReceptaFarmaceutaResponse rx : aktywneRecepty) {
                HBox nowaReceptaView = new HBox(10);
                nowaReceptaView.setMaxWidth(Double.MAX_VALUE);
                HBox.setHgrow(nowaReceptaView, Priority.ALWAYS);
                nowaReceptaView.setAlignment(Pos.CENTER_LEFT);
                nowaReceptaView.getStyleClass().add("mainPacPanel-nowaReceptaBox");
                Image newDocumentImage = new Image(
                        getClass().getResourceAsStream("/icons/new-document.png")
                );

                ImageView newDocumentIcon = new ImageView(newDocumentImage);
                newDocumentIcon.setFitWidth(15);
                newDocumentIcon.setFitHeight(15);
                newDocumentIcon.setPreserveRatio(true);

                String nr = rx.getIdRecepty() != null ? "#" + rx.getIdRecepty() : "";
                String kod = (rx.getKodDostepu() != null && !rx.getKodDostepu().isBlank())
                        ? " (kod: " + rx.getKodDostepu() + ")"
                        : "";
                String prefix = "czesciowo".equalsIgnoreCase(rx.getStatus())
                        ? "Częściowo zrealizowana e-recepta "
                        : "Aktywna e-recepta ";
                Label notifText = new Label(prefix + nr + kod);
                notifText.setWrapText(true);

                nowaReceptaView.getChildren().addAll(newDocumentIcon, notifText);
                nowaReceptaBox.getChildren().add(nowaReceptaView);
            }
        }

        VBox receptyBox = new VBox(20);
        receptyBox.setAlignment(Pos.TOP_CENTER);
        VBox.setVgrow(receptyBox, Priority.ALWAYS);

        receptyBox.getChildren().addAll(
                warningsBox,new Separator(),
                nowaReceptaBox
        );

        ScrollPane receptyScrollPane = new ScrollPane(receptyBox);
        VBox.setVgrow(receptyScrollPane, Priority.ALWAYS);
        receptyScrollPane.setFitToWidth(true);
        receptyScrollPane.setFitToHeight(true);

        /*
            Dodanie wykresu do środkowego panelu
         */
        VBox mainButtonBox = new VBox(10);
        VBox.setVgrow(mainButtonBox, Priority.ALWAYS);
        HBox charts = new HBox(10);
        VBox.setVgrow(charts, Priority.ALWAYS);
        Region spacer2 = new Region();
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Ilość wizyt");
        xAxis.setLabel("Rok");
        BarChart barChart = new BarChart(xAxis, yAxis);
        HBox.setHgrow(barChart, Priority.ALWAYS);
        VBox.setVgrow(barChart, Priority.ALWAYS);
        XYChart.Series dataSeries = new XYChart.Series();

        for(int i = 0; i < daty.length; i++) {
            int BarCounter = 0;
            for(int j = 0; j < daty.length; j++) {
                if (daty[i].equals(daty[j])) {
                    BarCounter++;
                }
            }
            dataSeries.getData().add(new XYChart.Data<>(daty[i], BarCounter));
        }

        barChart.getData().add(dataSeries);
        barChart.setLegendVisible(false);

        PieChart pieChart = new PieChart();
        for (int i = 0; i < lekarze.size(); i++) {
            int PieCounter = 1;
            for (int j = i +1; j < lekarze.size(); j++) {
                if (lekarze.get(i).equals(lekarze.get(j))) {
                    PieCounter++;
                    lekarze.remove(j);
                }
            }

            PieChart.Data slice = new PieChart.Data(lekarze.get(i).getNazwaLekarza(), PieCounter);

            pieChart.getData().add(slice);
        }
        pieChart.setLegendVisible(false);

        mainButtonBox.setAlignment(Pos.TOP_CENTER);
        VBox.setVgrow(mainButtonBox, Priority.ALWAYS);
        charts.getChildren().addAll(
                barChart,
                pieChart
        );

        /*
            Dodanie ikonek do głównych 4 przycisków
         */
        Image calendarImage = new Image(
                getClass().getResourceAsStream("/icons/calendar.png")
        );

        ImageView calendarIcon = new ImageView(calendarImage);
        calendarIcon.setFitWidth(40);
        calendarIcon.setFitHeight(40);
        calendarIcon.setPreserveRatio(true);

        Image scheduleImage = new Image(
                getClass().getResourceAsStream("/icons/schedule.png")
        );

        ImageView scheduleIcon = new ImageView(scheduleImage);
        scheduleIcon.setFitWidth(40);
        scheduleIcon.setFitHeight(40);
        scheduleIcon.setPreserveRatio(true);

        Image medicineImage = new Image(
                getClass().getResourceAsStream("/icons/medicine.png")
        );

        ImageView medicineIcon = new ImageView(medicineImage);
        medicineIcon.setFitWidth(40);
        medicineIcon.setFitHeight(40);
        medicineIcon.setPreserveRatio(true);

        Image historyImage = new Image(
                getClass().getResourceAsStream("/icons/history.png")
        );

        ImageView historyIcon = new ImageView(historyImage);
        historyIcon.setFitWidth(40);
        historyIcon.setFitHeight(40);
        historyIcon.setPreserveRatio(true);

        GridPane mainButtonPanel = new GridPane();
        ColumnConstraints col1 = new ColumnConstraints();
        col1.setHalignment(HPos.RIGHT);
        col1.setPercentWidth(50);
        col1.setHalignment(HPos.RIGHT);
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setHgrow(Priority.ALWAYS);
        col2.setFillWidth(true);
        mainButtonPanel.getColumnConstraints().addAll(col1, col2);
        mainButtonPanel.setHgap(16);
        mainButtonPanel.setVgap(16);

        wizyta.setGraphic(calendarIcon);
        nadchodzaceWizyty.setGraphic(scheduleIcon);
        mojeDane.setGraphic(historyIcon);
        dawkowanie.setGraphic(medicineIcon);
        wizyta.setGraphicTextGap(10);
        nadchodzaceWizyty.setGraphicTextGap(10);
        mojeDane.setGraphicTextGap(10);
        dawkowanie.setGraphicTextGap(10);

        mainButtonPanel.setAlignment(Pos.BOTTOM_CENTER);
        mainButtonPanel.add(wizyta, 0, 0);
        mainButtonPanel.add(nadchodzaceWizyty, 1, 0);
        mainButtonPanel.add(mojeDane, 0, 1);
        mainButtonPanel.add(dawkowanie, 1, 1);

        wizyta.setMaxWidth(Double.MAX_VALUE);
        nadchodzaceWizyty.setMaxWidth(Double.MAX_VALUE);
        mojeDane.setMaxWidth(Double.MAX_VALUE);
        dawkowanie.setMaxWidth(Double.MAX_VALUE);
        wizyta.setMaxHeight(150);
        nadchodzaceWizyty.setMaxHeight(150);
        mojeDane.setMaxHeight(150);
        dawkowanie.setMaxHeight(150);
        GridPane.setVgrow(wizyta, Priority.NEVER);
        GridPane.setVgrow(nadchodzaceWizyty, Priority.NEVER);
        GridPane.setVgrow(mojeDane, Priority.NEVER);
        GridPane.setVgrow(dawkowanie, Priority.NEVER);
        GridPane.setHgrow(wizyta, Priority.ALWAYS);
        GridPane.setHgrow(nadchodzaceWizyty, Priority.ALWAYS);
        GridPane.setHgrow(mojeDane, Priority.ALWAYS);
        GridPane.setHgrow(dawkowanie, Priority.ALWAYS);

        Region spacer1 = new Region();
        mainButtonBox.getChildren().addAll(
                charts,
                spacer2, spacer1,
                mainButtonPanel
        );

        HBox wylogujBox = new HBox(14);
        wylogujBox.setAlignment(Pos.BOTTOM_LEFT);
        wylogujBox.getChildren().addAll(wyloguj);
        /*
           SCENA
        */
        root.getStyleClass().add("mainPacPanel-main-panel");
        nameBox.getStyleClass().add("mainPacPanel-nameBox");
        nameBox.getStyleClass().add("mainPacPanel-nameBox");
        receptyBox.getStyleClass().add("mainPacPanel-receptyBox");
        receptyScrollPane.getStyleClass().add("mainPacPanel-receptyScrollPane");
        barChart.getStyleClass().add("mainPacPanel-bar-chart");
        pieChart.getStyleClass().add("mainPacPanel-pie-chart");
        mainButtonBox.getStyleClass().add("mainPacPanel-mainButtonBox");
        wylogujBox.getStyleClass().add("mainPacPanel-wylogujBox");
        charts.getStyleClass().add("mainPacPanel-charts");
        profileIcon.getStyleClass().add("mainPacPanel-profileIcon");
        belloIcon.getStyleClass().add("mainPacPanel-belloIcon");

        boczek.setAlignment(Pos.TOP_CENTER);
        boczek.getChildren().addAll(
                nameBox, new Separator(),
                mainButtonBox, new Separator(),
                wylogujBox
        );
        root.getChildren().addAll(
                boczek, new Separator(),
                receptyScrollPane
        );


        profileIcon.setGlyphSize(60);

        belloIcon.setGlyphSize(60);

        profileIcon.setOnMouseClicked(event -> {
            setImage(imie, pesel);
        });
    }
    public Button getWizytaButton() {
        return wizyta;
    }

    public Button getNadchodzaceWizyty() {
        return nadchodzaceWizyty;
    }

    public Button getHistoriaButton() {
        return historia;
    }

    public Button getDawkowanieButton() {
        return dawkowanie;
    }

    public Button getWylogujButton() { return wyloguj; }

    public Button getMojeDaneButton() { return mojeDane; }

    public Parent getView() { return root; }
}
