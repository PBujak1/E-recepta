package com.example.erecepta.backend.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class RealizacjaHistoriaResponse {
    private Integer idRealizacji;
    private Integer idRecepty;
    private String kodDostepu;
    private String dataRealizacji;
    private String statusRecepty;
    private String pacjent;
    private String peselPacjenta;
    private String adresApteki;
    private String lekiPodsumowanie;

    public Integer getIdRealizacji() { return idRealizacji; }
    public void setIdRealizacji(Integer idRealizacji) { this.idRealizacji = idRealizacji; }

    public Integer getIdRecepty() { return idRecepty; }
    public void setIdRecepty(Integer idRecepty) { this.idRecepty = idRecepty; }

    public String getKodDostepu() { return kodDostepu; }
    public void setKodDostepu(String kodDostepu) { this.kodDostepu = kodDostepu; }

    public String getDataRealizacji() { return dataRealizacji; }
    public void setDataRealizacji(String dataRealizacji) { this.dataRealizacji = dataRealizacji; }

    public String getStatusRecepty() { return statusRecepty; }
    public void setStatusRecepty(String statusRecepty) { this.statusRecepty = statusRecepty; }

    public String getPacjent() { return pacjent; }
    public void setPacjent(String pacjent) { this.pacjent = pacjent; }

    public String getPeselPacjenta() { return peselPacjenta; }
    public void setPeselPacjenta(String peselPacjenta) { this.peselPacjenta = peselPacjenta; }

    public String getAdresApteki() { return adresApteki; }
    public void setAdresApteki(String adresApteki) { this.adresApteki = adresApteki; }

    public String getLekiPodsumowanie() { return lekiPodsumowanie; }
    public void setLekiPodsumowanie(String lekiPodsumowanie) { this.lekiPodsumowanie = lekiPodsumowanie; }
}
