package com.example.erecepta.backend.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AptekaResponse {
    private Integer idApteki;
    private String adres;
    private String numerTelefonu;

    public Integer getIdApteki() { return idApteki; }
    public void setIdApteki(Integer idApteki) { this.idApteki = idApteki; }

    public String getAdres() { return adres; }
    public void setAdres(String adres) { this.adres = adres; }

    public String getNumerTelefonu() { return numerTelefonu; }
    public void setNumerTelefonu(String numerTelefonu) { this.numerTelefonu = numerTelefonu; }

    @Override
    public String toString() {
        return "#" + idApteki + " — " + adres + (numerTelefonu != null ? " (tel. " + numerTelefonu + ")" : "");
    }
}
