package com.oct.votazionev3.Model.Squadra;

import com.oct.votazionev3.Model.Battle.Ragazzo.RagazzoEntity;
import com.oct.votazionev3.Model.Giudice.GiudiceEntity;
import com.oct.votazionev3.Model.Squadra.Voti.*;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "squadre")
public class SquadraEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private String nome;

    @OneToMany(mappedBy = "squadra", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ParlateciDi> parlateciDi = new ArrayList<>();

    @OneToMany(mappedBy = "squadra", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ParlateciDiIng> parlateciDiIng = new ArrayList<>();

    @OneToMany(mappedBy = "squadra", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProvaTalento> provaTalento = new ArrayList<>();

    @OneToMany(mappedBy = "squadra", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CortoGiuria> cortoGiuria = new ArrayList<>();

    @OneToMany(mappedBy = "squadra", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CortoPopolare> cortoPopolare = new ArrayList<>();

    @OneToMany(mappedBy = "squadra", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RagazzoEntity> ragazzi = new ArrayList<>();

    private boolean primoGiornoParlateciDi;

    private Integer votoStaffetta;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "penalita_id")
    private Penalita penalita;

    public SquadraEntity() {}

    public SquadraEntity(String nome) {
        this.nome = nome;
        this.primoGiornoParlateciDi = false;
    }

    public SquadraEntity(String nome, boolean primoGiornoParlateciDi) {
        this.nome = nome;
        this.primoGiornoParlateciDi = primoGiornoParlateciDi;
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


    //Metodi ParlateciDi
    public List<ParlateciDi> getParlateciDi() {
        return parlateciDi;
    }

    public void setParlateciDi(List<ParlateciDi> parlateciDi) {
        this.parlateciDi = parlateciDi;
    }

    public boolean hasVotedParlateciDi(GiudiceEntity giudiceEntity) {
        return parlateciDi.stream().anyMatch(parlateciDi -> parlateciDi.getGiudice().equals(giudiceEntity));
    }

    public boolean hasVotedParlateciDiIng(GiudiceEntity giudiceEntity) {
        return parlateciDiIng.stream().anyMatch(parlateciDiIng -> parlateciDiIng.getGiudice().equals(giudiceEntity));
    }

    public void addParlateciDi(ParlateciDi voto) {
        this.parlateciDi.add(voto);
    }

    public void addParlateciDiIng(ParlateciDiIng voto) {
        parlateciDiIng.add(voto);
    }

    public List<ParlateciDiIng> getParlateciDiIng() {
        return parlateciDiIng;
    }

    public float votoParlateciDiIng() {
        float totale=0;
        if(parlateciDiIng.isEmpty()) return 0;
        for (ParlateciDiIng parlateciDiIng : parlateciDiIng) {
            totale+=parlateciDiIng.getParlateci_di_ing();
        }
        return totale/parlateciDiIng.size();
    }

    public float votoParlateciDi() {
        float totale=0;
        if(parlateciDi.isEmpty()) {
            if(parlateciDiIng!=null) return votoParlateciDiIng();
            return 0;
        }
        for (ParlateciDi parlateciDi : parlateciDi) {
            totale+=parlateciDi.getVotoTotale();
        }
        totale/=parlateciDi.size();
        if(!parlateciDiIng.isEmpty()) totale+=votoParlateciDiIng();
        return totale;
    }

    public boolean isPrimoGiornoParlateciDi() {
        return primoGiornoParlateciDi;
    }

    public void setPrimoGiornoParlateciDi(boolean primoGiornoTalento) {
        this.primoGiornoParlateciDi = primoGiornoTalento;
    }

    public void changePrimoGiornoTalento() {
        this.primoGiornoParlateciDi = !this.primoGiornoParlateciDi;
    }


    //Metodi ProvaTalento
    public List<ProvaTalento> getProvaTalento() {
        return provaTalento;
    }

    public void setProvaTalento(List<ProvaTalento> provaTalento) {
        this.provaTalento = provaTalento;
    }

    public boolean hasVotedProvaTalento(GiudiceEntity giudiceEntity) {
        return provaTalento.stream().anyMatch(provaTalento -> provaTalento.getGiudice().equals(giudiceEntity));
    }

    public void addProvaTalento(ProvaTalento voto) {
        this.provaTalento.add(voto);
    }

    public float votoProvaTalento() {
        float totale=0;
        if(provaTalento.isEmpty()) return 0;
        for(ProvaTalento provaTalento : provaTalento) {
            totale+=provaTalento.votoTotale();
        }
        totale/=provaTalento.size();
        return totale;
    }

    //Metodi CortoGiuria
    public List<CortoGiuria> getCortoGiuria() {
        return cortoGiuria;
    }

    public void setCortoGiuria(List<CortoGiuria> cortoGiuria) {
        this.cortoGiuria = cortoGiuria;
    }

    public boolean hasVotedCortoGiuria(GiudiceEntity giudiceEntity) {
        return cortoGiuria.stream().anyMatch(cortoGiuria -> cortoGiuria.getGiudice().equals(giudiceEntity));
    }

    public void addCortoGiuria(CortoGiuria voto) {
        this.cortoGiuria.add(voto);
    }

    public float votoCortoGiuria() {
        if (cortoGiuria.isEmpty()) return 0;
        float totale=0;
        for(CortoGiuria cg : cortoGiuria) {
            totale+=cg.votoTotale();
        }
        return totale/cortoGiuria.size();
    }

    //Metodi CortoPopolare
    public List<CortoPopolare> getCortoPopolare() {
        return cortoPopolare;
    }

    public void setCortoPopolare(List<CortoPopolare> cortoPopolare) {
        this.cortoPopolare = cortoPopolare;
    }

    public boolean hasVotedCortoPopolare(GiudiceEntity giudiceEntity) {
        return cortoPopolare.stream().anyMatch(cortoPopolare -> cortoPopolare.getGiudice().equals(giudiceEntity));
    }

    public void addCortoPopolare(CortoPopolare voto) {
        this.cortoPopolare.add(voto);
    }

    public List<RagazzoEntity> getRagazzi() {
        return ragazzi;
    }

    public void setRagazzi(List<RagazzoEntity> ragazzi) {
        this.ragazzi = ragazzi;
    }

    public float votoCortoPopolare(int giorno) {
        float totale=0;
        int count=0;
        for(CortoPopolare cp : cortoPopolare) {
            if(cp.getGiorno()==giorno) {
                totale+=cp.getVoto();
                count++;
            }
        }
        if (count == 0) return 0;
        return totale/count;
    }

    public float votoCortoFinalePopolare() {
        float totale=0;
        if(cortoPopolare.isEmpty()) return 0;
        for(CortoPopolare cp : cortoPopolare) {
            if(cp.getGiorno()==4) totale+=cp.getVoto();
        }
        return totale/cortoPopolare.size();
    }

    public float getVotoTotaleGara() {
        float totale = votoParlateciDi();
        totale += (votoStaffetta != null ? votoStaffetta : 0);
        totale += votoCortoGiuria();
        totale += votoProvaTalento();
        if (penalita != null) {
            totale += penalita.totale();
        }
        return totale;
    }

    @Override
    public String toString() {
        return "squadra: "+nome;
    }

    public Integer getVotoStaffetta() {
        return votoStaffetta;
    }

    public void setVotoStaffetta(Integer votoStaffetta) {
        this.votoStaffetta = votoStaffetta;
    }

    public Penalita getPenalita() {
        return penalita;
    }

    public void setPenalita(Penalita penalita) {
        this.penalita = penalita;
    }
}
