package com.example.erecepta.backend.dto.request;

public class ProsbaEReceptaRequest {
    private Integer idLekarza;
    private String opisObjawow;

    public ProsbaEReceptaRequest() {
    }

    public ProsbaEReceptaRequest(Integer idLekarza, String opisObjawow) {
        this.idLekarza = idLekarza;
        this.opisObjawow = opisObjawow;
    }

    public Integer getIdLekarza() {
        return idLekarza;
    }

    public void setIdLekarza(Integer idLekarza) {
        this.idLekarza = idLekarza;
    }

    public String getOpisObjawow() {
        return opisObjawow;
    }

    public void setOpisObjawow(String opisObjawow) {
        this.opisObjawow = opisObjawow;
    }
}
