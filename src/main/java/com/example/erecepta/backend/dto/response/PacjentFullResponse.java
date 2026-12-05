package com.example.erecepta.backend.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class PacjentFullResponse {
    private String imie;
    private String nazwisko;
    private Integer wiek;
    private String plec;
    private Integer numerTelefonu;
    private String email;
    private String adres;
    private String pesel;

    public String getImie() { return imie; }
    public void setImie(String imie) { this.imie = imie; }

    public String getNazwisko() { return nazwisko; }
    public void setNazwisko(String nazwisko) { this.nazwisko = nazwisko; }

    public Integer getWiek() { return wiek; }
    public void setWiek(Integer wiek) { this.wiek = wiek; }

    public String getPlec() { return plec; }
    public void setPlec(String plec) { this.plec = plec; }

    public Integer getNumerTelefonu() { return numerTelefonu; }
    public void setNumerTelefonu(Integer numerTelefonu) { this.numerTelefonu = numerTelefonu; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getAdres() { return adres; }
    public void setAdres(String adres) { this.adres = adres; }

    public String getPesel() { return pesel; }
    public void setPesel(String pesel) { this.pesel = pesel; }
}
