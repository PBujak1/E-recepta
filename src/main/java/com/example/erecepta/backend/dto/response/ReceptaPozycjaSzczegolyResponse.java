package com.example.erecepta.backend.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ReceptaPozycjaSzczegolyResponse {
    private Integer idPozycji;
    private String nazwaLeku;
    private Integer liczbaOpakowan;
    private Integer wydaneOpakowania;
    private Integer pozostaloOpakowan;
    private String dawkowanie;
    private String odplatnosc;

    public Integer getIdPozycji() { return idPozycji; }
    public void setIdPozycji(Integer idPozycji) { this.idPozycji = idPozycji; }

    public String getNazwaLeku() { return nazwaLeku; }
    public void setNazwaLeku(String nazwaLeku) { this.nazwaLeku = nazwaLeku; }

    public Integer getLiczbaOpakowan() { return liczbaOpakowan; }
    public void setLiczbaOpakowan(Integer liczbaOpakowan) { this.liczbaOpakowan = liczbaOpakowan; }

    public Integer getWydaneOpakowania() { return wydaneOpakowania; }
    public void setWydaneOpakowania(Integer wydaneOpakowania) { this.wydaneOpakowania = wydaneOpakowania; }

    public Integer getPozostaloOpakowan() { return pozostaloOpakowan; }
    public void setPozostaloOpakowan(Integer pozostaloOpakowan) { this.pozostaloOpakowan = pozostaloOpakowan; }

    public String getDawkowanie() { return dawkowanie; }
    public void setDawkowanie(String dawkowanie) { this.dawkowanie = dawkowanie; }

    public String getOdplatnosc() { return odplatnosc; }
    public void setOdplatnosc(String odplatnosc) { this.odplatnosc = odplatnosc; }
}
