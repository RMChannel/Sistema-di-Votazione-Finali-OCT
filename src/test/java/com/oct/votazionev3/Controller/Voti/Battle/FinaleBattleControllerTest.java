package com.oct.votazionev3.Controller.Voti.Battle;

import com.oct.votazionev3.Model.Giudice.GiudiceEntity;
import com.oct.votazionev3.Model.Battle.Ragazzo.RagazzoEntity;
import com.oct.votazionev3.Model.Battle.Ragazzo.RagazzoService;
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
class FinaleBattleControllerTest {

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
    @DisplayName("GET /final-battle reindirizza se non in modalità finale")
    void getFinalBattleNoMode() throws Exception {
        BattleMode.changeMode(); // Torna a semi
        mockMvc.perform(get("/final-battle")
                        .param("categoria", "Canto")
                        .with(user("j_battle_canto").roles("BATTLE_CANTO")))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/battle"));
    }

    @Test
    @DisplayName("GET /final-battle caricamento corretto con ruolo e modalità finale")
    void getFinalBattleSuccess() throws Exception {
        GiudiceEntity g = new GiudiceEntity("j_final_canto", "Judge Canto", "p", List.of("BATTLE_CANTO"));
        entityManager.persist(g);
        entityManager.flush();

        RagazzoEntity r1 = new RagazzoEntity("Mario", "Final", "Canto");
        r1.setFinale(true);
        entityManager.persist(r1);
        entityManager.flush();

        mockMvc.perform(get("/final-battle")
                        .param("categoria", "Canto")
                        .with(user("j_final_canto").roles("BATTLE_CANTO")))
                .andExpect(status().isOk())
                .andExpect(view().name("Battle/final-battle"));
    }

    @Test
    @DisplayName("POST /final-battle/voto inserisce correttamente il voto finale")
    void postFinalBattleVotoSuccess() throws Exception {
        GiudiceEntity g = new GiudiceEntity("j_post_final", "Judge Final Post", "p", List.of("BATTLE_CANTO"));
        entityManager.persist(g);
        entityManager.flush();

        RagazzoEntity r1 = new RagazzoEntity("Luigi", "Final", "Canto");
        r1.setFinale(true);
        entityManager.persist(r1);
        entityManager.flush();

        mockMvc.perform(post("/final-battle/voto")
                        .param("categoria", "Canto")
                        .param("ragazzo", r1.getId())
                        .param("voto", "9")
                        .with(user("j_post_final").roles("BATTLE_CANTO")))
                .andExpect(status().isOk());

        entityManager.flush();
        entityManager.clear();

        RagazzoEntity updated = ragazzoService.findById(r1.getId()).get();
        assertThat(updated.getVotiFinale()).hasSize(1);
        assertThat(updated.getVotiFinale().get(0).getVoto()).isEqualTo(9);
    }
}
