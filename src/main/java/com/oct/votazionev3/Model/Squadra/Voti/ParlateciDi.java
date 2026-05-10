package com.oct.votazionev3.Model.Squadra.Voti;

import com.oct.votazionev3.Model.Giudice.GiudiceEntity;
import com.oct.votazionev3.Model.Squadra.SquadraEntity;
import jakarta.persistence.*;

@Entity
@Table(name = "voti_parlateci_di")
public class ParlateciDi {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "squadra_id")
    private SquadraEntity squadra;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "giudice_username")
    private GiudiceEntity giudice;

    private int individuazione_del_messaggio;
    private int correttezza_lessicale;
    private int argomentazione;
    private int conoscenza_argomento;

    public ParlateciDi() {
        individuazione_del_messaggio = 0;
        correttezza_lessicale = 0;
        argomentazione = 0;
        conoscenza_argomento = 0;
    }

    public ParlateciDi(SquadraEntity squadra, GiudiceEntity giudice) {
        this.squadra = squadra;
        this.giudice = giudice;
        individuazione_del_messaggio = 0;
        correttezza_lessicale = 0;
        argomentazione = 0;
        conoscenza_argomento = 0;
    }

    public ParlateciDi(SquadraEntity squadra, GiudiceEntity giudice, int individuazione_del_messaggio, int correttezza_lessicale, int argomentazione, int conoscenza_argomento) {
        this.squadra = squadra;
        this.giudice = giudice;
        this.individuazione_del_messaggio = individuazione_del_messaggio;
        this.correttezza_lessicale = correttezza_lessicale;
        this.argomentazione = argomentazione;
        this.conoscenza_argomento = conoscenza_argomento;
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

    public int getIndividuazione_del_messaggio() {
        return individuazione_del_messaggio;
    }

    public void setIndividuazione_del_messaggio(int individuazione_del_messaggio) {
        this.individuazione_del_messaggio = individuazione_del_messaggio;
    }

    public int getCorrettezza_lessicale() {
        return correttezza_lessicale;
    }

    public void setCorrettezza_lessicale(int correttezza_lessicale) {
        this.correttezza_lessicale = correttezza_lessicale;
    }

    public int getArgomentazione() {
        return argomentazione;
    }

    public void setArgomentazione(int argomentazione) {
        this.argomentazione = argomentazione;
    }

    public int getConoscenza_argomento() {
        return conoscenza_argomento;
    }

    public void setConoscenza_argomento(int conoscenza_argomento) {
        this.conoscenza_argomento = conoscenza_argomento;
    }

    public int getVotoTotale() {
        int totale = individuazione_del_messaggio + correttezza_lessicale + argomentazione + conoscenza_argomento;
        return totale;
    }

    @Override
    public String toString() {
        return "ParlateciDi{" +
                " squadra=" + squadra +
                ", giudice=" + giudice +
                ", individuazione_del_messaggio=" + individuazione_del_messaggio +
                ", correttezza_lessicale=" + correttezza_lessicale +
                ", argomentazione=" + argomentazione +
                ", conoscenza_argomento=" + conoscenza_argomento +
                '}';
    }
}
