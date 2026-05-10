package com.oct.votazionev3;

import com.oct.votazionev3.Model.Giudice.GiudiceEntity;
import com.oct.votazionev3.Model.Squadra.SquadraEntity;
import com.oct.votazionev3.Model.Squadra.SquadraService;
import com.oct.votazionev3.Model.Squadra.Voti.ParlateciDi;
import com.oct.votazionev3.Model.Squadra.Voti.ParlateciDiIng;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ParlateciDiIngTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private SquadraService squadraService;

    @Autowired
    private EntityManager entityManager;

    @Test
    @DisplayName("SquadraEntity.votoParlateciDi() calcola correttamente la somma dei voti inglese")
    void votoParlateciDiCalculationWithMultiIng() {
        SquadraEntity squadra = new SquadraEntity("Squadra Multi Ing");
        GiudiceEntity g1 = new GiudiceEntity("j1", "Giudice 1", "p");
        GiudiceEntity g2 = new GiudiceEntity("j2", "Giudice 2", "p");
        
        // Aggiungiamo un voto ParlateciDi base (media = 30)
        ParlateciDi p1 = new ParlateciDi(squadra, g1, 10, 5, 5, 10); // Tot 30
        squadra.addParlateciDi(p1);
        
        // Aggiungiamo due voti inglese (4 + 3 = 7)
        ParlateciDiIng ing1 = new ParlateciDiIng(squadra, g1, 4);
        ParlateciDiIng ing2 = new ParlateciDiIng(squadra, g2, 3);
        squadra.addParlateciDiIng(ing1);
        squadra.addParlateciDiIng(ing2);
        
        // Media ParlateciDi = 30/1 = 30
        // Totale = 30 + (4 + 3)/2 = 37
        assertThat(squadra.votoParlateciDi()).isEqualTo(33.5f);
    }

    @Test
    @DisplayName("AdminParlateciDiController.removeIng elimina il voto specifico per giudice")
    void removeIngSpecificJudge() throws Exception {
        GiudiceEntity g1 = new GiudiceEntity("j_ing_1", "J Ing 1", "p");
        GiudiceEntity g2 = new GiudiceEntity("j_ing_2", "J Ing 2", "p");
        entityManager.persist(g1);
        entityManager.persist(g2);
        
        SquadraEntity s = new SquadraEntity("Test_Ing_Remove");
        entityManager.persist(s);
        
        s.addParlateciDiIng(new ParlateciDiIng(s, g1, 4));
        s.addParlateciDiIng(new ParlateciDiIng(s, g2, 3));
        entityManager.flush();

        // Rimuoviamo il voto di g1
        mockMvc.perform(post("/admin/parlateci-di/remove-ing").with(user("admin").roles("ADMIN"))
                        .param("squadra", s.getId())
                        .param("giudice", "j_ing_1"))
                .andExpect(status().isOk());
        
        entityManager.flush();
        entityManager.clear();
        
        SquadraEntity updated = squadraService.findById(s.getId()).get();
        assertThat(updated.getParlateciDiIng()).hasSize(1);
        assertThat(updated.getParlateciDiIng().get(0).getGiudice().getUsername()).isEqualTo("j_ing_2");
        assertThat(updated.votoParlateciDiIng()).isEqualTo(3.0f);
    }
}
