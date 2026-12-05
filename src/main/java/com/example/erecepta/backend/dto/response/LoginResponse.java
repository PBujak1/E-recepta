package com.example.erecepta.backend.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class LoginResponse {
    private String imie;
    private String nazwisko;
    private Integer id;
    private Integer idApteki;

    public void setImie(String imie) {
        this.imie = imie;
    }

    public void setNazwisko(String nazwisko) {
        this.nazwisko = nazwisko;
    }

    public String getImie() { return imie; }

    public String getNazwisko() { return nazwisko; }

    public Integer getId() { return id; }

    public void setId(Integer id) { this.id = id; }

    public Integer getIdApteki() { return idApteki; }

    public void setIdApteki(Integer idApteki) { this.idApteki = idApteki; }
}
