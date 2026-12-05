package com.example.erecepta.backend.dto.request;

public class RealizacjaPozycjaRequest {
    private Integer idPozycji;
    private Integer iloscDoWydania;

    public RealizacjaPozycjaRequest() {
    }

    public RealizacjaPozycjaRequest(Integer idPozycji, Integer iloscDoWydania) {
        this.idPozycji = idPozycji;
        this.iloscDoWydania = iloscDoWydania;
    }

    public Integer getIdPozycji() {
        return idPozycji;
    }

    public void setIdPozycji(Integer idPozycji) {
        this.idPozycji = idPozycji;
    }

    public Integer getIloscDoWydania() {
        return iloscDoWydania;
    }

    public void setIloscDoWydania(Integer iloscDoWydania) {
        this.iloscDoWydania = iloscDoWydania;
    }
}
