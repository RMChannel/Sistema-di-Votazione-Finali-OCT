package com.oct.votazionev3.Model.Squadra.Voti;

import com.oct.votazionev3.Model.Giudice.GiudiceEntity;
import com.oct.votazionev3.Model.Squadra.SquadraEntity;
import jakarta.persistence.*;

@Entity
@Table(name = "voti_parlateci_di_ing")
public class ParlateciDiIng {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "squadra_id")
    private SquadraEntity squadra;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "giudice_username")
    private GiudiceEntity giudice;

    private int parlateci_di_ing;

    public ParlateciDiIng() {
        parlateci_di_ing = 0;
    }

    public ParlateciDiIng(SquadraEntity squadra, GiudiceEntity giudice) {
        this.squadra = squadra;
        this.giudice = giudice;
        this.parlateci_di_ing = 0;
    }

    public ParlateciDiIng(SquadraEntity squadra, GiudiceEntity giudice, int parlateci_di_ing) {
        this.squadra = squadra;
        this.giudice = giudice;
        this.parlateci_di_ing = parlateci_di_ing;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public SquadraEntity getSquadra() {
        return squadra;
    }

    public void setSquadra(SquadraEntity squadra) {
        this.squadra = squadra;
    }

    public GiudiceEntity getGiudice() {
        return giudice;
    }

    public void setGiudice(GiudiceEntity giudice) {
        this.giudice = giudice;
    }

    public int getParlateci_di_ing() {
        return parlateci_di_ing;
    }

    public void setParlateci_di_ing(int parlateci_di_ing) {
        this.parlateci_di_ing = parlateci_di_ing;
    }
}
