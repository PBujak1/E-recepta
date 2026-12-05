package com.example.erecepta.backend.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class SpecjalizacjaResponse {
    private Integer idSpecjalizacji;
    private String specjalizacja;

    public Integer getIdSpecjalizacji() { return idSpecjalizacji; }
    public void setIdSpecjalizacji(Integer idSpecjalizacji) { this.idSpecjalizacji = idSpecjalizacji; }

    public String getSpecjalizacja() { return specjalizacja; }
    public void setSpecjalizacja(String specjalizacja) { this.specjalizacja = specjalizacja; }

    @Override
    public String toString() {
        return specjalizacja != null ? specjalizacja : "";
    }
}
