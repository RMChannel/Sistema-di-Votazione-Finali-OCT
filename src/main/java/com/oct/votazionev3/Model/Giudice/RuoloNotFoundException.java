package com.oct.votazionev3.Model.Giudice;

public class RuoloNotFoundException extends RuntimeException {
    public RuoloNotFoundException() {
        super("Ruolo non trovato");
    }
}
