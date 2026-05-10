package com.oct.votazionev3.Model.Squadra.ExternalClassifica;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Map;

/**
 * DTO che mappa la risposta dell'API esterna /admin/getclassifica.
 * Rappresenta una squadra con i relativi punteggi dall'altra piattaforma.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class ControlSquadraDTO {

    @JsonProperty("username")
    private String squadra;

    @JsonProperty("realname")
    private String realName;

    @JsonProperty("hasUploaded")
    private boolean hasUploaded;

    @JsonProperty("path")
    private String pathFoto;

    @JsonProperty("hasVoted")
    private boolean hasVoted;

    private String istituto;

    private Map<String, Float> votiGiudici;

    @JsonProperty("totaleDaSquadre")
    private int countVotiSquadre;

    @JsonProperty("mediaGiudici")
    private float mediaGiudici;

    public ControlSquadraDTO() {}

    public String getSquadra() {
        return squadra;
    }

    public void setSquadra(String squadra) {
        this.squadra = squadra;
    }

    public String getRealName() {
        return realName;
    }

    public void setRealName(String realName) {
        this.realName = realName;
    }

    public boolean isHasUploaded() {
        return hasUploaded;
    }

    public void setHasUploaded(boolean hasUploaded) {
        this.hasUploaded = hasUploaded;
    }

    public String getPathFoto() {
        return pathFoto;
    }

    public void setPathFoto(String pathFoto) {
        this.pathFoto = pathFoto;
    }

    public boolean isHasVoted() {
        return hasVoted;
    }

    public void setHasVoted(boolean hasVoted) {
        this.hasVoted = hasVoted;
    }

    public String getIstituto() {
        return istituto;
    }

    public void setIstituto(String istituto) {
        this.istituto = istituto;
    }

    public Map<String, Float> getVotiGiudici() {
        return votiGiudici;
    }

    public void setVotiGiudici(Map<String, Float> votiGiudici) {
        this.votiGiudici = votiGiudici;
    }

    public int getCountVotiSquadre() {
        return countVotiSquadre;
    }

    public void setCountVotiSquadre(int countVotiSquadre) {
        this.countVotiSquadre = countVotiSquadre;
    }

    public float getMediaGiudici() {
        return mediaGiudici;
    }

    public void setMediaGiudici(float mediaGiudici) {
        this.mediaGiudici = mediaGiudici;
    }

    /**
     * Calcola il punteggio totale dei giudici (somma grezza di tutti i voti).
     */
    public float getTotaleVotiGiudici() {
        if (votiGiudici == null || votiGiudici.isEmpty()) return 0f;
        return (float) votiGiudici.values().stream()
                .mapToDouble(Float::doubleValue)
                .sum();
    }

    /**
     * Calcola il punteggio complessivo dall'altra piattaforma
     * (somma grezza voti giudici + voti da squadre).
     */
    public float getPunteggioTotaleEsterno() {
        return getTotaleVotiGiudici() + countVotiSquadre;
    }

    @Override
    public String toString() {
        return "ControlSquadraDTO{" +
                "squadra='" + squadra + '\'' +
                ", realName='" + realName + '\'' +
                ", istituto='" + istituto + '\'' +
                ", votiGiudici=" + votiGiudici +
                ", countVotiSquadre=" + countVotiSquadre +
                ", mediaGiudici=" + mediaGiudici +
                '}';
    }
}
