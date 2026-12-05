package com.example.erecepta.backend.dto.request;

public class PacjentAktualizacjaRequest {
    private String imie;
    private String nazwisko;
    private Integer wiek;
    private String plec;
    private String numerTelefonu;
    private String email;
    private String adres;

    public PacjentAktualizacjaRequest() {
    }

    public PacjentAktualizacjaRequest(String imie, String nazwisko, Integer wiek, String plec,
                                      String numerTelefonu, String email, String adres) {
        this.imie = imie;
        this.nazwisko = nazwisko;
        this.wiek = wiek;
        this.plec = plec;
        this.numerTelefonu = numerTelefonu;
        this.email = email;
        this.adres = adres;
    }

    public String getImie() { return imie; }
    public void setImie(String imie) { this.imie = imie; }

    public String getNazwisko() { return nazwisko; }
    public void setNazwisko(String nazwisko) { this.nazwisko = nazwisko; }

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
}
