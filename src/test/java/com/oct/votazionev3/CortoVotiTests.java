package com.oct.votazionev3;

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
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class CortoVotiTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private SquadraService squadraService;

    @Autowired
    private GiudiceService giudiceService;

    @Autowired
    private EntityManager entityManager;

    // ==================== MODEL TESTS ====================

    @Nested
    @DisplayName("Model: CortoGiuria")
    class CortoGiuriaModelTests {
        @Test
        @DisplayName("votoTotale() calcola correttamente la somma")
        void votoTotaleCalculation() {
            CortoGiuria cg = new CortoGiuria(null, null, 4.5f, 2.0f, 2.0f, 2.5f, 2.0f);
            assertThat(cg.votoTotale()).isEqualTo(13.0f);
        }
    }

    @Nested
    @DisplayName("Model: CortoPopolare")
    class CortoPopolareModelTests {
        @Test
        @DisplayName("Costruttore inizializza correttamente i valori")
        void constructorInitializesCorrectly() {
            CortoPopolare cp = new CortoPopolare(null, null, 8, 1);
            assertThat(cp.getVoto()).isEqualTo(8);
            assertThat(cp.getGiorno()).isEqualTo(1);
        }
    }

    // ==================== SERVICE TESTS ====================

    @Nested
    @DisplayName("Service: SquadraService Logic")
    class SquadraServiceLogicTests {
        @Test
        @DisplayName("findBestOfDayCorto trova la squadra migliore del giorno")
        void findBestOfDayCortoWorks() {
            GiudiceEntity g = new GiudiceEntity("j1_service", "Judge 1", "pwd");
            entityManager.persist(g);
            entityManager.flush();
            
            SquadraEntity s1 = new SquadraEntity("Squadra 1");
            SquadraEntity s2 = new SquadraEntity("Squadra 2");
            entityManager.persist(s1);
            entityManager.persist(s2);
            
            s1.addCortoPopolare(new CortoPopolare(s1, g, 10, 1));
            s2.addCortoPopolare(new CortoPopolare(s2, g, 5, 1));
            
            entityManager.flush();
            entityManager.clear();
            
            Optional<SquadraEntity> best = squadraService.findBestOfDayCorto(1);
            assertThat(best).isPresent();
            assertThat(best.get().getNome()).isEqualTo("Squadra 1");
        }

        @Test
        @DisplayName("findBestCortoGiuria trova il vincitore della finale popolare (Giorno 4)")
        void findBestCortoGiuriaWorks() {
            GiudiceEntity g = new GiudiceEntity("j2_service", "Judge 2", "pwd");
            entityManager.persist(g);
            entityManager.flush();
            
            SquadraEntity s1 = new SquadraEntity("Finalista 1");
            SquadraEntity s2 = new SquadraEntity("Finalista 2");
            entityManager.persist(s1);
            entityManager.persist(s2);
            
            s1.addCortoPopolare(new CortoPopolare(s1, g, 9, 4));
            s2.addCortoPopolare(new CortoPopolare(s2, g, 7, 4));
            
            entityManager.flush();
            entityManager.clear();
            
            Optional<SquadraEntity> best = squadraService.findBestCortoGiuria();
            assertThat(best).isPresent();
            assertThat(best.get().getNome()).isEqualTo("Finalista 1");
        }
    }

    // ==================== CONTROLLER TESTS ====================

    @Nested
    @DisplayName("Controller: CortoPopolareFinaleController")
    class CortoPopolareFinaleControllerTests {

        @Test
        @DisplayName("GET /corto-popolare-finale reindirizza se non ci sono finaliste (no-voted)")
        void getFinaleNoFinalists() throws Exception {
            GiudiceEntity g = new GiudiceEntity("pop_user", "Pop Judge", "pwd", List.of("CORTO_POPOLARE"));
            entityManager.persist(g);
            entityManager.flush();

            mockMvc.perform(get("/corto-popolare-finale").with(user("pop_user").roles("CORTO_POPOLARE")))
                    .andExpect(status().isOk())
                    .andExpect(view().name("CortoPopolareFinale/no-voted"));
        }

        @Test
        @DisplayName("POST /corto-popolare-finale/vote registra i voti correttamente per le 3 squadre")
        void postFinaleVoteSuccess() throws Exception {
            GiudiceEntity g = new GiudiceEntity("pop_vote_user", "Pop Judge Vote", "pwd", List.of("CORTO_POPOLARE"));
            entityManager.persist(g);
            entityManager.flush();

            // Setup finaliste (devono esistere vincitori per i giorni 1, 2, 3)
            SquadraEntity s1 = new SquadraEntity("S1_finale");
            SquadraEntity s2 = new SquadraEntity("S2_finale");
            SquadraEntity s3 = new SquadraEntity("S3_finale");
            entityManager.persist(s1);
            entityManager.persist(s2);
            entityManager.persist(s3);
            
            s1.addCortoPopolare(new CortoPopolare(s1, g, 10, 1));
            s2.addCortoPopolare(new CortoPopolare(s2, g, 10, 2));
            s3.addCortoPopolare(new CortoPopolare(s3, g, 10, 3));
            
            entityManager.flush();

            mockMvc.perform(post("/corto-popolare-finale/vote").with(user("pop_vote_user").roles("CORTO_POPOLARE"))
                            .param("squadra1", s1.getId())
                            .param("voto1", "8")
                            .param("squadra2", s2.getId())
                            .param("voto2", "7")
                            .param("squadra3", s3.getId())
                            .param("voto3", "9"))
                    .andExpect(status().isOk());
            
            entityManager.flush();
            entityManager.clear();
            
            assertThat(squadraService.findById(s1.getId()).get().votoCortoFinalePopolare()).isEqualTo(4.0f);
            assertThat(squadraService.findById(s2.getId()).get().votoCortoFinalePopolare()).isEqualTo(3.5f);
            assertThat(squadraService.findById(s3.getId()).get().votoCortoFinalePopolare()).isEqualTo(4.5f);
        }

        @Test
        @DisplayName("POST /corto-popolare-finale/vote fallisce se un voto è fuori range")
        void postFinaleVoteInvalidRange() throws Exception {
            GiudiceEntity g = new GiudiceEntity("pop_invalid_user", "Pop Judge Invalid", "pwd", List.of("CORTO_POPOLARE"));
            entityManager.persist(g);
            entityManager.flush();

            SquadraEntity s1 = new SquadraEntity("S1_invalid");
            SquadraEntity s2 = new SquadraEntity("S2_invalid");
            SquadraEntity s3 = new SquadraEntity("S3_invalid");
            entityManager.persist(s1);
            entityManager.persist(s2);
            entityManager.persist(s3);
            entityManager.flush();

            mockMvc.perform(post("/corto-popolare-finale/vote").with(user("pop_invalid_user").roles("CORTO_POPOLARE"))
                            .param("squadra1", s1.getId())
                            .param("voto1", "15")
                            .param("squadra2", s2.getId())
                            .param("voto2", "5")
                            .param("squadra3", s3.getId())
                            .param("voto3", "5"))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("Controller: CortoPopolareController")
    class CortoPopolareControllerTests {
        @Test
        @DisplayName("POST /corto-popolare/vote registra il voto popolare giornaliero")
        void postPopolareVoteSuccess() throws Exception {
            GiudiceEntity g = new GiudiceEntity("pop_daily_user", "Pop Daily", "pwd", List.of("CORTO_POPOLARE"));
            entityManager.persist(g);
            entityManager.flush();

            SquadraEntity s1 = new SquadraEntity("S1_daily");
            entityManager.persist(s1);
            entityManager.flush();

            mockMvc.perform(post("/corto-popolare/vote").with(user("pop_daily_user").roles("CORTO_POPOLARE"))
                            .param("squadra", s1.getId())
                            .param("voto", "7"))
                    .andExpect(status().isOk());
        }
    }

    @Nested
    @DisplayName("Controller: CortoGiuriaController")
    class CortoGiuriaControllerTests {
        @Test
        @DisplayName("POST /corto/vote registra il voto della giuria di qualità")
        void postGiuriaVoteSuccess() throws Exception {
            GiudiceEntity g = new GiudiceEntity("juror_q_user", "Juror Q", "pwd", List.of("CORTO_GIURIA"));
            entityManager.persist(g);
            entityManager.flush();

            SquadraEntity s1 = new SquadraEntity("S1_juror");
            entityManager.persist(s1);
            entityManager.flush();

            mockMvc.perform(post("/corto/vote").with(user("juror_q_user").roles("CORTO_GIURIA"))
                            .param("squadra", s1.getId())
                            .param("originalita", "4.0")
                            .param("recitazione", "2.0")
                            .param("regia", "2.0")
                            .param("aderenza", "2.0")
                            .param("lavoro_di_squadra", "2.0"))
                    .andExpect(status().isOk());
        }
    }
}
