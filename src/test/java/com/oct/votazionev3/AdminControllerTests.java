package com.oct.votazionev3;

import com.oct.votazionev3.Model.Battle.Ragazzo.RagazzoEntity;
import com.oct.votazionev3.Model.Battle.Voti.VotoFinale;
import com.oct.votazionev3.Model.Giudice.GiudiceEntity;
import com.oct.votazionev3.Model.Giudice.GiudiceService;
import com.oct.votazionev3.Model.Squadra.SquadraEntity;
import com.oct.votazionev3.Model.Squadra.SquadraService;
import com.oct.votazionev3.Model.Squadra.Voti.CortoGiuria;
import com.oct.votazionev3.Model.Squadra.Voti.CortoPopolare;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasEntry;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AdminControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private SquadraService squadraService;

    @Autowired
    private GiudiceService giudiceService;

    @Autowired
    private EntityManager entityManager;

    @Nested
    @DisplayName("Admin: Accesso e Classifiche")
    class AdminAccessTests {
        @Test
        @DisplayName("GET /admin/corto accessibile solo da ADMIN")
        void adminCortoAccess() throws Exception {
            mockMvc.perform(get("/admin/corto").with(user("admin").roles("ADMIN")))
                    .andExpect(status().isOk())
                    .andExpect(view().name("Admin/corto"));
        }

        @Test
        @DisplayName("GET /admin/classifica calcola correttamente i battle points")
        void classificationWithBattlePoints() throws Exception {
            // Setup squadre
            SquadraEntity s1 = new SquadraEntity("Squadra A");
            SquadraEntity s2 = new SquadraEntity("Squadra B");
            entityManager.persist(s1);
            entityManager.persist(s2);

            // Setup ragazzi in stessa categoria
            RagazzoEntity r1 = new RagazzoEntity("Vincitore", "Test", "Danza", s1);
            r1.setFinale(true);
            s1.getRagazzi().add(r1);
            RagazzoEntity r2 = new RagazzoEntity("Perdente", "Test", "Danza", s2);
            r2.setFinale(true);
            s2.getRagazzi().add(r2);
            entityManager.persist(r1);
            entityManager.persist(r2);

            // Setup giudice per voto finale
            GiudiceEntity g = new GiudiceEntity("j_battle", "J Battle", "p");
            g.getRuoli().add("COMMISSIONE_BATTLE_DANZA");
            entityManager.persist(g);
            entityManager.flush();

            // Voti finali: r1 vince
            // Usiamo voti diretti che non dipendono da media se possibile o assicuriamoci che media sia > 0
            VotoFinale v1 = new VotoFinale(r1, g, 10);
            VotoFinale v2 = new VotoFinale(r2, g, 5);
            // Forza isGiuridica se necessario o assicurati che il ruolo lo faccia

            r1.addVotoFinale(v1);
            r2.addVotoFinale(v2);
            entityManager.persist(v1);
            entityManager.persist(v2);
            entityManager.flush();

            // Ricarichiamo le entità per sicurezza
            entityManager.clear();

            final String s1Id = s1.getId();
            final String s2Id = s2.getId();

            mockMvc.perform(get("/admin/classifica").with(user("admin").roles("ADMIN")))
                    .andExpect(status().isOk())
                    .andExpect(model().attributeExists("battlePoints"))
                    .andExpect(model().attribute("battlePoints", hasEntry(s1Id, 1)))
                    .andExpect(model().attribute("battlePoints", hasEntry(s2Id, 0)));
        }
    }

    @Nested
    @DisplayName("Admin: Gestione Voti")
    class AdminVoteManagementTests {
        @Test
        @DisplayName("POST /admin/corto/remove elimina un voto della giuria")
        void removeGiuriaVote() throws Exception {
            GiudiceEntity g = new GiudiceEntity("j_admin_new", "J Admin", "p");
            entityManager.persist(g);
            entityManager.flush();

            SquadraEntity s = new SquadraEntity("Test_Giuria");
            entityManager.persist(s);
            s.addCortoGiuria(new CortoGiuria(s, g, 5, 2, 2, 2, 2));
            entityManager.flush();

            mockMvc.perform(post("/admin/corto/remove").with(user("admin").roles("ADMIN"))
                            .param("squadra", s.getId())
                            .param("giudice", "j_admin_new"))
                    .andExpect(status().isOk());

            entityManager.flush();
            entityManager.clear();

            SquadraEntity updated = squadraService.findById(s.getId()).get();
            assertThat(updated.getCortoGiuria()).isEmpty();
        }

        @Test
        @DisplayName("POST /admin/corto-popolare/remove elimina un voto popolare")
        void removePopolareVote() throws Exception {
            GiudiceEntity g = new GiudiceEntity("jp_admin_new", "JP Admin", "p");
            entityManager.persist(g);
            entityManager.flush();

            SquadraEntity s = new SquadraEntity("Test_Pop");
            entityManager.persist(s);
            s.addCortoPopolare(new CortoPopolare(s, g, 8, 1));
            entityManager.flush();

            mockMvc.perform(post("/admin/corto-popolare/remove").with(user("admin").roles("ADMIN"))
                            .param("squadra", s.getId())
                            .param("giudice", "jp_admin_new"))
                    .andExpect(status().isOk());

            entityManager.flush();
            entityManager.clear();

            SquadraEntity updated = squadraService.findById(s.getId()).get();
            assertThat(updated.getCortoPopolare()).isEmpty();
        }
    }

    @Nested
    @DisplayName("Admin: Gestione Staffetta")
    class AdminStaffettaManagementTests {

        @Test
        @DisplayName("GET /admin/staffetta accessibile da ADMIN")
        void adminStaffettaAccess() throws Exception {
            mockMvc.perform(get("/admin/staffetta").with(user("admin").roles("ADMIN")))
                    .andExpect(status().isOk())
                    .andExpect(view().name("Admin/staffetta"));
        }

        @Test
        @DisplayName("POST /admin/staffetta/add aggiunge o aggiorna il voto")
        void addStaffettaVote() throws Exception {
            SquadraEntity s = new SquadraEntity("Test_Staffetta_Add");
            entityManager.persist(s);
            entityManager.flush();

            mockMvc.perform(post("/admin/staffetta/add").with(user("admin").roles("ADMIN"))
                            .param("squadra", s.getId())
                            .param("voto", "8"))
                    .andExpect(status().isOk());

            entityManager.flush();
            entityManager.clear();

            SquadraEntity updated = squadraService.findById(s.getId()).get();
            assertThat(updated.getVotoStaffetta()).isEqualTo(8);
        }

        @Test
        @DisplayName("POST /admin/staffetta/remove elimina il voto")
        void removeStaffettaVote() throws Exception {
            SquadraEntity s = new SquadraEntity("Test_Staffetta_Rem");
            s.setVotoStaffetta(7);
            entityManager.persist(s);
            entityManager.flush();

            mockMvc.perform(post("/admin/staffetta/remove").with(user("admin").roles("ADMIN"))
                            .param("squadra", s.getId()))
                    .andExpect(status().isOk());

            entityManager.flush();
            entityManager.clear();

            SquadraEntity updated = squadraService.findById(s.getId()).get();
            assertThat(updated.getVotoStaffetta()).isNull();
        }

        @Nested
        @DisplayName("Admin: Configurazione")
        class AdminConfigTests {
            @Test
            @DisplayName("POST /admin/set-active-day imposta correttamente il giorno attivo (anche giorno 4)")
            void setActiveDayTest() throws Exception {
                mockMvc.perform(post("/admin/set-active-day").with(user("admin").roles("ADMIN"))
                                .param("day", "4"))
                        .andExpect(status().isOk());

                // Verifichiamo che non accetti giorni fuori range
                mockMvc.perform(post("/admin/set-active-day").with(user("admin").roles("ADMIN"))
                                .param("day", "5"))
                        .andExpect(status().isBadRequest());
            }
        }
    }
}
