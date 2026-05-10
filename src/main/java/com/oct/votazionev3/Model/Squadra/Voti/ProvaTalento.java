package com.oct.votazionev3.Model.Squadra.Voti;

import com.oct.votazionev3.Model.Giudice.GiudiceEntity;
import com.oct.votazionev3.Model.Squadra.SquadraEntity;
import jakarta.persistence.*;

@Entity
@Table(name = "voti_prova_talento")
public class ProvaTalento {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "squadra_id")
    private SquadraEntity squadra;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "giudice_username")
    private GiudiceEntity giudice;

    private int originalita;
    private int multidisciplinareita;
    private int tecnica;
    private int collaborazione;

    public ProvaTalento() {
        originalita = 0;
        multidisciplinareita = 0;
        tecnica = 0;
        collaborazione = 0;
    }

    public ProvaTalento(SquadraEntity squadra, GiudiceEntity giudice, int originalita, int multidisciplinareita, int tecnica, int collaborazione) {
        this.squadra = squadra;
        this.giudice = giudice;
        this.originalita = originalita;
        this.multidisciplinareita = multidisciplinareita;
        this.tecnica = tecnica;
        this.collaborazione = collaborazione;
    }

    public int getOriginalita() {
        return originalita;
    }

    public void setOriginalita(int originalita) {
        this.originalita = originalita;
    }

    public int getMultidisciplinareita() {
        return multidisciplinareita;
    }

    public void setMultidisciplinareita(int multidisciplinareita) {
        this.multidisciplinareita = multidisciplinareita;
    }

    public int getTecnica() {
        return tecnica;
    }

    public void setTecnica(int tecnica) {
        this.tecnica = tecnica;
    }

    public int getCollaborazione() {
        return collaborazione;
    }

    public void setCollaborazione(int collaborazione) {
        this.collaborazione = collaborazione;
    }

    public SquadraEntity getSquadra() {
        return squadra;
    }

    public GiudiceEntity getGiudice() {
        return giudice;
    }

    public float votoTotale() {
        return originalita+multidisciplinareita+tecnica+collaborazione;
    }

    @Override
    public String toString() {
        return "ProvaTalento{" +
                "squadra=" + squadra +
                ", giudice=" + giudice +
                ", originalita=" + originalita +
                ", multidisciplinareita=" + multidisciplinareita +
                ", tecnica=" + tecnica +
                ", collaborazione=" + collaborazione +
                '}';
    }
}
