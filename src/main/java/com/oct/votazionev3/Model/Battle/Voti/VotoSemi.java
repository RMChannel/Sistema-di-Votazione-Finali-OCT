package com.oct.votazionev3.Model.Battle.Voti;

import com.oct.votazionev3.Model.Battle.Ragazzo.RagazzoEntity;
import com.oct.votazionev3.Model.Giudice.GiudiceEntity;
import jakarta.persistence.*;

@Entity
@Table(name = "voto_semi_battle")
public class VotoSemi {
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

    public VotoSemi() {
        voto = 0;
    }

    public VotoSemi(RagazzoEntity ragazzo, GiudiceEntity giudice, int voto) {
        this.ragazzo = ragazzo;
        this.giudice = giudice;
        this.voto = voto;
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

    @Override
    public String toString() {
        return "VotoSemi{" +
                "ragazzo=" + ragazzo +
                ", giudice=" + giudice +
                ", voto=" + voto +
                '}';
    }
}
