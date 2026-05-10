package com.oct.votazionev3.Controller.Admin.Voti;

import com.oct.votazionev3.Model.Squadra.SquadraEntity;
import com.oct.votazionev3.Model.Squadra.SquadraService;
import com.oct.votazionev3.Model.Squadra.Voti.Penalita;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AdminPenalitaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private SquadraService squadraService;

    @Autowired
    private EntityManager entityManager;

    @Test
    @DisplayName("GET /admin/penalita accessibile da ADMIN")
    void adminPenalitaAccess() throws Exception {
        mockMvc.perform(get("/admin/penalita").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("Admin/penalita"))
                .andExpect(model().attributeExists("squadre"));
    }

    @Test
    @DisplayName("POST /admin/penalita/add aggiunge una penalità correttamente")
    void addPenalita() throws Exception {
        SquadraEntity s = new SquadraEntity("Test Penalita");
        entityManager.persist(s);
        entityManager.flush();

        mockMvc.perform(post("/admin/penalita/add").with(user("admin").roles("ADMIN"))
                        .param("squadra", s.getId())
                        .param("penProvaTalento", "true")
                        .param("penParlateciDi", "false")
                        .param("penCorto", "5")
                        .param("altro", "-2")
                        .param("motivazione", "Test motivazione"))
                .andExpect(status().isOk());

        entityManager.flush();
        entityManager.clear();

        SquadraEntity updated = squadraService.findById(s.getId()).get();
        Penalita pen = updated.getPenalita();
        assertThat(pen).isNotNull();
        assertThat(pen.isPenProvaTalento()).isTrue();
        assertThat(pen.isPenParlateciDi()).isFalse();
        assertThat(pen.getPenCorto()).isEqualTo(5);
        assertThat(pen.getAltro()).isEqualTo(-2);
        assertThat(pen.getMotivazione()).isEqualTo("Test motivazione");
        assertThat(pen.totale()).isEqualTo(-17); // -10 (PT) - 5 (Corto) - 2 (Altro) = -17
    }

    @Test
    @DisplayName("POST /admin/penalita/add ritorna badRequest se squadra non esiste")
    void addPenalitaInvalidSquadra() throws Exception {
        mockMvc.perform(post("/admin/penalita/add").with(user("admin").roles("ADMIN"))
                        .param("squadra", "invalid-id")
                        .param("penProvaTalento", "true")
                        .param("penParlateciDi", "false")
                        .param("penCorto", "5")
                        .param("altro", "0")
                        .param("motivazione", ""))
                .andExpect(status().isBadRequest());
    }
}
