package com.oct.votazionev3.Controller.Admin.Voti;

import com.oct.votazionev3.Model.Giudice.GiudiceEntity;
import com.oct.votazionev3.Model.Battle.Ragazzo.RagazzoEntity;
import com.oct.votazionev3.Model.Battle.Ragazzo.RagazzoService;
import com.oct.votazionev3.Model.Battle.Voti.VotoSemi;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.oct.votazionev3.Model.Battle.BattleMode;
import org.junit.jupiter.api.BeforeEach;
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
class AdminSemiBattleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RagazzoService ragazzoService;

    @Autowired
    private EntityManager entityManager;

    @BeforeEach
    void setUp() {
        if (BattleMode.isFinal()) {
            BattleMode.changeMode();
        }
    }

    @Test
    @DisplayName("GET /admin/semi-battle caricamento corretto")
    void getAdminSemiBattle() throws Exception {
        mockMvc.perform(get("/admin/semi-battle").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("Admin/gestione-semi-battle"))
                .andExpect(model().attributeExists("ragazziPerCategoria"));
    }

    @Test
    @DisplayName("POST /admin/semi-battle/remove elimina il voto specificato")
    void postAdminSemiBattleRemove() throws Exception {
        GiudiceEntity g = new GiudiceEntity("j_remove", "Judge Remove", "p", List.of("BATTLE_DANZA"));
        entityManager.persist(g);
        entityManager.flush();

        RagazzoEntity r1 = new RagazzoEntity("Ginevra", "Neri", "Danza");
        entityManager.persist(r1);
        
        VotoSemi voto = new VotoSemi(r1, g, 7);
        r1.addVotoSemi(voto);
        entityManager.flush();

        mockMvc.perform(post("/admin/semi-battle/remove").with(user("admin").roles("ADMIN"))
                        .param("ragazzo", r1.getId())
                        .param("giudice", "j_remove"))
                .andExpect(status().isOk());

        entityManager.flush();
        entityManager.clear();

        RagazzoEntity updated = ragazzoService.findById(r1.getId()).get();
        assertThat(updated.getVotiSemi()).isEmpty();
    }

    @Test
    @DisplayName("POST /admin/semi-battle/change-mode cambia la modalità battle")
    void postAdminSemiBattleChangeMode() throws Exception {
        assertThat(BattleMode.isFinal()).isFalse();

        mockMvc.perform(post("/admin/semi-battle/change-mode").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk());

        assertThat(BattleMode.isFinal()).isTrue();

        mockMvc.perform(post("/admin/semi-battle/change-mode").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk());

        assertThat(BattleMode.isFinal()).isFalse();
    }
}
