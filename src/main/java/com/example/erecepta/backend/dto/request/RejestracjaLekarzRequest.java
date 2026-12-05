package com.example.erecepta.backend.dto.request;

public class RejestracjaLekarzRequest {
    private String imie;
    private String nazwisko;
    private Integer nrPzw;
    private String pesel;
    private String adres;
    private String numerTelefonu;
    private String email;
    private Integer wiek;
    private String plec;
    private Integer idSpecjalizacji;
    private String specjalizacja;
    private String opis;

    public RejestracjaLekarzRequest() {
    }

    public String getImie() { return imie; }
    public void setImie(String imie) { this.imie = imie; }

    public String getNazwisko() { return nazwisko; }
    public void setNazwisko(String nazwisko) { this.nazwisko = nazwisko; }

    public Integer getNrPzw() { return nrPzw; }
    public void setNrPzw(Integer nrPzw) { this.nrPzw = nrPzw; }

    public String getPesel() { return pesel; }
    public void setPesel(String pesel) { this.pesel = pesel; }

    public String getAdres() { return adres; }
    public void setAdres(String adres) { this.adres = adres; }

    public String getNumerTelefonu() { return numerTelefonu; }
    public void setNumerTelefonu(String numerTelefonu) { this.numerTelefonu = numerTelefonu; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Integer getWiek() { return wiek; }
    public void setWiek(Integer wiek) { this.wiek = wiek; }

    public String getPlec() { return plec; }
    public void setPlec(String plec) { this.plec = plec; }

    public Integer getIdSpecjalizacji() { return idSpecjalizacji; }
    public void setIdSpecjalizacji(Integer idSpecjalizacji) { this.idSpecjalizacji = idSpecjalizacji; }

    public String getSpecjalizacja() { return specjalizacja; }
    public void setSpecjalizacja(String specjalizacja) { this.specjalizacja = specjalizacja; }

    public String getOpis() { return opis; }
    public void setOpis(String opis) { this.opis = opis; }
}
