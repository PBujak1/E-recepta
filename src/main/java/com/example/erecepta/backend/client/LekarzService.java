package com.example.erecepta.backend.client;

import com.example.erecepta.backend.dto.request.LekarzDaneRequest;
import com.example.erecepta.backend.dto.request.PacjentAktualizacjaRequest;
import com.example.erecepta.backend.dto.request.ReceptaRequest;
import com.example.erecepta.backend.dto.request.ReceptaZbiorczaRequest;
import com.example.erecepta.backend.dto.request.RejestracjaPacjentRequest;
import com.example.erecepta.backend.dto.response.*;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class LekarzService {

    private final ApiClient apiClient = new ApiClient();
    private final ObjectMapper mapper = new ObjectMapper();

    public LekarzService() {
    }

    public PacjentDaneResponse szukajDanePacjenta(String pesel) throws Exception {
        String response = apiClient.get("/lekarz/" + pesel + "/danePacjenta");

        return mapper.readValue(
                response,
                PacjentDaneResponse.class
        );
    }

    public LekarzDaneResponse getDaneLekarza(String pesel) throws Exception {
        String response = apiClient.get("/lekarz/" + pesel + "/dane");
        String trimmed = response.trim();

        if (trimmed.startsWith("[")) {
            LekarzDaneResponse[] lekarze = mapper.readValue(trimmed, LekarzDaneResponse[].class);
            return lekarze.length > 0 ? lekarze[0] : new LekarzDaneResponse();
        } else {
            return mapper.readValue(trimmed, LekarzDaneResponse.class);
        }
    }

    /**
     * Wyszukuje lekarza po frazie (imię + nazwisko) i zwraca jego pełne dane.
     * Używane przy wyborze lekarza w formularzu nowej wizyty.
     */
    public LekarzDaneResponse getDaneLekarzaByFraza(String fraza) throws Exception {
        String encoded = URLEncoder.encode(fraza, StandardCharsets.UTF_8);
        String response = apiClient.get("/pacjent/lekarze/szukaj?fraza=" + encoded + "&limit=1");
        String trimmed = response.trim();

        if (trimmed.startsWith("[")) {
            LekarzResponse[] lekarze = mapper.readValue(trimmed, LekarzResponse[].class);
            if (lekarze.length == 0) return new LekarzDaneResponse();
            LekarzResponse l = lekarze[0];
            LekarzDaneResponse dane = new LekarzDaneResponse();
            dane.setImie(l.getImie());
            dane.setNazwisko(l.getNazwisko());
            dane.setNrPzw(l.getNrPzw());
            dane.setEmail(l.getEmail());
            dane.setNumerTelefonu(l.getNumerTelefonu());
            dane.setOpis(l.getOpis());
            dane.setPesel(l.getPesel());
            return dane;
        } else if (trimmed.startsWith("{")) {
            LekarzResponse l = mapper.readValue(trimmed, LekarzResponse.class);
            LekarzDaneResponse dane = new LekarzDaneResponse();
            dane.setImie(l.getImie());
            dane.setNazwisko(l.getNazwisko());
            dane.setNrPzw(l.getNrPzw());
            dane.setEmail(l.getEmail());
            dane.setNumerTelefonu(l.getNumerTelefonu());
            dane.setOpis(l.getOpis());
            dane.setPesel(l.getPesel());
            return dane;
        }
        return new LekarzDaneResponse();
    }

    public String getIdLekarza(String pesel) throws Exception {
        try {
            String response = apiClient.get("/lekarz/" + pesel + "/id");
            String trimmed = response.trim();
            if (trimmed.startsWith("{")) {
                LekarzDaneResponse resp = mapper.readValue(trimmed, LekarzDaneResponse.class);
                return resp.getIdLekarza() != null ? resp.getIdLekarza() : "";
            }
            if (trimmed.startsWith("\"") && trimmed.endsWith("\"")) {
                return trimmed.substring(1, trimmed.length() - 1);
            }
            return trimmed;
        } catch (Exception e) {
            LekarzDaneResponse dane = getDaneLekarza(pesel);
            return dane != null && dane.getIdLekarza() != null ? dane.getIdLekarza() : "";
        }
    }

    public List<ReceptaResponse> getRecepty(String idLekarza) throws Exception {
        String response = apiClient.get("/lekarz/" + idLekarza + "/recepty");
        if (response == null || response.isBlank()) {
            return new ArrayList<>();
        }
        String trimmed = response.trim();

        if (trimmed.startsWith("[")) {
            ReceptaResponse[] array = mapper.readValue(trimmed, ReceptaResponse[].class);
            return new ArrayList<>(Arrays.asList(array));
        } else if (trimmed.startsWith("{")) {
            ReceptaResponse single = mapper.readValue(trimmed, ReceptaResponse.class);
            return new ArrayList<>(List.of(single));
        } else {
            return new ArrayList<>();
        }
    }

    public String getReceptyString(String idLekarza) throws Exception {
        List<ReceptaResponse> recepty = getRecepty(idLekarza);
        StringBuilder sb = new StringBuilder();
        for (ReceptaResponse r : recepty) {
            sb.append(r.formatRow()).append("\n");
        }
        return sb.toString();
    }

    public List<WizytyResponse> getHistoria(String idLekarza) throws Exception {
        String response = apiClient.get("/lekarz/" + idLekarza + "/historia");
        String trimmed = response.trim();

        if (trimmed.startsWith("[")) {
            WizytyResponse[] array = mapper.readValue(trimmed, WizytyResponse[].class);
            return new ArrayList<>(Arrays.asList(array));
        } else if (trimmed.startsWith("{")) {
            WizytyResponse single = mapper.readValue(trimmed, WizytyResponse.class);
            return List.of(single);
        } else {
            return List.of(new WizytyResponse(trimmed, "", "", ""));
        }
    }

    public List<LekarzResponse> szukajLekarzy(String fraza) throws Exception {
        String encoded = URLEncoder.encode(fraza, StandardCharsets.UTF_8);
        String response = apiClient.get("/pacjent/lekarze/szukaj?fraza=" + encoded + "&limit=10");
        LekarzResponse[] lekarze = mapper.readValue(response, LekarzResponse[].class);

        return Arrays.stream(lekarze)
                .map(lekarzResponse -> new LekarzResponse(
                        lekarzResponse.getImie(),
                        lekarzResponse.getNazwisko()))
                .toList();
    }

    public List<LekarzResponse> getSpecjalizacja(String fraza) throws Exception {
        String encoded = URLEncoder.encode(fraza, StandardCharsets.UTF_8);
        String response = apiClient.get("/pacjent/lekarze/specjalizacja/szukaj?fraza=" + encoded + "&limit=10");
        LekarzResponse[] lekarze = mapper.readValue(response, LekarzResponse[].class);

        return Arrays.stream(lekarze)
                .map(lekarzResponse -> new LekarzResponse(
                        lekarzResponse.getSpecjalizacja()))
                .toList();
    }

    public void aktualizujDaneLekarza(String pesel, LekarzDaneRequest request) throws Exception {
        String json = mapper.writeValueAsString(request);
        apiClient.patch("/lekarz/" + pesel + "/aktualizuj", json);
    }

    public ReceptaFarmaceutaResponse dodajRecepte(String pesel, ReceptaRequest request) throws Exception {
        String json = mapper.writeValueAsString(request);
        System.out.println("WYSYŁANY JSON: " + json);
        String response = apiClient.put("/lekarz/" + pesel + "/dodajRecepte", json);
        return mapper.readValue(response, ReceptaFarmaceutaResponse.class);
    }

    public ReceptaFarmaceutaResponse dodajRecepte(String pesel, ReceptaZbiorczaRequest request) throws Exception {
        String json = mapper.writeValueAsString(request);
        System.out.println("WYSYŁANY JSON: " + json);
        String response = apiClient.put("/lekarz/" + pesel + "/dodajRecepte", json);
        return mapper.readValue(response, ReceptaFarmaceutaResponse.class);
    }

    public List<String> szukajLekow(String fraza) throws Exception {
        String encoded = URLEncoder.encode(fraza != null ? fraza.trim() : "", StandardCharsets.UTF_8);
        String response = apiClient.get("/lekarz/leki?fraza=" + encoded + "&limit=15");
        if (response == null || response.isBlank()) {
            return new ArrayList<>();
        }
        String[] arr = mapper.readValue(response, String[].class);
        return new ArrayList<>(Arrays.asList(arr));
    }

    public ReceptaFarmaceutaResponse getSzczegolyRecepty(Integer idRecepty) throws Exception {
        String response = apiClient.get("/lekarz/recepty/" + idRecepty);
        return mapper.readValue(response, ReceptaFarmaceutaResponse.class);
    }

    public byte[] pobierzPdfRecepty(Integer idRecepty) throws Exception {
        return apiClient.getBytes("/lekarz/recepty/" + idRecepty + "/pdf");
    }

    public List<ReceptaFarmaceutaResponse> getPelneReceptyLekarza(String idLekarza) throws Exception {
        String response = apiClient.get("/lekarz/" + idLekarza + "/recepty/szczegoly");
        if (response == null || response.isBlank()) {
            return new ArrayList<>();
        }
        ReceptaFarmaceutaResponse[] array = mapper.readValue(response, ReceptaFarmaceutaResponse[].class);
        return new ArrayList<>(Arrays.asList(array));
    }

    public ReceptaFarmaceutaResponse anulujRecepte(Integer idRecepty, Integer idLekarza) throws Exception {
        String endpoint = "/lekarz/recepty/" + idRecepty + "/anuluj"
                + (idLekarza != null ? "?idLekarza=" + idLekarza : "");
        String response = apiClient.patch(endpoint, "");
        return mapper.readValue(response, ReceptaFarmaceutaResponse.class);
    }

    public PacjentFullResponse dodajPacjenta(RejestracjaPacjentRequest request) throws Exception {
        String json = mapper.writeValueAsString(request);
        String response = apiClient.post("/lekarz/pacjent", json);
        return mapper.readValue(response, PacjentFullResponse.class);
    }

    public PacjentFullResponse aktualizujDanePacjenta(String pesel, PacjentAktualizacjaRequest request) throws Exception {
        String json = mapper.writeValueAsString(request);
        String response = apiClient.patch("/lekarz/" + pesel + "/danePacjenta", json);
        return mapper.readValue(response, PacjentFullResponse.class);
    }

    public List<String> dodajAlergiePacjenta(String pesel, String nazwa) throws Exception {
        String json = mapper.writeValueAsString(java.util.Map.of("nazwa", nazwa));
        String response = apiClient.post("/lekarz/" + pesel + "/alergie", json);
        String[] arr = mapper.readValue(response, String[].class);
        return new ArrayList<>(Arrays.asList(arr));
    }

    public List<String> usunAlergiePacjenta(String pesel, String nazwa) throws Exception {
        String encoded = URLEncoder.encode(nazwa, StandardCharsets.UTF_8);
        String response = apiClient.delete("/lekarz/" + pesel + "/alergie?nazwa=" + encoded);
        String[] arr = mapper.readValue(response, String[].class);
        return new ArrayList<>(Arrays.asList(arr));
    }

    public List<ProsbaEReceptaResponse> getProsbyLekarzaByPesel(String pesel) throws Exception {
        String response = apiClient.get("/lekarz/pesel/" + pesel + "/prosby");
        if (response == null || response.isBlank()) {
            return new ArrayList<>();
        }
        ProsbaEReceptaResponse[] arr = mapper.readValue(response, ProsbaEReceptaResponse[].class);
        return new ArrayList<>(Arrays.asList(arr));
    }

    public ProsbaEReceptaResponse zmienStatusProsby(Integer idProsby, String status) throws Exception {
        String encoded = URLEncoder.encode(status, StandardCharsets.UTF_8);
        String response = apiClient.patch("/lekarz/prosby/" + idProsby + "/status?status=" + encoded, "");
        return mapper.readValue(response, ProsbaEReceptaResponse.class);
    }
}
