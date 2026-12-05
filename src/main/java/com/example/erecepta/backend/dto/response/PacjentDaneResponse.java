package com.example.erecepta.backend.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class PacjentDaneResponse {
    String imie;
    String nazwisko;
    String pesel;
    String plec;
    Integer wiek;
    String adres;
    Integer numerTelefonu;
    String email;
    private List<WizytyResponse> wizyty;
    private List<String> alergie;

    public PacjentDaneResponse() {
    }

    public PacjentDaneResponse(String imie, String nazwisko, String pesel, Integer wiek, String plec, String adres, List<WizytyResponse> wizyty, List<String> alergie) {
        this.imie = imie;
        this.nazwisko = nazwisko;
        this.pesel = pesel;
        this.wiek = wiek;
        this.plec = plec;
        this.adres = adres;
        this.wizyty = wizyty;
        this.alergie = alergie;
    }

    public String getImie() {
        return imie;
    }

    public void setImie(String imie) {
        this.imie = imie;
    }

    public String getNazwisko() {
        return nazwisko;
    }

    public void setNazwisko(String nazwisko) {
        this.nazwisko = nazwisko;
    }

    public String getPesel() {
        return pesel;
    }

    public void setPesel(String pesel) {
        this.pesel = pesel;
    }

    public String getPlec() {
        return plec;
    }

    public void setPlec(String plec) {
        this.plec = plec;
    }

    public Integer getWiek() {
        return wiek;
    }

    public void setWiek(Integer wiek) {
        this.wiek = wiek;
    }

    public String getAdres() {
        return adres;
    }

    public void setAdres(String adres) {
        this.adres = adres;
    }

    public List<String> getAlergie() {
        return alergie;
    }

    public void setAlergie(List<String> alergie) {
        this.alergie = alergie;
    }

    public List<WizytyResponse> getWizyty() {
        return wizyty;
    }

    public void setWizyty(List<WizytyResponse> wizyty) {
        this.wizyty = wizyty;
    }

    public Integer getNumerTelefonu() {
        return numerTelefonu;
    }

    public void setNumerTelefonu(Integer numerTelefonu) {
        this.numerTelefonu = numerTelefonu;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
