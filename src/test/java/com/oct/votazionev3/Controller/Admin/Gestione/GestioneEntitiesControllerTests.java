package com.oct.votazionev3.Controller.Admin.Gestione;

import com.oct.votazionev3.Model.Giudice.GiudiceService;
import com.oct.votazionev3.Model.Squadra.SquadraEntity;
import com.oct.votazionev3.Model.Squadra.SquadraService;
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


import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class GestioneEntitiesControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private GiudiceService giudiceService;

    @Autowired
    private SquadraService squadraService;

    @Autowired
    private RagazzoService ragazzoService;

    @Autowired
    private EntityManager entityManager;

    @Test
    @DisplayName("Gestione Giudici: Add e Remove")
    void gestioneGiudiciAddRemove() throws Exception {
        // Add
        mockMvc.perform(post("/admin/gestione-giudici/add").with(user("admin").roles("ADMIN"))
                        .param("username", "new_judge")
                        .param("nome", "New Judge")
                        .param("password", "password123")
                        .param("ruoli", "BATTLE_DANZA"))
                .andExpect(status().isOk());

        assertThat(giudiceService.findByUsername("new_judge")).isPresent();

        // Remove
        mockMvc.perform(post("/admin/gestione-giudici/remove").with(user("admin").roles("ADMIN"))
                        .param("giudice", "new_judge"))
                .andExpect(status().isOk());

        assertThat(giudiceService.findByUsername("new_judge")).isEmpty();
    }

    @Test
    @DisplayName("Gestione Squadre: Add e Remove")
    void gestioneSquadreAddRemove() throws Exception {
        // Add
        mockMvc.perform(post("/admin/gestione-squadre/add-squadra").with(user("admin").roles("ADMIN"))
                        .param("squadra", "Nuova Squadra"))
                .andExpect(status().isOk());

        assertThat(squadraService.findAll().stream().anyMatch(s -> s.getNome().equals("Nuova Squadra"))).isTrue();

        SquadraEntity s = squadraService.findAll().stream().filter(sq -> sq.getNome().equals("Nuova Squadra")).findFirst().get();

        // Remove
        mockMvc.perform(post("/admin/gestione-squadre/remove-squadra").with(user("admin").roles("ADMIN"))
                        .param("squadra", s.getId()))
                .andExpect(status().isOk());

        assertThat(squadraService.findById(s.getId())).isEmpty();
    }

    @Test
    @DisplayName("Gestione Ragazzi: GET page access")
    void gestioneRagazziGetPage() throws Exception {
        mockMvc.perform(get("/admin/gestione-ragazzi").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("Admin/gestione-ragazzi"))
                .andExpect(model().attributeExists("ragazzi", "categorie", "squadre"));
    }

    @Test
    @DisplayName("Gestione Ragazzi: Add, Edit e Remove")
    void gestioneRagazziLifecycle() throws Exception {
        SquadraEntity s = new SquadraEntity("Squadra Test Ragazzo");
        entityManager.persist(s);
        entityManager.flush();

        // Add
        mockMvc.perform(post("/admin/gestione-ragazzi/add").with(user("admin").roles("ADMIN"))
                        .param("nome", "Mario")
                        .param("cognome", "Rossi")
                        .param("categoria", "Danza")
                        .param("squadra", s.getId())
                        .param("finale", "false"))
                .andExpect(status().isOk());

        RagazzoEntity r = ragazzoService.findAll().stream()
                .filter(rag -> rag.getNome().equals("Mario") && rag.getCognome().equals("Rossi"))
                .findFirst().orElseThrow();
        assertThat(r.getCategoria()).isEqualTo("Danza");
        assertThat(r.getSquadra().getId()).isEqualTo(s.getId());

        // Edit
        mockMvc.perform(post("/admin/gestione-ragazzi/edit").with(user("admin").roles("ADMIN"))
                        .param("uuid", r.getId())
                        .param("nome", "Mario")
                        .param("cognome", "Verdi")
                        .param("categoria", "Canto")
                        .param("squadra", s.getId())
                        .param("finale", "true"))
                .andExpect(status().isOk());

        entityManager.flush();
        entityManager.clear();

        RagazzoEntity updated = ragazzoService.findById(r.getId()).orElseThrow();
        assertThat(updated.getCognome()).isEqualTo("Verdi");
        assertThat(updated.getCategoria()).isEqualTo("Canto");
        assertThat(updated.isFinale()).isTrue();

        // Remove
        mockMvc.perform(post("/admin/gestione-ragazzi/remove").with(user("admin").roles("ADMIN"))
                        .param("ragazzo", r.getId()))
                .andExpect(status().isOk());

        assertThat(ragazzoService.findById(r.getId())).isEmpty();
    }
}
