package com.oct.votazionev3.Model.Battle.Ragazzo;

import com.oct.votazionev3.Model.Battle.Voti.VotoFinale;
import com.oct.votazionev3.Model.Battle.Voti.VotoSemi;
import com.oct.votazionev3.Model.Giudice.GiudiceEntity;
import com.oct.votazionev3.Model.Squadra.SquadraEntity;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "ragazzi")
public class RagazzoEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false)
    private String cognome;

    @Column(nullable = false)
    private String categoria;

    @OneToMany(mappedBy = "ragazzo", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<VotoSemi> votiSemi = new ArrayList<>();

    @OneToMany(mappedBy = "ragazzo", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<VotoFinale> votiFinale = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    private SquadraEntity squadra;

    private boolean finale;

    public RagazzoEntity(String nome, String cognome, String categoria) {
        this.nome = nome;
        this.cognome = cognome;
        this.categoria = categoria;
        this.finale = false;
    }

    public RagazzoEntity(String nome, String cognome, String categoria, SquadraEntity squadra) {
        this.nome = nome;
        this.cognome = cognome;
        this.categoria = categoria;
        this.finale = false;
        this.squadra = squadra;
    }

    public RagazzoEntity() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCognome() {
        return cognome;
    }

    public void setCognome(String cognome) {
        this.cognome = cognome;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public List<VotoSemi> getVotiSemi() {
        return votiSemi;
    }

    public void setVotiSemi(List<VotoSemi> votiSemi) {
        this.votiSemi = votiSemi;
    }

    public void addVotoSemi(VotoSemi votoSemi) {
        this.votiSemi.add(votoSemi);
    }

    public void removeVotoSemi(VotoSemi votoSemi) {
        this.votiSemi.remove(votoSemi);
    }

    public float votoSemi() {
        float totale=0;
        if (votiSemi.isEmpty()) return 0;
        for (VotoSemi votoSemi : votiSemi) {
            totale+=votoSemi.getVoto();
        }
        return totale/votiSemi.size();
    }

    public float votoFinale() {
        float totaleNormale = 0;
        int countNormale = 0;
        float totaleCommissione = 0;
        int countCommissione = 0;

        for (VotoFinale voto : votiFinale) {
            if (voto.isGiuridica()) {
                totaleCommissione += voto.getVoto();
                countCommissione++;
            } else {
                totaleNormale += voto.getVoto();
                countNormale++;
            }
        }

        float mediaNormale = countNormale > 0 ? totaleNormale / countNormale : 0;
        float mediaCommissione = countCommissione > 0 ? totaleCommissione / countCommissione : 0;

        if (countNormale > 0 && countCommissione > 0) {
            return (mediaNormale * 0.4f) + (mediaCommissione * 0.6f);
        } else if (countNormale > 0) {
            return mediaNormale;
        } else if (countCommissione > 0) {
            return mediaCommissione;
        }
        return 0;
    }

    public boolean hasAlreadyVoted(GiudiceEntity giudiceEntity) {
        return votiSemi.stream().anyMatch(votoSemi -> votoSemi.getGiudice().getUsername().equals(giudiceEntity.getUsername()));
    }

    public boolean isFinale() {
        return finale;
    }

    public void setFinale(boolean finale) {
        this.finale = finale;
    }

    public List<VotoFinale> getVotiFinale() {
        return votiFinale;
    }

    public void setVotiFinale(List<VotoFinale> votiFinale) {
        if (this.votiFinale == null) {
            this.votiFinale = new ArrayList<>();
        } else {
            this.votiFinale.clear();
            if (votiFinale != null) {
                this.votiFinale.addAll(votiFinale);
            }
        }
    }

    public void addVotoFinale(VotoFinale voto) {
        this.votiFinale.add(voto);
    }

    public boolean hasAlreadyVotedFinal(GiudiceEntity giudiceEntity) {
        return votiFinale.stream().anyMatch(votoFinale -> votoFinale.getGiudice().getUsername().equals(giudiceEntity.getUsername()));
    }

    public SquadraEntity getSquadra() {
        return squadra;
    }

    public void setSquadra(SquadraEntity squadra) {
        this.squadra = squadra;
    }

    @Override
    public String toString() {
        return "RagazzoEntity{" +
                "nome='" + nome + '\'' +
                ", cognome='" + cognome + '\'' +
                ", categoria='" + categoria + '\'' +
                ", squadra=" + squadra +
                ", finale=" + finale +
                '}';
    }
}
