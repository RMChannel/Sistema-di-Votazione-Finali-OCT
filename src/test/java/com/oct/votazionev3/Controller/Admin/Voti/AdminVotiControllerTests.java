package com.oct.votazionev3.Controller.Admin.Voti;

import com.oct.votazionev3.Model.Giudice.GiudiceEntity;
import com.oct.votazionev3.Model.Squadra.SquadraEntity;
import com.oct.votazionev3.Model.Squadra.SquadraService;
import com.oct.votazionev3.Model.Squadra.Voti.ParlateciDi;
import com.oct.votazionev3.Model.Squadra.Voti.ProvaTalento;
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
class AdminVotiControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private SquadraService squadraService;

    @Autowired
    private EntityManager entityManager;

    @Test
    @DisplayName("GET /admin/parlateci-di caricamento corretto")
    void getAdminParlateciDi() throws Exception {
        mockMvc.perform(get("/admin/parlateci-di").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("Admin/parlateci-di"))
                .andExpect(model().attributeExists("squadre"));
    }

    @Test
    @DisplayName("POST /admin/parlateci-di/remove elimina il voto Parlateci Di")
    void postAdminParlateciDiRemove() throws Exception {
        GiudiceEntity g = new GiudiceEntity("j_p_remove", "J P Remove", "p");
        entityManager.persist(g);
        
        SquadraEntity s = new SquadraEntity("Squadra_P");
        entityManager.persist(s);
        
        ParlateciDi voto = new ParlateciDi(s, g, 8, 7, 9, 4);
        s.addParlateciDi(voto);
        entityManager.flush();

        mockMvc.perform(post("/admin/parlateci-di/remove").with(user("admin").roles("ADMIN"))
                        .param("squadra", s.getId())
                        .param("giudice", "j_p_remove"))
                .andExpect(status().isOk());

        entityManager.flush();
        entityManager.clear();

        SquadraEntity updated = squadraService.findById(s.getId()).get();
        assertThat(updated.getParlateciDi()).isEmpty();
    }

    @Test
    @DisplayName("GET /admin/prova-talento caricamento corretto")
    void getAdminProvaTalento() throws Exception {
        mockMvc.perform(get("/admin/prova-talento").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("Admin/prova-talento"))
                .andExpect(model().attributeExists("squadre"));
    }

    @Test
    @DisplayName("POST /admin/prova-talento/remove elimina il voto Prova Talento")
    void postAdminProvaTalentoRemove() throws Exception {
        GiudiceEntity g = new GiudiceEntity("j_t_remove", "J T Remove", "p");
        entityManager.persist(g);
        
        SquadraEntity s = new SquadraEntity("Squadra_T");
        entityManager.persist(s);
        
        ProvaTalento voto = new ProvaTalento(s, g, 10, 8, 9, 7);
        s.addProvaTalento(voto);
        entityManager.flush();

        mockMvc.perform(post("/admin/prova-talento/remove").with(user("admin").roles("ADMIN"))
                        .param("squadra", s.getId())
                        .param("giudice", "j_t_remove"))
                .andExpect(status().isOk());

        entityManager.flush();
        entityManager.clear();

        SquadraEntity updated = squadraService.findById(s.getId()).get();
        assertThat(updated.getProvaTalento()).isEmpty();
    }
}
