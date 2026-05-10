package com.oct.votazionev3.Model.Squadra.Voti;

import com.oct.votazionev3.Model.Squadra.SquadraEntity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PenalitaTest {

    @Test
    @DisplayName("Il costruttore di default inizializza correttamente i valori")
    void defaultConstructor() {
        Penalita p = new Penalita();
        assertThat(p.isPenProvaTalento()).isFalse();
        assertThat(p.isPenParlateciDi()).isFalse();
        assertThat(p.getPenCorto()).isZero();
        assertThat(p.getAltro()).isZero();
        assertThat(p.getMotivazione()).isEmpty();
        assertThat(p.totale()).isZero();
    }

    @Test
    @DisplayName("Il calcolo del totale penalità è corretto")
    void totaleCalculation() {
        // -10 per prova talento, -5 per parlateci di, -3 per corto, +2 altro = -16
        Penalita p = new Penalita(true, true, 3, 2, "Test");
        assertThat(p.totale()).isEqualTo(-16);
    }

    @Test
    @DisplayName("getVotoTotaleGara di SquadraEntity include la penalità")
    void squadraEntityIncludesPenalita() {
        SquadraEntity s = new SquadraEntity("Test Squadra");
        s.setVotoStaffetta(10); // Totale base = 10
        
        Penalita p = new Penalita(true, false, 2, 0, "Penalità"); // -10 - 2 = -12
        s.setPenalita(p);
        
        // Totale = 10 - 12 = -2
        assertThat(s.getVotoTotaleGara()).isEqualTo(-2.0f);
    }
}
