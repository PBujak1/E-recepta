package com.example.erecepta.backend.client;

import com.example.erecepta.backend.dto.request.LoginRequest;
import com.example.erecepta.backend.dto.response.LoginResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import javafx.scene.control.Alert;
import javafx.stage.Window;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class Authorization {

    private final HttpClient client = HttpClient.newHttpClient();

    private final ObjectMapper mapper = new ObjectMapper();

    public LoginResponse login(String nazwisko, String pesel, int mode) throws Exception {

        /*
            Obługa logowania
         */
        LoginRequest requestBody = new LoginRequest();
        requestBody.setNazwisko(nazwisko);
        if (mode == 3) {
            requestBody.setNrPzw(pesel);
        } else {
            requestBody.setPESEL(pesel);
        }

        String json = mapper.writeValueAsString(requestBody);
        String endpoint = switch (mode) {
            case 1 -> "/api/login/pacjent";
            case 2 -> "/api/login/lekarz";
            case 3 -> "/api/login/farmaceuta";
            default -> throw new IllegalArgumentException("Nieznany tryb logowania: " + mode);
        };

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:8080" + endpoint))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        System.out.println("STATUS: " + response.statusCode());
        System.out.println("BODY: " + response.body());

        /*
            Powiadomienie w przypadku podania błędnych danych logowania
         */
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            String msg = (mode == 3)
                    ? "Błędne nazwisko lub numer PWZ!"
                    : "Błędny Login lub Hasło!";
            Alert alert = new Alert(Alert.AlertType.ERROR, msg);

            Window activeWindow = Window.getWindows().stream()
                    .filter(Window::isShowing)
                    .findFirst()
                    .orElse(null);

            alert.initOwner(activeWindow);
            alert.showAndWait();
            return null;
        }

        return mapper.readValue(response.body(), LoginResponse.class);
    }
}

