package com.oct.votazionev3.Controller.Admin.Gestione.Battle;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

public class EditRagazzoForm {
    @NotEmpty(message = "L'id non può essere vuoto")
    private String uuid;

    @NotEmpty(message = "Il nome non può essere vuoto")
    @Size(max = 50, message = "Il nome non può essere più lungo di 50 caratteri")
    private String nome;

    @NotEmpty(message = "Il cognome non può essere vuoto")
    @Size(max = 50, message = "Il cognome non può essere più lungo di 50 caratteri")
    private String cognome;

    @NotEmpty(message = "La categoria non può essere vuota")
    @Size(max = 50, message = "La categoria non può essere più lunga di 50 caratteri")
    private String categoria;

    @NotEmpty(message = "La squadra non può essere vuota")
    private String squadra;

    private boolean finale;

    public String getUuid() {
        return uuid;
    }

    public void setUuid(String uuid) {
        this.uuid = uuid;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCognome() {
        return cognome;
    }

    public void setCognome(String cognome) {
        this.cognome = cognome;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public String getSquadra() {
        return squadra;
    }

    public void setSquadra(String squadra) {
        this.squadra = squadra;
    }

    public void setFinale(boolean finale) {
        this.finale = finale;
    }

    public boolean isFinale() {
        return finale;
    }
}
