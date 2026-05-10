package com.oct.votazionev3.Model.Squadra.Voti;

import com.oct.votazionev3.Model.Giudice.GiudiceEntity;
import com.oct.votazionev3.Model.Squadra.SquadraEntity;
import jakarta.persistence.*;

@Entity
@Table(name = "voti_corto_popolare")
public class CortoPopolare {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "squadra_id")
    private SquadraEntity squadra;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "giudice_username")
    private GiudiceEntity giudice;

    private int voto;
    private int giorno;

    public CortoPopolare() {
        voto = 0;
        giorno = 0;
    }

    public CortoPopolare(SquadraEntity squadra, GiudiceEntity giudice, int voto, int giorno) {
        this.squadra = squadra;
        this.giudice = giudice;
        this.voto = voto;
        this.giorno = giorno;
    }

    public SquadraEntity getSquadra() {
        return squadra;
    }

    public GiudiceEntity getGiudice() {
        return giudice;
    }

    public int getVoto() {
        return voto;
    }

    public void setVoto(int voto) {
        this.voto = voto;
    }

    public int getGiorno() {
        return giorno;
    }

    public void setGiorno(int giorno) {
        this.giorno = giorno;
    }

    @Override
    public String toString() {
        return "CortoPopolare{" +
                "squadra=" + squadra +
                ", giudice=" + giudice +
                ", voto=" + voto +
                ", giorno=" + giorno +
                '}';
    }
}
