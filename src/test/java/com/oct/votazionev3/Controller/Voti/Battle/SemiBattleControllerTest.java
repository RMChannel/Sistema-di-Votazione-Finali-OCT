package com.oct.votazionev3.Controller.Voti.Battle;

import com.oct.votazionev3.Model.Giudice.GiudiceEntity;
import com.oct.votazionev3.Model.Battle.Ragazzo.RagazzoEntity;
import com.oct.votazionev3.Model.Battle.Ragazzo.RagazzoService;
import jakarta.persistence.EntityManager;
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
class SemiBattleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RagazzoService ragazzoService;

    @Autowired
    private EntityManager entityManager;

    @Test
    @DisplayName("GET /semi-battle fallisce con 403 se senza nessun ruolo BATTLE")
    void getSemiBattleNoRole() throws Exception {
        GiudiceEntity g = new GiudiceEntity("j_battle_no_role", "Judge Normal", "p", List.of("ALTRO_RUOLO"));
        entityManager.persist(g);
        entityManager.flush();

        mockMvc.perform(get("/semi-battle")
                        .param("categoria", "Canto")
                        .with(user("j_battle_no_role").roles("ALTRO_RUOLO")))
                .andExpect(status().isForbidden())
                .andExpect(forwardedUrl("/"));
    }

    @Test
    @DisplayName("GET /semi-battle reindirizza se ruolo sbagliato per la categoria")
    void getSemiBattleWrongCategoryRole() throws Exception {
        GiudiceEntity g = new GiudiceEntity("j_battle_danza", "Judge Danza", "p", List.of("BATTLE_DANZA"));
        entityManager.persist(g);
        entityManager.flush();

        mockMvc.perform(get("/semi-battle")
                        .param("categoria", "Canto")
                        .with(user("j_battle_danza").roles("BATTLE_DANZA")))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));
    }

    @Test
    @DisplayName("GET /semi-battle caricamento corretto con ruolo")
    void getSemiBattleSuccess() throws Exception {
        GiudiceEntity g = new GiudiceEntity("j_battle_canto", "Judge Canto", "p", List.of("BATTLE_CANTO"));
        entityManager.persist(g);
        entityManager.flush();

        RagazzoEntity r1 = new RagazzoEntity("Mario", "Rossi", "Canto");
        entityManager.persist(r1);
        entityManager.flush();

        mockMvc.perform(get("/semi-battle")
                        .param("categoria", "Canto")
                        .with(user("j_battle_canto").roles("BATTLE_CANTO")))
                .andExpect(status().isOk())
                .andExpect(view().name("Battle/semi-battle"));
    }

    @Test
    @DisplayName("GET /semi-battle ritorna not-finale per ruolo COMMISSIONE")
    void getSemiBattleNotFinaleForCommissione() throws Exception {
        GiudiceEntity g = new GiudiceEntity("j_comm_canto", "Commissione Canto", "p", List.of("COMMISSIONE_BATTLE_CANTO"));
        entityManager.persist(g);
        entityManager.flush();

        mockMvc.perform(get("/semi-battle")
                        .param("categoria", "Canto")
                        .with(user("j_comm_canto").roles("COMMISSIONE_BATTLE_CANTO")))
                .andExpect(status().isOk())
                .andExpect(view().name("Battle/not-finale"))
                .andExpect(model().attributeExists("giudice"))
                .andExpect(model().attribute("categoria", "Canto"))
                .andExpect(model().attribute("titolo", "Semi Battle: Canto"));
    }

    @Test
    @DisplayName("POST /semi-battle/voto inserisce correttamente il voto e non permette voti doppi")
    void postSemiBattleVotoSuccess() throws Exception {
        GiudiceEntity g = new GiudiceEntity("j_post_canto", "Judge Canto Post", "p", List.of("BATTLE_CANTO"));
        entityManager.persist(g);
        entityManager.flush();

        RagazzoEntity r1 = new RagazzoEntity("Luigi", "Verdi", "Canto");
        entityManager.persist(r1);
        entityManager.flush();

        // Primo voto
        mockMvc.perform(post("/semi-battle/voto")
                        .param("categoria", "Canto")
                        .param("ragazzo", r1.getId())
                        .param("voto", "8")
                        .with(user("j_post_canto").roles("BATTLE_CANTO")))
                .andExpect(status().isOk());

        entityManager.flush();
        entityManager.clear();

        RagazzoEntity updated = ragazzoService.findById(r1.getId()).get();
        assertThat(updated.getVotiSemi()).hasSize(1);
        assertThat(updated.votoSemi()).isEqualTo(8.0f);

        // Secondo voto (dallo stesso giudice) deve fallire con BadRequest
        mockMvc.perform(post("/semi-battle/voto")
                        .param("categoria", "Canto")
                        .param("ragazzo", r1.getId())
                        .param("voto", "9")
                        .with(user("j_post_canto").roles("BATTLE_CANTO")))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /semi-battle/voto fallisce per voto fuori range")
    void postSemiBattleVotoFuoriRange() throws Exception {
        GiudiceEntity g = new GiudiceEntity("j_range_canto", "Judge Range", "p", List.of("BATTLE_CANTO"));
        entityManager.persist(g);
        entityManager.flush();

        RagazzoEntity r1 = new RagazzoEntity("Carlo", "Bianchi", "Canto");
        entityManager.persist(r1);
        entityManager.flush();

        mockMvc.perform(post("/semi-battle/voto")
                        .param("categoria", "Canto")
                        .param("ragazzo", r1.getId())
                        .param("voto", "15")
                        .with(user("j_range_canto").roles("BATTLE_CANTO")))
                .andExpect(status().isBadRequest());
        
        mockMvc.perform(post("/semi-battle/voto")
                        .param("categoria", "Canto")
                        .param("ragazzo", r1.getId())
                        .param("voto", "-1")
                        .with(user("j_range_canto").roles("BATTLE_CANTO")))
                .andExpect(status().isBadRequest());
    }
}
