package com.example.erecepta.backend.client;

import com.example.erecepta.backend.dto.request.PacjentAktualizacjaRequest;
import com.example.erecepta.backend.dto.request.ProsbaEReceptaRequest;
import com.example.erecepta.backend.dto.response.DawkowanieResponse;
import com.example.erecepta.backend.dto.response.LekarzResponse;
import com.example.erecepta.backend.dto.response.PacjentFullResponse;
import com.example.erecepta.backend.dto.response.ProsbaEReceptaResponse;
import com.example.erecepta.backend.dto.response.ReceptaFarmaceutaResponse;
import com.example.erecepta.backend.dto.response.WizytyResponse;
import com.example.erecepta.backend.dto.response.PacjentLekarzResponse;
import com.example.erecepta.backend.dto.response.WizytaPacjentaResponse;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class PacjentController {

    private final ApiClient apiClient = new ApiClient();
    private final ObjectMapper mapper;

    public PacjentController() {
        this.mapper = new ObjectMapper();
    }

    public List<WizytaPacjentaResponse> getWizytyPacjenta(String pesel) throws Exception {
        String response = apiClient.get("/pacjent/" + pesel + "/wizyty");
        WizytaPacjentaResponse[] wizyty = mapper.readValue(
                response,
                WizytaPacjentaResponse[].class
        );
        return Arrays.asList(wizyty);
    }

    public List<PacjentLekarzResponse> getLekarzePacjenta(String pesel) throws Exception {
        String response = apiClient.get("/pacjent/" + pesel + "/lekarzePacjenta");
        PacjentLekarzResponse[] lekarze = mapper.readValue(
                response,
                PacjentLekarzResponse[].class
        );
        return Arrays.stream(lekarze)
                .map(lekarz -> new PacjentLekarzResponse(
                        lekarz.getImieLekarza() + " " + lekarz.getNazwiskoLekarza()
                ))
                .toList();
    }

    public List<DawkowanieResponse> getRecepty(String pesel) throws Exception {
        String response = apiClient.get("/pacjent/" + pesel + "/dawkowanie");
        DawkowanieResponse[] dawkowanie = mapper.readValue(
                response,
                DawkowanieResponse[].class
        );
        return Arrays.stream(dawkowanie)
                .map(dawkowanieResponse -> new DawkowanieResponse(
                        dawkowanieResponse.getNazwaLeku(),
                        dawkowanieResponse.getLiczbaOpakowan(),
                        dawkowanieResponse.getDawkowanie()
                ))
                .toList();
    }

    public List<WizytyResponse> getHistoriaPacjenta(String pesel) throws Exception {
        String response = apiClient.get("/pacjent/" + pesel + "/historia");
        WizytyResponse[] historiaPacjenta = mapper.readValue(
                response,
                WizytyResponse[].class
        );
        return Arrays.stream(historiaPacjenta)
                .map(historia -> new WizytyResponse(
                        historia.getDataWizyty(),
                        historia.getNazwaLekarza(),
                        historia.getNazwaPacjenta(),
                        historia.getNrRecepty()
                ))
                .toList();
    }

    public List<WizytyResponse> getNadchodzaceWizyty(String pesel) throws Exception {
        String response = apiClient.get("/pacjent/" + pesel + "/nadchodzaceWizyty");
        WizytyResponse[] historiaPacjenta = mapper.readValue(
                response,
                WizytyResponse[].class
        );
        return Arrays.stream(historiaPacjenta)
                .map(historia -> new WizytyResponse(
                        historia.getDataWizyty(),
                        historia.getNazwaLekarza(),
                        historia.getNazwaPacjenta(),
                        historia.getNrRecepty()
                ))
                .toList();
    }

    public PacjentFullResponse getDanePacjenta(String pesel) throws Exception {
        String response = apiClient.get("/pacjent/" + pesel);
        return mapper.readValue(response, PacjentFullResponse.class);
    }

    public PacjentFullResponse aktualizujDanePacjenta(String pesel, PacjentAktualizacjaRequest request) throws Exception {
        String json = mapper.writeValueAsString(request);
        String response = apiClient.patch("/pacjent/" + pesel + "/aktualizuj", json);
        return mapper.readValue(response, PacjentFullResponse.class);
    }

    public List<String> getAlergie(String pesel) throws Exception {
        String response = apiClient.get("/pacjent/" + pesel + "/alergie");
        String[] arr = mapper.readValue(response, String[].class);
        return new ArrayList<>(Arrays.asList(arr));
    }

    public List<String> dodajAlergie(String pesel, String nazwa) throws Exception {
        String json = mapper.writeValueAsString(Map.of("nazwa", nazwa));
        String response = apiClient.post("/pacjent/" + pesel + "/alergie", json);
        String[] arr = mapper.readValue(response, String[].class);
        return new ArrayList<>(Arrays.asList(arr));
    }

    public List<String> usunAlergie(String pesel, String nazwa) throws Exception {
        String encoded = URLEncoder.encode(nazwa, StandardCharsets.UTF_8);
        String response = apiClient.delete("/pacjent/" + pesel + "/alergie?nazwa=" + encoded);
        String[] arr = mapper.readValue(response, String[].class);
        return new ArrayList<>(Arrays.asList(arr));
    }

    public List<ReceptaFarmaceutaResponse> getPelneReceptyPacjenta(String pesel) throws Exception {
        String response = apiClient.get("/pacjent/" + pesel + "/recepty");
        if (response == null || response.isBlank()) {
            return new ArrayList<>();
        }
        ReceptaFarmaceutaResponse[] arr = mapper.readValue(response, ReceptaFarmaceutaResponse[].class);
        return new ArrayList<>(Arrays.asList(arr));
    }

    public byte[] pobierzPdfRecepty(Integer idRecepty) throws Exception {
        return apiClient.getBytes("/pacjent/recepty/" + idRecepty + "/pdf");
    }

    public List<LekarzResponse> getWszyscyLekarze() throws Exception {
        String response = apiClient.get("/pacjent/lekarze");
        if (response == null || response.isBlank()) {
            return new ArrayList<>();
        }
        LekarzResponse[] arr = mapper.readValue(response, LekarzResponse[].class);
        return new ArrayList<>(Arrays.asList(arr));
    }

    public ProsbaEReceptaResponse wyslijProsbeORecepte(String pesel, Integer idLekarza, String opisObjawow) throws Exception {
        String json = mapper.writeValueAsString(new ProsbaEReceptaRequest(idLekarza, opisObjawow));
        String response = apiClient.post("/pacjent/" + pesel + "/prosby", json);
        return mapper.readValue(response, ProsbaEReceptaResponse.class);
    }

    public List<ProsbaEReceptaResponse> getProsbyPacjenta(String pesel) throws Exception {
        String response = apiClient.get("/pacjent/" + pesel + "/prosby");
        if (response == null || response.isBlank()) {
            return new ArrayList<>();
        }
        ProsbaEReceptaResponse[] arr = mapper.readValue(response, ProsbaEReceptaResponse[].class);
        return new ArrayList<>(Arrays.asList(arr));
    }
}