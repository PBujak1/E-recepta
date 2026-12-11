package com.example.erecepta.backend.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ProsbaEReceptaResponse {
    private Integer idProsby;
    private Integer idPacjenta;
    private String peselPacjenta;
    private String imiePacjenta;
    private String nazwiskoPacjenta;
    private Integer idLekarza;
    private String imieLekarza;
    private String nazwiskoLekarza;
    private String specjalizacjaLekarza;
    private String opisObjawow;
    private String dataZgloszenia;
    private String status;

    public Integer getIdProsby() { return idProsby; }
    public void setIdProsby(Integer idProsby) { this.idProsby = idProsby; }

    public Integer getIdPacjenta() { return idPacjenta; }
    public void setIdPacjenta(Integer idPacjenta) { this.idPacjenta = idPacjenta; }

    public String getPeselPacjenta() { return peselPacjenta; }
    public void setPeselPacjenta(String peselPacjenta) { this.peselPacjenta = peselPacjenta; }

    public String getImiePacjenta() { return imiePacjenta; }
    public void setImiePacjenta(String imiePacjenta) { this.imiePacjenta = imiePacjenta; }

    public String getNazwiskoPacjenta() { return nazwiskoPacjenta; }
    public void setNazwiskoPacjenta(String nazwiskoPacjenta) { this.nazwiskoPacjenta = nazwiskoPacjenta; }

    public Integer getIdLekarza() { return idLekarza; }
    public void setIdLekarza(Integer idLekarza) { this.idLekarza = idLekarza; }

    public String getImieLekarza() { return imieLekarza; }
    public void setImieLekarza(String imieLekarza) { this.imieLekarza = imieLekarza; }

    public String getNazwiskoLekarza() { return nazwiskoLekarza; }
    public void setNazwiskoLekarza(String nazwiskoLekarza) { this.nazwiskoLekarza = nazwiskoLekarza; }

    public String getSpecjalizacjaLekarza() { return specjalizacjaLekarza; }
    public void setSpecjalizacjaLekarza(String specjalizacjaLekarza) { this.specjalizacjaLekarza = specjalizacjaLekarza; }

    public String getOpisObjawow() { return opisObjawow; }
    public void setOpisObjawow(String opisObjawow) { this.opisObjawow = opisObjawow; }

    public String getDataZgloszenia() { return dataZgloszenia; }
    public void setDataZgloszenia(String dataZgloszenia) { this.dataZgloszenia = dataZgloszenia; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
