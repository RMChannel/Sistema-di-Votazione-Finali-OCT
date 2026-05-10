package com.oct.votazionev3.Controller.Voti;

public class Metrica {
    private final float startValue;
    private final float finalValue;
    private final float step;
    private final String nome;
    private final String descrizione;

    public Metrica(float startValue, float finalValue, float step, String nome, String descrizione) {
        this.startValue = startValue;
        this.finalValue = finalValue;
        this.step = step;
        this.nome = nome;
        this.descrizione = descrizione;
    }

    public float getStartValue() {
        return startValue;
    }
    public float getFinalValue() {
        return finalValue;
    }
    public float getStep() {
        return step;
    }
    public String getNome() {
        return nome;
    }

    public String getDescrizione() {
        return descrizione;
    }
}
