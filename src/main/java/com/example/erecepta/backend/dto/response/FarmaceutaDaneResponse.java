package com.example.erecepta.backend.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class FarmaceutaDaneResponse {
    private Integer idFarmaceuty;
    private String imie;
    private String nazwisko;
    private Integer nrPzw;
    private Integer idApteki;
    private String adresApteki;
    private String telefonApteki;

    public Integer getIdFarmaceuty() { return idFarmaceuty; }
    public void setIdFarmaceuty(Integer idFarmaceuty) { this.idFarmaceuty = idFarmaceuty; }

    public String getImie() { return imie; }
    public void setImie(String imie) { this.imie = imie; }

    public String getNazwisko() { return nazwisko; }
    public void setNazwisko(String nazwisko) { this.nazwisko = nazwisko; }

    public Integer getNrPzw() { return nrPzw; }
    public void setNrPzw(Integer nrPzw) { this.nrPzw = nrPzw; }

    public Integer getIdApteki() { return idApteki; }
    public void setIdApteki(Integer idApteki) { this.idApteki = idApteki; }

    public String getAdresApteki() { return adresApteki; }
    public void setAdresApteki(String adresApteki) { this.adresApteki = adresApteki; }

    public String getTelefonApteki() { return telefonApteki; }
    public void setTelefonApteki(String telefonApteki) { this.telefonApteki = telefonApteki; }
}
