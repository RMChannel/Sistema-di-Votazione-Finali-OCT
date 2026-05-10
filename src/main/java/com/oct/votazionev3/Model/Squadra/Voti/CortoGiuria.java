package com.oct.votazionev3.Model.Squadra.Voti;

import com.oct.votazionev3.Model.Giudice.GiudiceEntity;
import com.oct.votazionev3.Model.Squadra.SquadraEntity;
import jakarta.persistence.*;

@Entity
@Table(name = "voti_corto_giuria")
public class CortoGiuria {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "squadra_id")
    private SquadraEntity squadra;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "giudice_username")
    private GiudiceEntity giudice;

    private float originalita;
    private float recitazione;
    private float regia;
    private float aderenza;
    private float lavoro_di_squadra;

    public CortoGiuria() {
        originalita = 0;
        recitazione = 0;
        regia = 0;
        aderenza = 0;
        lavoro_di_squadra = 0;
    }

    public CortoGiuria(SquadraEntity squadra, GiudiceEntity giudice, float originalita, float recitazione, float regia, float aderenza, float lavoro_di_squadra) {
        this.squadra = squadra;
        this.giudice = giudice;
        this.originalita = originalita;
        this.recitazione = recitazione;
        this.regia = regia;
        this.aderenza = aderenza;
        this.lavoro_di_squadra = lavoro_di_squadra;
    }

    public SquadraEntity getSquadra() {
        return squadra;
    }

    public GiudiceEntity getGiudice() {
        return giudice;
    }

    public float getOriginalita() {
        return originalita;
    }

    public void setOriginalita(float originalita) {
        this.originalita = originalita;
    }

    public float getRecitazione() {
        return recitazione;
    }

    public void setRecitazione(float recitazione) {
        this.recitazione = recitazione;
    }

    public float getRegia() {
        return regia;
    }

    public void setRegia(float regia) {
        this.regia = regia;
    }

    public float getAderenza() {
        return aderenza;
    }

    public void setAderenza(float aderrenza) {
        this.aderenza = aderrenza;
    }

    public float getLavoro_di_squadra() {
        return lavoro_di_squadra;
    }

    public void setLavoro_di_squadra(float lavoro_di_squadra) {
        this.lavoro_di_squadra = lavoro_di_squadra;
    }

    public float votoTotale() {
        return originalita + recitazione + regia + aderenza + lavoro_di_squadra;
    }

    @Override
    public String toString() {
        return "CortoGiuria{" +
                "squadra=" + squadra +
                ", giudice=" + giudice +
                ", originalita=" + originalita +
                ", recitazione=" + recitazione +
                ", regia=" + regia +
                ", aderenza=" + aderenza +
                ", lavoro_di_squadra=" + lavoro_di_squadra +
                '}';
    }
}
