package com.example.erecepta.backend.client;

import com.example.erecepta.backend.dto.request.RealizacjaPozycjaRequest;
import com.example.erecepta.backend.dto.request.RealizacjaReceptyRequest;
import com.example.erecepta.backend.dto.response.FarmaceutaDaneResponse;
import com.example.erecepta.backend.dto.response.RealizacjaHistoriaResponse;
import com.example.erecepta.backend.dto.response.ReceptaFarmaceutaResponse;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class FarmaceutaService {

    private final ApiClient apiClient = new ApiClient();
    private final ObjectMapper mapper = new ObjectMapper();

    public FarmaceutaDaneResponse getDaneFarmaceuty(Integer idFarmaceuty) throws Exception {
        String response = apiClient.get("/farmaceuta/" + idFarmaceuty + "/dane");
        return mapper.readValue(response, FarmaceutaDaneResponse.class);
    }

    public List<ReceptaFarmaceutaResponse> szukajRecepty(String pesel, String kodDostepu) throws Exception {
        String encodedPesel = URLEncoder.encode(pesel.trim(), StandardCharsets.UTF_8);
        StringBuilder endpoint = new StringBuilder("/farmaceuta/recepty/szukaj?pesel=").append(encodedPesel);
        if (kodDostepu != null && !kodDostepu.isBlank()) {
            endpoint.append("&kodDostepu=").append(URLEncoder.encode(kodDostepu.trim(), StandardCharsets.UTF_8));
        }

        String response = apiClient.get(endpoint.toString());
        if (response == null || response.isBlank()) {
            return new ArrayList<>();
        }
        ReceptaFarmaceutaResponse[] array = mapper.readValue(response, ReceptaFarmaceutaResponse[].class);
        return new ArrayList<>(Arrays.asList(array));
    }

    public ReceptaFarmaceutaResponse zrealizujCalaRecepte(Integer idRecepty, Integer idFarmaceuty) throws Exception {
        RealizacjaReceptyRequest request = new RealizacjaReceptyRequest(idFarmaceuty, null);
        String json = mapper.writeValueAsString(request);
        String response = apiClient.post("/farmaceuta/recepty/" + idRecepty + "/realizuj", json);
        return mapper.readValue(response, ReceptaFarmaceutaResponse.class);
    }

    public ReceptaFarmaceutaResponse zrealizujCzesciowo(
            Integer idRecepty,
            Integer idFarmaceuty,
            List<RealizacjaPozycjaRequest> pozycje
    ) throws Exception {
        RealizacjaReceptyRequest request = new RealizacjaReceptyRequest(idFarmaceuty, pozycje);
        String json = mapper.writeValueAsString(request);
        String response = apiClient.post("/farmaceuta/recepty/" + idRecepty + "/realizuj", json);
        return mapper.readValue(response, ReceptaFarmaceutaResponse.class);
    }

    public List<RealizacjaHistoriaResponse> getHistoriaRealizacji(Integer idFarmaceuty) throws Exception {
        String response = apiClient.get("/farmaceuta/" + idFarmaceuty + "/historia");
        if (response == null || response.isBlank()) {
            return new ArrayList<>();
        }
        RealizacjaHistoriaResponse[] array = mapper.readValue(response, RealizacjaHistoriaResponse[].class);
        return new ArrayList<>(Arrays.asList(array));
    }

    public String extractErrorMessage(Exception ex) {
        if (ex == null || ex.getMessage() == null) {
            return "Wystąpił nieoczekiwany błąd komunikacji z serwerem.";
        }
        String raw = ex.getMessage();
        int braceIndex = raw.indexOf('{');
        if (braceIndex >= 0) {
            try {
                JsonNode node = mapper.readTree(raw.substring(braceIndex));
                if (node.has("error")) {
                    return node.get("error").asText();
                }
                if (node.has("message")) {
                    return node.get("message").asText();
                }
            } catch (Exception ignored) {
                // fallback to raw message
            }
        }
        return raw;
    }
}
