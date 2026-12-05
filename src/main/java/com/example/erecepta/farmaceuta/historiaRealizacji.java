package com.example.erecepta.farmaceuta;

import com.example.erecepta.backend.dto.response.RealizacjaHistoriaResponse;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.*;

import java.util.List;

public class historiaRealizacji {

    private final BorderPane root = new BorderPane();
    private final Button wyjdzBtn = new Button("Powrót do panelu farmaceuty");
    private final VBox rowsContainer = new VBox(12);
    private final List<RealizacjaHistoriaResponse> calaHistoria;

    public historiaRealizacji(List<RealizacjaHistoriaResponse> historia) {
        this.calaHistoria = historia != null ? historia : List.of();

        root.getStyleClass().add("farm-history-root");

        Label title = new Label("Historia zrealizowanych recept");
        title.getStyleClass().add("farm-center-title");

        TextField filterField = new TextField();
        filterField.setPromptText("Filtruj po nazwisku pacjenta, PESEL, kodzie dostępu lub nazwie leku...");
        filterField.getStyleClass().add("farm-text-field");
        filterField.setMaxWidth(520);
        filterField.textProperty().addListener((obs, oldVal, newVal) -> renderRows(newVal));

        VBox topBox = new VBox(12, title, filterField);
        topBox.setAlignment(Pos.CENTER_LEFT);
        topBox.setPadding(new Insets(0, 0, 20, 0));

        ScrollPane scrollPane = new ScrollPane(rowsContainer);
        scrollPane.getStyleClass().add("farm-scroll");
        scrollPane.setFitToWidth(true);

        wyjdzBtn.getStyleClass().add("farm-primary-btn");
        HBox bottomBox = new HBox(wyjdzBtn);
        bottomBox.setAlignment(Pos.CENTER_RIGHT);
        bottomBox.setPadding(new Insets(20, 0, 0, 0));

        root.setTop(topBox);
        root.setCenter(scrollPane);
        root.setBottom(bottomBox);

        renderRows("");
    }

    private void renderRows(String filter) {
        rowsContainer.getChildren().clear();
        String q = filter != null ? filter.trim().toLowerCase() : "";

        List<RealizacjaHistoriaResponse> filtered = calaHistoria.stream()
                .filter(item -> q.isEmpty()
                        || contains(item.getPacjent(), q)
                        || contains(item.getPeselPacjenta(), q)
                        || contains(item.getKodDostepu(), q)
                        || contains(item.getLekiPodsumowanie(), q)
                        || contains(String.valueOf(item.getIdRecepty()), q))
                .toList();

        if (filtered.isEmpty()) {
            Label empty = new Label("Brak wpisów w historii realizacji.");
            empty.getStyleClass().add("farm-rx-meta");
            rowsContainer.getChildren().add(empty);
            return;
        }

        for (RealizacjaHistoriaResponse item : filtered) {
            HBox row = new HBox(16);
            row.getStyleClass().add("farm-history-table-row");
            row.setAlignment(Pos.CENTER_LEFT);

            Label header = new Label("Realizacja #" + item.getIdRealizacji()
                    + "  |  Recepta #" + item.getIdRecepty()
                    + " (kod: " + item.getKodDostepu() + ")");
            header.getStyleClass().add("farm-med-name");

            Label meta = new Label("Data: " + item.getDataRealizacji()
                    + "   •   Pacjent: " + item.getPacjent() + " (PESEL: " + item.getPeselPacjenta() + ")"
                    + "   •   Apteka: " + item.getAdresApteki());
            meta.getStyleClass().add("farm-med-info");

            Label meds = new Label("Leki: " + (item.getLekiPodsumowanie() != null ? item.getLekiPodsumowanie() : "-"));
            meds.getStyleClass().add("farm-med-info");
            meds.setWrapText(true);

            VBox left = new VBox(5, header, meta, meds);
            HBox.setHgrow(left, Priority.ALWAYS);

            Label statusBadge = new Label(formatStatus(item.getStatusRecepty()));
            statusBadge.getStyleClass().add("farm-badge");
            if ("zrealizowana".equalsIgnoreCase(item.getStatusRecepty())) {
                statusBadge.getStyleClass().add("farm-badge-zrealizowana");
            } else if ("czesciowo".equalsIgnoreCase(item.getStatusRecepty())) {
                statusBadge.getStyleClass().add("farm-badge-czesciowo");
            } else {
                statusBadge.getStyleClass().add("farm-badge-wystawiona");
            }

            row.getChildren().addAll(left, statusBadge);
            rowsContainer.getChildren().add(row);
        }
    }

    private boolean contains(String value, String query) {
        return value != null && value.toLowerCase().contains(query);
    }

    private String formatStatus(String status) {
        if (status == null) return "-";
        return switch (status.toLowerCase()) {
            case "wystawiona" -> "Wystawiona";
            case "czesciowo" -> "Częściowo zrealizowana";
            case "zrealizowana" -> "Zrealizowana";
            case "anulowana" -> "Anulowana";
            default -> status;
        };
    }

    public Button getWyjdzBtn() {
        return wyjdzBtn;
    }

    public Parent getView() {
        return root;
    }
}
