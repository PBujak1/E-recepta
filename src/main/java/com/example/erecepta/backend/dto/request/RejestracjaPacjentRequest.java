package com.example.erecepta.backend.dto.request;

import java.util.List;

public class RejestracjaPacjentRequest {
    private String imie;
    private String nazwisko;
    private String pesel;
    private Integer wiek;
    private String plec;
    private String numerTelefonu;
    private String email;
    private String adres;
    private List<String> alergie;

    public RejestracjaPacjentRequest() {
    }

    public RejestracjaPacjentRequest(String imie, String nazwisko, String pesel, Integer wiek,
                                     String plec, String numerTelefonu, String email, String adres,
                                     List<String> alergie) {
        this.imie = imie;
        this.nazwisko = nazwisko;
        this.pesel = pesel;
        this.wiek = wiek;
        this.plec = plec;
        this.numerTelefonu = numerTelefonu;
        this.email = email;
        this.adres = adres;
        this.alergie = alergie;
    }

    public String getImie() { return imie; }
    public void setImie(String imie) { this.imie = imie; }

    public String getNazwisko() { return nazwisko; }
    public void setNazwisko(String nazwisko) { this.nazwisko = nazwisko; }

    public String getPesel() { return pesel; }
    public void setPesel(String pesel) { this.pesel = pesel; }

    public Integer getWiek() { return wiek; }
    public void setWiek(Integer wiek) { this.wiek = wiek; }

    public String getPlec() { return plec; }
    public void setPlec(String plec) { this.plec = plec; }

    public String getNumerTelefonu() { return numerTelefonu; }
    public void setNumerTelefonu(String numerTelefonu) { this.numerTelefonu = numerTelefonu; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getAdres() { return adres; }
    public void setAdres(String adres) { this.adres = adres; }

    public List<String> getAlergie() { return alergie; }
    public void setAlergie(List<String> alergie) { this.alergie = alergie; }
}
