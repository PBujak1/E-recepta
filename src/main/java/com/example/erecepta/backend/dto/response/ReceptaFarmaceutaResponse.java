package com.example.erecepta.backend.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ReceptaFarmaceutaResponse {
    private Integer idRecepty;
    private String kodDostepu;
    private String status;
    private String dataWystawienia;
    private String dataWaznosci;
    private boolean wygasla;
    private String imiePacjenta;
    private String nazwiskoPacjenta;
    private String peselPacjenta;
    private String imieLekarza;
    private String nazwiskoLekarza;
    private Integer nrPzwLekarza;
    private List<ReceptaPozycjaSzczegolyResponse> pozycje;

    public Integer getIdRecepty() { return idRecepty; }
    public void setIdRecepty(Integer idRecepty) { this.idRecepty = idRecepty; }

    public String getKodDostepu() { return kodDostepu; }
    public void setKodDostepu(String kodDostepu) { this.kodDostepu = kodDostepu; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getDataWystawienia() { return dataWystawienia; }
    public void setDataWystawienia(String dataWystawienia) { this.dataWystawienia = dataWystawienia; }

    public String getDataWaznosci() { return dataWaznosci; }
    public void setDataWaznosci(String dataWaznosci) { this.dataWaznosci = dataWaznosci; }

    public boolean isWygasla() { return wygasla; }
    public void setWygasla(boolean wygasla) { this.wygasla = wygasla; }

    public String getImiePacjenta() { return imiePacjenta; }
    public void setImiePacjenta(String imiePacjenta) { this.imiePacjenta = imiePacjenta; }

    public String getNazwiskoPacjenta() { return nazwiskoPacjenta; }
    public void setNazwiskoPacjenta(String nazwiskoPacjenta) { this.nazwiskoPacjenta = nazwiskoPacjenta; }

    public String getPeselPacjenta() { return peselPacjenta; }
    public void setPeselPacjenta(String peselPacjenta) { this.peselPacjenta = peselPacjenta; }

    public String getImieLekarza() { return imieLekarza; }
    public void setImieLekarza(String imieLekarza) { this.imieLekarza = imieLekarza; }

    public String getNazwiskoLekarza() { return nazwiskoLekarza; }
    public void setNazwiskoLekarza(String nazwiskoLekarza) { this.nazwiskoLekarza = nazwiskoLekarza; }

    public Integer getNrPzwLekarza() { return nrPzwLekarza; }
    public void setNrPzwLekarza(Integer nrPzwLekarza) { this.nrPzwLekarza = nrPzwLekarza; }

    public List<ReceptaPozycjaSzczegolyResponse> getPozycje() { return pozycje; }
    public void setPozycje(List<ReceptaPozycjaSzczegolyResponse> pozycje) { this.pozycje = pozycje; }
}
