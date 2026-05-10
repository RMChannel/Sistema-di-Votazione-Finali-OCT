package com.oct.votazionev3.Model.Squadra.Voti;

import jakarta.persistence.*;

@Entity
@Table(name = "penalita")
public class Penalita {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private boolean penProvaTalento;

    @Column(nullable = false)
    private boolean penParlateciDi;

   @Column(nullable = false)
    private int penCorto;

   @Column(nullable = false)
   private int altro;

   private String motivazione;

   public Penalita() {
       penProvaTalento=false;
       penParlateciDi=false;
       penCorto=0;
       altro=0;
       motivazione="";
   }

   public Penalita(boolean penProvaTalento, boolean penParlateciDi, int penCorto, int altro, String motivazione) {
       this.penProvaTalento = penProvaTalento;
       this.penParlateciDi = penParlateciDi;
       this.penCorto = penCorto;
       this.altro = altro;
       this.motivazione = motivazione;
   }

   public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public boolean isPenProvaTalento() {
        return penProvaTalento;
    }

    public void setPenProvaTalento(boolean penProvaTalento) {
        this.penProvaTalento = penProvaTalento;
    }

    public boolean isPenParlateciDi() {
        return penParlateciDi;
    }

    public void setPenParlateciDi(boolean penParlateciDi) {
        this.penParlateciDi = penParlateciDi;
    }

    public int getPenCorto() {
        return penCorto;
    }

    public void setPenCorto(int penCorto) {
        this.penCorto = penCorto;
    }

    public int getAltro() {
        return altro;
    }

    public void setAltro(int altro) {
        this.altro = altro;
    }

    public String getMotivazione() {
        return motivazione;
    }

    public void setMotivazione(String motivazione) {
        this.motivazione = motivazione;
    }

    public int totale() {
       int totale=0;
       if(penProvaTalento) totale-=10;
       if(penParlateciDi) totale-=5;
       totale-=penCorto;
       totale+=altro;
       return totale;
    }
}
