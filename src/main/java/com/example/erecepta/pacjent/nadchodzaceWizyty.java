package com.example.erecepta.pacjent;

import com.example.erecepta.backend.client.PacjentController;
import com.example.erecepta.backend.dto.response.ProsbaEReceptaResponse;
import com.example.erecepta.backend.dto.response.WizytyResponse;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;

import java.util.List;

public class nadchodzaceWizyty {

    private final BorderPane root = new BorderPane();
    private final String pesel;
    private final PacjentController pacjentController = new PacjentController();

    private final VBox mojeProsbyBox = new VBox(10);
    private final Button odswiezBtn = new Button("Odśwież");
    private final Button wyjdz = new Button("Powrót do panelu pacjenta");

    public nadchodzaceWizyty(String pesel) {
        this.pesel = pesel;

        root.getStyleClass().add("farm-history-root");

        Label titleLabel = new Label("Twoje wysłane prośby");
        titleLabel.getStyleClass().add("farm-center-title");

        Label subtitleLabel = new Label("Lista wysłanych próśb o e-receptę (e-wizyt) wraz z ich aktualnym statusem.");
        subtitleLabel.getStyleClass().add("farm-rx-meta");

        VBox titleVBox = new VBox(4, titleLabel, subtitleLabel);
        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        odswiezBtn.getStyleClass().add("farm-primary-btn");
        odswiezBtn.setOnAction(e -> zaladujMojeProsby());

        HBox topBox = new HBox(12, titleVBox, headerSpacer, odswiezBtn);
        topBox.setAlignment(Pos.CENTER_LEFT);
        topBox.setPadding(new Insets(0, 0, 16, 0));

        ScrollPane prosbyScroll = new ScrollPane(mojeProsbyBox);
        prosbyScroll.getStyleClass().add("farm-scroll");
        prosbyScroll.setFitToWidth(true);
        VBox.setVgrow(prosbyScroll, Priority.ALWAYS);

        VBox card = new VBox(prosbyScroll);
        card.getStyleClass().add("farm-card");
        VBox.setVgrow(card, Priority.ALWAYS);

        wyjdz.getStyleClass().add("farm-secondary-btn");
        HBox bottomBox = new HBox(wyjdz);
        bottomBox.setAlignment(Pos.CENTER_RIGHT);
        bottomBox.setPadding(new Insets(16, 0, 0, 0));

        root.setTop(topBox);
        root.setCenter(card);
        root.setBottom(bottomBox);

        zaladujMojeProsby();
    }

    // Konstruktor wstecznie kompatybilny
    public nadchodzaceWizyty(List<WizytyResponse> response) {
        this((String) null);
    }

    private void zaladujMojeProsby() {
        mojeProsbyBox.getChildren().clear();
        if (pesel == null || pesel.isBlank()) {
            Label empty = new Label("Brak danych pacjenta.");
            empty.getStyleClass().add("farm-rx-meta");
            mojeProsbyBox.getChildren().add(empty);
            return;
        }

        try {
            List<ProsbaEReceptaResponse> prosby = pacjentController.getProsbyPacjenta(pesel);
            if (prosby.isEmpty()) {
                Label empty = new Label("Nie wysłano jeszcze żadnych próśb o e-receptę.");
                empty.getStyleClass().add("farm-rx-meta");
                mojeProsbyBox.getChildren().add(empty);
                return;
            }
            for (ProsbaEReceptaResponse p : prosby) {
                VBox card = new VBox(6);
                card.getStyleClass().add("farm-med-row");

                Label doc = new Label("Do: lek. " + safe(p.getImieLekarza()) + " " + safe(p.getNazwiskoLekarza()));
                doc.getStyleClass().add("farm-med-name");
                HBox.setHgrow(doc, Priority.ALWAYS);

                Label badge = createStatusBadge(p.getStatus());
                Region sp = new Region();
                HBox.setHgrow(sp, Priority.ALWAYS);
                HBox head = new HBox(8, doc, sp, badge);
                head.setAlignment(Pos.CENTER_LEFT);

                Label date = new Label("Wysłano: " + safe(p.getDataZgloszenia()));
                date.getStyleClass().add("farm-rx-meta");

                Label opis = new Label(safe(p.getOpisObjawow()));
                opis.getStyleClass().add("farm-med-info");
                opis.setWrapText(true);

                card.getChildren().addAll(head, date, opis);
                mojeProsbyBox.getChildren().add(card);
            }
        } catch (Exception ex) {
            Label err = new Label("Nie udało się pobrać historii próśb.");
            err.getStyleClass().add("farm-rx-meta");
            mojeProsbyBox.getChildren().add(err);
        }
    }

    private Label createStatusBadge(String status) {
        String norm = status != null ? status.trim().toLowerCase() : "";
        String text = switch (norm) {
            case "zrealizowana" -> "Zrealizowana";
            case "odrzucona" -> "Odrzucona";
            default -> "Oczekująca";
        };
        Label badge = new Label(text);
        badge.getStyleClass().add("farm-badge");
        switch (norm) {
            case "zrealizowana" -> badge.getStyleClass().add("farm-badge-zrealizowana");
            case "odrzucona" -> badge.getStyleClass().add("farm-badge-anulowana");
            default -> badge.getStyleClass().add("farm-badge-wystawiona");
        }
        return badge;
    }

    private String safe(String s) {
        return s != null && !s.isBlank() ? s : "-";
    }

    public Button getWyjdz() {
        return wyjdz;
    }

    public Parent getView() {
        return root;
    }
}
