package com.example.erecepta.backend.dto.request;

public class LoginRequest {

    private String nazwisko;
    private String PESEL;
    private String nrPzw;

    public LoginRequest() {
    }

    public LoginRequest(String nazwisko, String PESEL) {
        this.nazwisko = nazwisko;
        this.PESEL = PESEL;
    }

    public String getNazwisko() {
        return nazwisko;
    }

    public void setNazwisko(String nazwisko) {
        this.nazwisko = nazwisko;
    }

    public String getPESEL() {
        return PESEL;
    }

    public void setPESEL(String PESEL) {
        this.PESEL = PESEL;
    }

    public String getNrPzw() {
        return nrPzw;
    }

    public void setNrPzw(String nrPzw) {
        this.nrPzw = nrPzw;
    }
}
