package com.oct.votazionev3.Model.Giudice;

import com.oct.votazionev3.Model.Squadra.Voti.CortoPopolare;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "giudici")
public class GiudiceEntity {
    @Id
    private String username;

    private String realName;

    private String hashPassword;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "giudice_ruoli", joinColumns = @JoinColumn(name = "username"))
    @Column(name = "ruolo")
    private List<String> ruoli = new ArrayList<>();

    @OneToMany(mappedBy = "giudice", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CortoPopolare> cortoPopolare = new ArrayList<>();

    public GiudiceEntity() {}

    public GiudiceEntity(String username, String realName, String hashPassword) {
        this.username = username;
        this.realName = realName;
        this.hashPassword = hashPassword;
        this.ruoli = new ArrayList<>();
    }

    public GiudiceEntity(String username, String realName, String hashPassword, List<String> ruoli) {
        this.username = username;
        this.realName = realName;
        this.hashPassword = hashPassword;
        this.ruoli = ruoli;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getRealName() {
        return realName;
    }

    public void setRealName(String realName) {
        this.realName = realName;
    }

    public String getHashPassword() {
        return hashPassword;
    }

    public void setHashPassword(String hashPassword) {
        this.hashPassword = hashPassword;
    }

    public List<String> getRuoli() {
        return ruoli;
    }

    public void setRuoli(List<String> ruoli) {
        this.ruoli = ruoli;
    }

    public List<CortoPopolare> getCortoPopolare() {
        return cortoPopolare;
    }

    public void setCortoPopolare(List<CortoPopolare> cortoPopolare) {
        this.cortoPopolare = cortoPopolare;
    }

    public void addRuolo(String ruolo) {
        if (this.ruoli == null) this.ruoli = new ArrayList<>();
        this.ruoli.add(ruolo);
    }

    public void removeRuolo(String ruolo) {
        if (this.ruoli == null || !this.ruoli.remove(ruolo)) {
            throw new RuoloNotFoundException();
        }
    }

    public boolean hasAlreadyVotedFinali() {
        for (CortoPopolare cp : cortoPopolare) {
            if(cp.getGiorno()==4) return true;
        }
        return false;
    }

    public boolean isCommissione() {
        for (String ruolo : ruoli) {
            if(ruolo.contains("COMMISSIONE")) return true;
        }
        return false;
    }

    @Override
    public String toString() {
        return "GiudiceEntity{" +
                "realName='" + realName + '\'' +
                ", username='" + username + '\'' +
                '}';
    }
}
