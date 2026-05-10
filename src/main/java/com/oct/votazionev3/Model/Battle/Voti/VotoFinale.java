package com.oct.votazionev3.Model.Battle.Voti;

import com.oct.votazionev3.Model.Battle.Ragazzo.RagazzoEntity;
import com.oct.votazionev3.Model.Giudice.GiudiceEntity;
import jakarta.persistence.*;

@Entity
@Table(name = "voto_finale_battle")
public class VotoFinale {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ragazzo_id")
    private RagazzoEntity ragazzo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "giudice_username")
    private GiudiceEntity giudice;

    private int voto;

    private boolean giuridica;

    public VotoFinale() {
        voto = 0;
    }

    public VotoFinale(RagazzoEntity ragazzo, GiudiceEntity giudice, int voto) {
        this.ragazzo = ragazzo;
        this.giudice = giudice;
        this.voto = voto;
        this.giuridica = giudice.isCommissione();
    }

    public String getId() {
        return id;
    }

    public RagazzoEntity getRagazzo() {
        return ragazzo;
    }

    public GiudiceEntity getGiudice() {
        return giudice;
    }

    public int getVoto() {
        return voto;
    }

    public boolean isGiuridica() {
        return giuridica;
    }

    @Override
    public String toString() {
        return "VotoFinale{" +
                "ragazzo=" + ragazzo +
                ", giudice=" + giudice +
                ", voto=" + voto +
                ", giuridica=" + giuridica +
                '}';
    }
}
