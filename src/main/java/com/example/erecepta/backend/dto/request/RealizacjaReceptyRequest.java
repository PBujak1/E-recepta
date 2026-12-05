package com.example.erecepta.backend.dto.request;

import java.util.List;

public class RealizacjaReceptyRequest {
    private Integer idFarmaceuty;
    private List<RealizacjaPozycjaRequest> pozycje;

    public RealizacjaReceptyRequest() {
    }

    public RealizacjaReceptyRequest(Integer idFarmaceuty, List<RealizacjaPozycjaRequest> pozycje) {
        this.idFarmaceuty = idFarmaceuty;
        this.pozycje = pozycje;
    }

    public Integer getIdFarmaceuty() {
        return idFarmaceuty;
    }

    public void setIdFarmaceuty(Integer idFarmaceuty) {
        this.idFarmaceuty = idFarmaceuty;
    }

    public List<RealizacjaPozycjaRequest> getPozycje() {
        return pozycje;
    }

    public void setPozycje(List<RealizacjaPozycjaRequest> pozycje) {
        this.pozycje = pozycje;
    }
}
