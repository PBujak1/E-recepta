package com.example.erecepta.backend.client;

import com.example.erecepta.backend.dto.request.RejestracjaFarmaceutaRequest;
import com.example.erecepta.backend.dto.request.RejestracjaLekarzRequest;
import com.example.erecepta.backend.dto.request.RejestracjaPacjentRequest;
import com.example.erecepta.backend.dto.response.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class RejestracjaService {

    private final ApiClient apiClient = new ApiClient();
    private final ObjectMapper mapper = new ObjectMapper();

    public PacjentFullResponse zarejestrujPacjenta(RejestracjaPacjentRequest request) throws Exception {
        String json = mapper.writeValueAsString(request);
        String response = apiClient.post("/rejestracja/pacjent", json);
        return mapper.readValue(response, PacjentFullResponse.class);
    }

    public LekarzDaneResponse zarejestrujLekarza(RejestracjaLekarzRequest request) throws Exception {
        String json = mapper.writeValueAsString(request);
        String response = apiClient.post("/rejestracja/lekarz", json);
        return mapper.readValue(response, LekarzDaneResponse.class);
    }

    public FarmaceutaDaneResponse zarejestrujFarmaceute(RejestracjaFarmaceutaRequest request) throws Exception {
        String json = mapper.writeValueAsString(request);
        String response = apiClient.post("/rejestracja/farmaceuta", json);
        return mapper.readValue(response, FarmaceutaDaneResponse.class);
    }

    public List<AptekaResponse> getApteki() throws Exception {
        String response = apiClient.get("/rejestracja/apteki");
        if (response == null || response.isBlank()) {
            return new ArrayList<>();
        }
        AptekaResponse[] arr = mapper.readValue(response, AptekaResponse[].class);
        return new ArrayList<>(Arrays.asList(arr));
    }

    public List<SpecjalizacjaResponse> getSpecjalizacje() throws Exception {
        String response = apiClient.get("/rejestracja/specjalizacje");
        if (response == null || response.isBlank()) {
            return new ArrayList<>();
        }
        SpecjalizacjaResponse[] arr = mapper.readValue(response, SpecjalizacjaResponse[].class);
        return new ArrayList<>(Arrays.asList(arr));
    }

    public static String extractErrorMessage(Exception ex) {
        if (ex == null || ex.getMessage() == null) {
            return "Wystąpił nieoczekiwany błąd komunikacji z serwerem.";
        }
        String raw = ex.getMessage();
        int braceIndex = raw.indexOf('{');
        if (braceIndex >= 0) {
            try {
                JsonNode node = new ObjectMapper().readTree(raw.substring(braceIndex));
                if (node.has("error")) {
                    return node.get("error").asText();
                }
                if (node.has("message")) {
                    return node.get("message").asText();
                }
            } catch (Exception ignored) {
                // fallback
            }
        }
        return raw;
    }
}
