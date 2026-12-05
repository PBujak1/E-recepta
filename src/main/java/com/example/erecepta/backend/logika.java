package com.example.erecepta.backend;
import com.example.erecepta.backend.client.LekarzService;
import com.example.erecepta.backend.client.PacjentController;
import com.example.erecepta.backend.dto.request.LekItemRequest;
import com.example.erecepta.backend.dto.request.ReceptaRequest;
import com.example.erecepta.backend.dto.request.ReceptaZbiorczaRequest;
import com.example.erecepta.backend.dto.response.*;
import com.example.erecepta.backend.client.Authorization;
import com.example.erecepta.backend.client.RejestracjaService;
import com.example.erecepta.farmaceuta.historiaRealizacji;
import com.example.erecepta.farmaceuta.mainFarmPanel;
import com.example.erecepta.lekarz.*;
import com.example.erecepta.logFX;
import com.example.erecepta.pacjent.*;
import com.example.erecepta.stworzKontoFarm;
import com.example.erecepta.stworzKontoLek;
import com.example.erecepta.stworzKontoPac;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class logika extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    private logFX logFX1 = new logFX();
    private Button submit = logFX1.getSubmitButton();
    private Button clear = logFX1.getClearButton();
    private TextField loginField = logFX1.getLoginTextField();
    private PasswordField passwordField = logFX1.getPasswordField();
    private String getImie = "getImie";
    private String getNazwisko = "getNazwisko";
    private String imie;
    private String nazwisko;
    private String nazwaPacjenta;

    @Override
    public void start(Stage primaryStage) {
        Scene scene = new Scene(logFX1.getView());

        scene.getStylesheets().addAll(
                Objects.requireNonNull(getClass().getResource("/css/logPanels/styleStart.css")).toExternalForm(),
                Objects.requireNonNull(getClass().getResource("/css/logPanels/styleLog.css")).toExternalForm(),
                Objects.requireNonNull(getClass().getResource("/css/mainPacPanels/stylePac.css")).toExternalForm(),
                Objects.requireNonNull(getClass().getResource("/css/tworzenieKont/noweKontoPac.css")).toExternalForm(),
                Objects.requireNonNull(getClass().getResource("/css/mainPanels/ustawieniaLek.css")).toExternalForm(),
                Objects.requireNonNull(getClass().getResource("/css/mainPanels/styleLek.css")).toExternalForm(),
                Objects.requireNonNull(getClass().getResource("/css/mainPanels/ustawieniaLek.css")).toExternalForm(),
                Objects.requireNonNull(getClass().getResource("/css/mainPanels/pomoc.css")).toExternalForm(),
                Objects.requireNonNull(getClass().getResource("/css/mainPanels/mojaHistoria.css")).toExternalForm(),
                Objects.requireNonNull(getClass().getResource("/css/mainPanels/mojeRecepty.css")).toExternalForm(),
                Objects.requireNonNull(getClass().getResource("/css/mainPanels/nowaRecepta.css")).toExternalForm(),
                Objects.requireNonNull(getClass().getResource("/css/mainPacPanels/nowaWizyta.css")).toExternalForm(),
                Objects.requireNonNull(getClass().getResource("/css/mainFarmPanels/styleFarm.css")).toExternalForm()
        );

        primaryStage.setScene(scene);
        primaryStage.setFullScreen(true);
        primaryStage.show();

        logFX1.getWyjdzBtn().setOnAction(e -> {
            primaryStage.close();
        });

        Runnable powrotDoLogowania = () -> {
            scene.setRoot(logFX1.getView());
            logFX1.getLoginTextField().clear();
            logFX1.getPasswordField().clear();
        };

        logFX1.getStworzKontoPacjenta().setOnAction(e -> {
            stworzKontoPac stworzKontoPac = new stworzKontoPac();
            scene.setRoot(stworzKontoPac.getView());

            stworzKontoPac.getExitButton().setOnAction(actionEvent -> powrotDoLogowania.run());
            stworzKontoPac.setOnRegistrationSuccess(powrotDoLogowania);
        });

        logFX1.getStwórzKontoLekarza().setOnAction(e -> {
            stworzKontoLek stworzKontoLek = new stworzKontoLek();
            scene.setRoot(stworzKontoLek.getView());

            stworzKontoLek.getWyjdzBtn().setOnAction(actionEvent -> powrotDoLogowania.run());
            stworzKontoLek.setOnRegistrationSuccess(powrotDoLogowania);
        });

        logFX1.getStworzKontoFarmaceuty().setOnAction(e -> {
            stworzKontoFarm stworzKontoFarm = new stworzKontoFarm();
            scene.setRoot(stworzKontoFarm.getView());

            stworzKontoFarm.getWyjdzBtn().setOnAction(actionEvent -> powrotDoLogowania.run());
            stworzKontoFarm.setOnRegistrationSuccess(powrotDoLogowania);
        });
        submit.setOnAction(e -> {
            if (loginField.getText().isEmpty() && passwordField.getText().isEmpty()) {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.initOwner(primaryStage);
                alert.setTitle("Błąd danych");
                alert.setHeaderText(null);
                alert.setContentText("Proszę uzupełnić login i hasło!");
                alert.showAndWait();
            } else if (loginField.getText().isEmpty()) {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.initOwner(primaryStage);
                alert.setTitle("Błąd danych");
                alert.setHeaderText(null);
                alert.setContentText("Pole login nie może być puste!");
                alert.showAndWait();
            } else if (passwordField.getText().isEmpty()) {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.initOwner(primaryStage);
                alert.setTitle("Błąd danych");
                alert.setHeaderText(null);
                alert.setContentText("Hasło nie może być puste!");
                alert.showAndWait();
            } else {
                String PESEL = logFX1.getPassword();
                int mode = logFX1.getChosenMode();
                String nazwisko123 = loginField.getText();
                String pesel123 = passwordField.getText();

                Authorization authService = new Authorization();
                LoginResponse response;
                try {
                    response = authService.login(nazwisko123, pesel123, mode);
                } catch (Exception ex) {
                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.initOwner(primaryStage);
                    alert.setTitle("Błąd połączenia");
                    alert.setHeaderText(null);
                    alert.setContentText("Nie udało się połączyć z serwerem: " + ex.getMessage());
                    alert.showAndWait();
                    return;
                }
                if (response == null) {
                    return;
                }
                switch (mode) {
                    case 1:
                        try {
                            PacjentController mainController = new PacjentController();
                            imie = response.getImie();
                            nazwisko = response.getNazwisko();
                            nazwaPacjenta = imie + " " + nazwisko;
                            mainPacPanel mainPanelPac = new mainPacPanel(imie, nazwisko, PESEL);
                            scene.setRoot(mainPanelPac.getView());

                            mainPanelPac.getDawkowanieButton().setOnAction(event -> {
                                dawkowanie dawkowaniePanel = new dawkowanie(PESEL);
                                scene.setRoot(dawkowaniePanel.getView());

                                dawkowaniePanel.getWyjdz().setOnAction(e1 -> {
                                    scene.setRoot(mainPanelPac.getView());
                                });
                            });

                            mainPanelPac.getHistoriaButton().setOnAction(event -> {
                                try {
                                    List<WizytyResponse> historia = mainController.getHistoriaPacjenta(PESEL);
                                    historiaWizyt historiaWizyt = new historiaWizyt(historia);
                                    scene.setRoot(historiaWizyt.getView());

                                    historiaWizyt.getWyjdz().setOnAction(e1 -> {
                                        scene.setRoot(mainPanelPac.getView());
                                    });
                                } catch (Exception ex) {
                                    throw new RuntimeException(ex);
                                }
                            });

                            mainPanelPac.getWizytaButton().setOnAction(event -> {
                                nowaWizyta nowaWizyta = null;
                                try {
                                    nowaWizyta = new nowaWizyta(PESEL, imie);
                                } catch (IOException ex) {
                                    throw new RuntimeException(ex);
                                }
                                scene.setRoot(nowaWizyta.getView());

                                    nowaWizyta.getWyjdzButton().setOnAction(e1 -> {
                                        scene.setRoot(mainPanelPac.getView());
                                    });
                            });

                            mainPanelPac.getNadchodzaceWizyty().setOnAction(event -> {
                                try {
                                    List<WizytyResponse> nadchodzaceWizyty = mainController.getNadchodzaceWizyty(PESEL);
                                    nadchodzaceWizyty nadchodzaceWizyty1 = new nadchodzaceWizyty(nadchodzaceWizyty);
                                    scene.setRoot(nadchodzaceWizyty1.getView());

                                    nadchodzaceWizyty1.getWyjdz().setOnAction(e1 -> {
                                        scene.setRoot(mainPanelPac.getView());
                                    });
                                } catch (Exception ex) {
                                    throw new RuntimeException(ex);
                                }
                            });

                            mainPanelPac.getMojeDaneButton().setOnAction(event -> {
                                mojeDanePacjenta danePanel = new mojeDanePacjenta(PESEL);
                                scene.setRoot(danePanel.getView());

                                danePanel.getWyjdzBtn().setOnAction(e1 -> {
                                    scene.setRoot(mainPanelPac.getView());
                                });
                            });

                            mainPanelPac.getWylogujButton().setOnAction(event -> {
                                scene.setRoot(logFX1.getView());
                                logFX1.getLoginTextField().clear();
                                logFX1.getPasswordField().clear();
                            });
                            } catch (Exception ex) {
                            throw new RuntimeException(ex);
                        }
                        break;
                    case 2:
                        try {
                            LekarzService lekarzService = new LekarzService();
                            imie = response.getImie();
                            nazwisko = response.getNazwisko();

                            nazwaPacjenta = imie + nazwisko;
                            mainLekPanel mainPanelLek = new mainLekPanel(imie, nazwisko, pesel123);
                            scene.setRoot(mainPanelLek.getView());

                            mainPanelLek.getWyloguj().setOnAction(event -> {
                                logFX1.getLoginTextField().clear();
                                logFX1.getPasswordField().clear();
                                scene.setRoot(logFX1.getView());
                            });

                            // Wprowadzanie nowego pacjenta bezpośrednio z panelu lekarza
                            mainPanelLek.getNowyPacjentBtn().setOnAction(event -> {
                                zarzadzajPacjentem formularz = new zarzadzajPacjentem(null);
                                scene.setRoot(formularz.getView());

                                formularz.getAnulujBtn().setOnAction(e1 -> scene.setRoot(mainPanelLek.getView()));
                                formularz.setOnSavedCallback(nowyPesel -> {
                                    scene.setRoot(mainPanelLek.getView());
                                    mainPanelLek.getSearchField().setText(nowyPesel);
                                    mainPanelLek.getWczytajBtn().fire();
                                });
                            });

                            mainPanelLek.getWczytajBtn().setOnAction(event -> {
                                try {
                                    String PESELp = mainPanelLek.getSearchField().getText() != null
                                            ? mainPanelLek.getSearchField().getText().trim() : "";
                                    if (PESELp.isEmpty()) {
                                        Alert alert = new Alert(Alert.AlertType.WARNING, "Wpisz numer PESEL pacjenta.");
                                        alert.initOwner(primaryStage);
                                        alert.showAndWait();
                                        return;
                                    }
                                    PacjentDaneResponse danePacjenta = lekarzService.szukajDanePacjenta(PESELp);
                                    String imiePacjenta = danePacjenta.getImie();
                                    String nazwiskoPacjenta = danePacjenta.getNazwisko();
                                    String adresPacjenta = danePacjenta.getAdres();
                                    Integer wiekPacjenta = danePacjenta.getWiek();
                                    String plecPacjenta = danePacjenta.getPlec();
                                    List<String> alergieTablica = danePacjenta.getAlergie() != null
                                            ? danePacjenta.getAlergie() : List.of();

                                    mainPanelLek.getImieINazwiskoPacjenta().setText(imiePacjenta + " " + nazwiskoPacjenta);
                                    mainPanelLek.getPESELPacjenta().setText(PESELp);
                                    mainPanelLek.getAdresPacjenta().setText(adresPacjenta != null ? adresPacjenta : "-");
                                    mainPanelLek.getPlec().setText(plecPacjenta != null ? plecPacjenta : "-");
                                    mainPanelLek.getWiek().setText(wiekPacjenta != null ? wiekPacjenta.toString() : "-");

                                    // Odblokowanie edycji danych pacjenta i zarządzania alergiami
                                    mainPanelLek.getEdytujPacjentaBtn().setDisable(false);
                                    mainPanelLek.getNowaAlergiaField().setDisable(false);
                                    mainPanelLek.getDodajAlergieBtn().setDisable(false);

                                    mainPanelLek.getEdytujPacjentaBtn().setOnAction(editEvt -> {
                                        zarzadzajPacjentem formularzEdycji = new zarzadzajPacjentem(danePacjenta);
                                        scene.setRoot(formularzEdycji.getView());
                                        formularzEdycji.getAnulujBtn().setOnAction(e1 -> scene.setRoot(mainPanelLek.getView()));
                                        formularzEdycji.setOnSavedCallback(zapisanyPesel -> {
                                            scene.setRoot(mainPanelLek.getView());
                                            mainPanelLek.getSearchField().setText(zapisanyPesel);
                                            mainPanelLek.getWczytajBtn().fire();
                                        });
                                    });

                                    // Renderowanie alergii z możliwością usuwania
                                    java.util.function.Consumer<List<String>> renderAlergie = new java.util.function.Consumer<>() {
                                        @Override
                                        public void accept(List<String> lista) {
                                            mainPanelLek.getAllergyList().getChildren().clear();
                                            if (lista == null || lista.isEmpty()) {
                                                Label brak = new Label("Brak zapisanych alergii");
                                                brak.setStyle("-fx-text-fill: #CBD5E1; -fx-font-size: 13px;");
                                                mainPanelLek.getAllergyList().getChildren().add(brak);
                                                return;
                                            }
                                            for (String alergia : lista) {
                                                HBox allergyChip1 = new HBox(8);
                                                Label alergieLabel = new Label(alergia);
                                                Button usunBtn = new Button("✕");
                                                usunBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand; -fx-padding: 0 2 0 4;");
                                                usunBtn.setOnAction(delEvt -> {
                                                    try {
                                                        List<String> noweAlergie = lekarzService.usunAlergiePacjenta(PESELp, alergia);
                                                        accept(noweAlergie);
                                                    } catch (Exception ex) {
                                                        Alert err = new Alert(Alert.AlertType.ERROR, RejestracjaService.extractErrorMessage(ex));
                                                        err.initOwner(primaryStage);
                                                        err.showAndWait();
                                                    }
                                                });
                                                allergyChip1.getChildren().addAll(alergieLabel, usunBtn);
                                                allergyChip1.getStyleClass().add("allergy-chip1");
                                                allergyChip1.setAlignment(Pos.CENTER);
                                                mainPanelLek.getAllergyList().getChildren().add(allergyChip1);
                                            }
                                        }
                                    };
                                    renderAlergie.accept(alergieTablica);

                                    Runnable dodajAlergieAction = () -> {
                                        String nowa = mainPanelLek.getNowaAlergiaField().getText() != null
                                                ? mainPanelLek.getNowaAlergiaField().getText().trim() : "";
                                        if (nowa.isEmpty()) {
                                            return;
                                        }
                                        try {
                                            List<String> noweAlergie = lekarzService.dodajAlergiePacjenta(PESELp, nowa);
                                            mainPanelLek.getNowaAlergiaField().clear();
                                            renderAlergie.accept(noweAlergie);
                                        } catch (Exception ex) {
                                            Alert err = new Alert(Alert.AlertType.ERROR, RejestracjaService.extractErrorMessage(ex));
                                            err.initOwner(primaryStage);
                                            err.showAndWait();
                                        }
                                    };
                                    mainPanelLek.getDodajAlergieBtn().setOnAction(aEvt -> dodajAlergieAction.run());
                                    mainPanelLek.getNowaAlergiaField().setOnAction(aEvt -> dodajAlergieAction.run());

                                    mainPanelLek.getNowaRecepta().setOnAction(a -> {
                                        nowaRecepta receptaForm = new nowaRecepta(imiePacjenta, nazwiskoPacjenta, PESELp, PESEL);
                                        scene.setRoot(receptaForm.getView());

                                        receptaForm.setOnReceptaGenerated(wygenerowana -> {
                                            podgladRecepty podglad = new podgladRecepty(wygenerowana);
                                            scene.setRoot(podglad.getView());
                                            podglad.getPowrotBtn().setOnAction(b -> scene.setRoot(mainPanelLek.getView()));
                                        });
                                    });

                                    mainPanelLek.getZobaczWszystko().setOnAction(a -> {
                                        VBox historiaPane = new VBox(10);

                                        for (WizytyResponse wizyta : danePacjenta.getWizyty()) {

                                            VBox wizytaPane = new VBox(5);

                                            Label dataLabel = new Label("Data wizyty: " + wizyta.getDataWizyty());
                                            Label lekarzLabel = new Label("Lekarz: " + wizyta.getNazwaLekarza());
                                            Label receptaLabel = new Label("Nr recepty: " + wizyta.getNrRecepty());

                                            wizytaPane.getChildren().addAll(
                                                    dataLabel,
                                                    lekarzLabel,
                                                    receptaLabel,
                                                    new Separator()
                                            );

                                            wizytaPane.getStyleClass().add("historia");
                                            historiaPane.getChildren().add(wizytaPane);
                                        }

                                        historiaPane.setAlignment(Pos.TOP_CENTER);

                                        mainPanelLek.getContentPane().setContent(historiaPane);
                                    });

                                    Runnable odswiezSzybkieLeki = new Runnable() {
                                        @Override
                                        public void run() {
                                            mainPanelLek.getNowyLek().getChildren().clear();
                                            List<String> lista = mainPanelLek.getMedList();
                                            for (int i = 0; i < lista.size(); i++) {
                                                final int idx = i;
                                                Label lbl = new Label((i + 1) + ". " + lista.get(i) + " (1 Op.)");
                                                Button delBtn = new Button("✕");
                                                delBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #DC2626; -fx-font-weight: bold; -fx-cursor: hand;");
                                                delBtn.setOnAction(ev -> {
                                                    lista.remove(idx);
                                                    run();
                                                });
                                                HBox row = new HBox(8, lbl, delBtn);
                                                row.setAlignment(Pos.CENTER_LEFT);
                                                mainPanelLek.getNowyLek().getChildren().add(row);
                                            }
                                        }
                                    };

                                    mainPanelLek.getDodajLekBtn().setOnAction(e1 -> {
                                        String tekst = mainPanelLek.getLekField().getText() != null
                                                ? mainPanelLek.getLekField().getText().trim() : "";
                                        if (!tekst.isEmpty()) {
                                            mainPanelLek.getMedList().add(tekst);
                                            odswiezSzybkieLeki.run();
                                            mainPanelLek.getLekField().clear();
                                        } else {
                                            Alert alert = new Alert(Alert.AlertType.WARNING);
                                            alert.initOwner(primaryStage);
                                            alert.setTitle("Błąd danych");
                                            alert.setHeaderText(null);
                                            alert.setContentText("Pole leku nie może być puste!");
                                            alert.showAndWait();
                                        }
                                    });

                                    mainPanelLek.getWypiszBtn().setOnAction(e2 -> {
                                        if (mainPanelLek.getMedList().isEmpty()) {
                                            Alert alert = new Alert(Alert.AlertType.WARNING);
                                            alert.initOwner(primaryStage);
                                            alert.setTitle("Pusta recepta");
                                            alert.setHeaderText(null);
                                            alert.setContentText("Dodaj co najmniej jeden lek przed wypisaniem recepty.");
                                            alert.showAndWait();
                                            return;
                                        }

                                        List<LekItemRequest> listaLekow = new ArrayList<>();
                                        for (String nazwa : mainPanelLek.getMedList()) {
                                            listaLekow.add(new LekItemRequest(nazwa, 1, 0, 1));
                                        }

                                        ReceptaZbiorczaRequest request = new ReceptaZbiorczaRequest(PESEL, 30, listaLekow);

                                        try {
                                            ReceptaFarmaceutaResponse wygenerowana = lekarzService.dodajRecepte(PESELp, request);
                                            mainPanelLek.getMedList().clear();
                                            mainPanelLek.getNowyLek().getChildren().clear();

                                            podgladRecepty podglad = new podgladRecepty(wygenerowana);
                                            scene.setRoot(podglad.getView());
                                            podglad.getPowrotBtn().setOnAction(b -> scene.setRoot(mainPanelLek.getView()));
                                        } catch (Exception ex) {
                                            Alert err = new Alert(Alert.AlertType.ERROR);
                                            err.initOwner(primaryStage);
                                            err.setTitle("Błąd wystawiania recepty");
                                            err.setHeaderText(null);
                                            err.setContentText(RejestracjaService.extractErrorMessage(ex));
                                            err.showAndWait();
                                        }
                                    });
                                } catch (Exception ex) {
                                    Alert err = new Alert(Alert.AlertType.ERROR);
                                    err.initOwner(primaryStage);
                                    err.setTitle("Nie znaleziono pacjenta");
                                    err.setHeaderText(null);
                                    err.setContentText("Nie udało się wczytać danych pacjenta dla podanego numeru PESEL.\nMożesz dodać nowego pacjenta przyciskiem '+ Nowy pacjent'.");
                                    err.showAndWait();
                                }
                            });

                            mainPanelLek.getPomoc().setOnAction(e1 -> {
                                pomoc pomocPanel = new pomoc();
                                scene.setRoot(pomocPanel.getView());

                                pomocPanel.getWyjdz().setOnAction(a -> {
                                    scene.setRoot(mainPanelLek.getView());
                                });
                            });

                            LekarzDaneResponse daneLekarza = lekarzService.getDaneLekarza(String.valueOf(PESEL));
                            String IDLekarza = daneLekarza.getIdLekarza() != null && !daneLekarza.getIdLekarza().isEmpty() ? daneLekarza.getIdLekarza() : lekarzService.getIdLekarza(PESEL);
                            String adres1 = daneLekarza.getAdres();
                            String telefon1 = daneLekarza.getTelefon();
                            String email1 = daneLekarza.getEmail();
                            String wiek1 = daneLekarza.getWiek();
                            String plec1 = daneLekarza.getPlec();

                            mainPanelLek.getUstawieniaLek().setOnAction(a -> {
                                ustawieniaLek ustawieniaLekarz = new ustawieniaLek(
                                        imie,
                                        nazwisko,
                                        PESEL,
                                        adres1,
                                        telefon1,
                                        email1,
                                        wiek1,
                                        plec1
                                );
                                scene.setRoot(ustawieniaLekarz.getView());

                                ustawieniaLekarz.getWyjdzBtn().setOnAction(actionEvent -> {
                                    scene.setRoot(mainPanelLek.getView());
                                });
                            });

                            mainPanelLek.getMojeReceptaBtn().setOnAction(actionEvent -> {
                                mojeRecepty mr = new mojeRecepty(IDLekarza);
                                scene.setRoot(mr.getView());

                                mr.getWyjdz().setOnAction(a -> {
                                    scene.setRoot(mainPanelLek.getView());
                                });
                            });

                            mainPanelLek.getHistoryBtn().setOnAction(actionEvent -> {
                                try {
                                    List<WizytyResponse> historiaLekPac = lekarzService.getHistoria(PESEL);
                                    historiaPac hp = new historiaPac(historiaLekPac);
                                    scene.setRoot(hp.getView());

                                    hp.getWyjdz().setOnAction(a -> {
                                        scene.setRoot(mainPanelLek.getView());
                                    });
                                } catch (Exception e12) {

                                }
                            });

                            nowaRecepta.getWyjdzBtn().setOnAction(a1 -> {
                                scene.setRoot(mainPanelLek.getView());
                            });
                        } catch (Exception ex) {
                            throw new RuntimeException(ex);
                        }
                        break;
                    case 3:
                        try {
                            imie = response.getImie();
                            nazwisko = response.getNazwisko();
                            Integer idFarmaceuty = response.getId();

                            mainFarmPanel farmPanel = new mainFarmPanel(idFarmaceuty, imie, nazwisko);
                            scene.setRoot(farmPanel.getView());

                            farmPanel.getWylogujBtn().setOnAction(event -> {
                                logFX1.getLoginTextField().clear();
                                logFX1.getPasswordField().clear();
                                scene.setRoot(logFX1.getView());
                            });

                            farmPanel.getHistoriaBtn().setOnAction(event -> {
                                try {
                                    List<RealizacjaHistoriaResponse> historia = farmPanel
                                            .getFarmaceutaService()
                                            .getHistoriaRealizacji(idFarmaceuty);
                                    historiaRealizacji histView = new historiaRealizacji(historia);
                                    scene.setRoot(histView.getView());

                                    histView.getWyjdzBtn().setOnAction(e1 -> {
                                        farmPanel.zaladujPodgladHistorii();
                                        scene.setRoot(farmPanel.getView());
                                    });
                                } catch (Exception ex) {
                                    Alert err = new Alert(Alert.AlertType.ERROR);
                                    err.initOwner(primaryStage);
                                    err.setTitle("Błąd");
                                    err.setHeaderText(null);
                                    err.setContentText("Nie udało się wczytać historii realizacji: " + ex.getMessage());
                                    err.showAndWait();
                                }
                            });
                        } catch (Exception ex) {
                            throw new RuntimeException(ex);
                        }
                        break;
                    default:
                        Alert alert = new Alert(Alert.AlertType.WARNING);
                        alert.setContentText("Błąd wczytywania danych!");
                }
            }
        });

        clear.setOnAction(e -> {
            loginField.clear();
            passwordField.clear();
        });
    }
}
