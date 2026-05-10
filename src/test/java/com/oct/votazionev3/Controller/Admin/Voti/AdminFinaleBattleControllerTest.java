package com.oct.votazionev3.Controller.Admin.Voti;

import com.oct.votazionev3.Model.Giudice.GiudiceEntity;
import com.oct.votazionev3.Model.Battle.Ragazzo.RagazzoEntity;
import com.oct.votazionev3.Model.Battle.Ragazzo.RagazzoService;
import com.oct.votazionev3.Model.Battle.Voti.VotoFinale;
import com.oct.votazionev3.Model.Battle.BattleMode;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = com.oct.votazionev3.VotazioneV3Application.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AdminFinaleBattleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RagazzoService ragazzoService;

    @Autowired
    private EntityManager entityManager;

    @BeforeEach
    void setUp() {
        if (!BattleMode.isFinal()) {
            BattleMode.changeMode();
        }
    }

    @Test
    @DisplayName("GET /admin/finale-battle caricamento corretto")
    void getAdminFinaleBattle() throws Exception {
        mockMvc.perform(get("/admin/finale-battle").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("Admin/gestione-finale-battle"))
                .andExpect(model().attributeExists("ragazziPerCategoria"));
    }

    @Test
    @DisplayName("POST /admin/finale-battle/remove elimina il voto finale specificato")
    void postAdminFinaleBattleRemove() throws Exception {
        GiudiceEntity g = new GiudiceEntity("j_final_remove", "Judge Final Remove", "p", List.of("BATTLE_DANZA"));
        entityManager.persist(g);
        entityManager.flush();

        RagazzoEntity r1 = new RagazzoEntity("Ginevra", "Final", "Danza");
        r1.setFinale(true);
        entityManager.persist(r1);
        
        VotoFinale voto = new VotoFinale(r1, g, 8);
        r1.addVotoFinale(voto);
        entityManager.flush();

        mockMvc.perform(post("/admin/finale-battle/remove").with(user("admin").roles("ADMIN"))
                        .param("ragazzo", r1.getId())
                        .param("giudice", "j_final_remove"))
                .andExpect(status().isOk());

        entityManager.flush();
        entityManager.clear();

        RagazzoEntity updated = ragazzoService.findById(r1.getId()).get();
        assertThat(updated.getVotiFinale()).isEmpty();
    }

    @Test
    @DisplayName("POST /admin/finale-battle/change-mode cambia la modalità battle")
    void postAdminFinaleBattleChangeMode() throws Exception {
        assertThat(BattleMode.isFinal()).isTrue();

        mockMvc.perform(post("/admin/finale-battle/change-mode").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk());

        assertThat(BattleMode.isFinal()).isFalse();
    }
}
