package com.oct.votazionev3.Controller.Voti.ParlateciDi;

import com.oct.votazionev3.Model.Giudice.GiudiceEntity;
import com.oct.votazionev3.Model.Giudice.GiudiceService;
import com.oct.votazionev3.Model.Squadra.SquadraEntity;
import com.oct.votazionev3.Model.Squadra.SquadraService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ParlateciDiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private GiudiceService giudiceService;

    @Autowired
    private SquadraService squadraService;

    private SquadraEntity squadraTest;

    @BeforeEach
    void setUp() {
        // Assicuriamoci che i giudici di test esistano
        if (giudiceService.findByUsername("test").isEmpty()) {
            GiudiceEntity testJudge = new GiudiceEntity("test", "Test Judge", "password");
            testJudge.addRuolo("PARLATECI_DI");
            testJudge.addRuolo("PARLATECI_DI_INGLESE");
            giudiceService.save(testJudge);
        }
        if (giudiceService.findByUsername("test2").isEmpty()) {
            GiudiceEntity testJudge2 = new GiudiceEntity("test2", "Test Judge 2", "password");
            testJudge2.addRuolo("PARLATECI_DI");
            testJudge2.addRuolo("PARLATECI_DI_INGLESE");
            giudiceService.save(testJudge2);
        }

        // Assicuriamoci che esista almeno una squadra
        List<SquadraEntity> squadre = squadraService.findAll();
        if (squadre.isEmpty()) {
            squadraTest = new SquadraEntity("Squadra Test");
            squadraService.save(squadraTest);
        } else {
            squadraTest = squadre.getFirst();
        }
    }

    // ==================== PARLATECI DI ====================

    @Nested
    @DisplayName("GET /parlateci-di")
    class GetParlateciDi {

        @Test
        @DisplayName("Utente non autenticato viene reindirizzato al login")
        void unauthenticatedRedirectsToLogin() throws Exception {
            mockMvc.perform(get("/parlateci-di"))
                    .andExpect(status().is3xxRedirection());
        }

        @Test
        @DisplayName("Utente con ruolo PARLATECI_DI accede alla pagina")
        void authenticatedWithCorrectRoleReturnsOk() throws Exception {
            mockMvc.perform(get("/parlateci-di").with(user("test").roles("PARLATECI_DI")))
                    .andExpect(status().isOk())
                    .andExpect(view().name("select-squadra"))
                    .andExpect(model().attributeExists("giudice", "titolo", "endpoint", "squadre", "metriche", "isTalentoOrParlateci"));
        }

        @Test
        @DisplayName("Utente con ruolo sbagliato riceve 403")
        void authenticatedWithWrongRoleGetsForbidden() throws Exception {
            mockMvc.perform(get("/parlateci-di").with(user("test").roles("PROVA_TALENTO")))
                    .andExpect(status().isForbidden());
        }
    }

    @Nested
    @DisplayName("POST /parlateci-di/vote")
    class PostParlateciDiVote {

        @Test
        @DisplayName("Voto valido restituisce 200")
        void validVoteReturnsOk() throws Exception {
            // Puliamo eventuali voti precedenti
            SquadraEntity fresh = squadraService.findById(squadraTest.getId()).get();
            fresh.getParlateciDi().removeIf(v -> v.getGiudice().getUsername().equals("test"));
            squadraService.save(fresh);

            mockMvc.perform(post("/parlateci-di/vote").with(user("test").roles("PARLATECI_DI"))
                            .param("squadra", squadraTest.getId())
                            .param("individuazione_messaggio", "8")
                            .param("correttezza_lessicale", "5")
                            .param("argomentazione", "7")
                            .param("trattazione", "9"))
                    .andExpect(status().isOk());
        }

        @Test
        @DisplayName("Individuazione messaggio fuori range (>10) restituisce 400")
        void individuazioneMessaggioOutOfRangeReturnsBadRequest() throws Exception {
            mockMvc.perform(post("/parlateci-di/vote").with(user("test").roles("PARLATECI_DI"))
                            .param("squadra", squadraTest.getId())
                            .param("individuazione_messaggio", "15")
                            .param("correttezza_lessicale", "5")
                            .param("argomentazione", "7")
                            .param("trattazione", "9"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Correttezza lessicale fuori range (>6) restituisce 400")
        void correttezzaLessicaleOutOfRangeReturnsBadRequest() throws Exception {
            mockMvc.perform(post("/parlateci-di/vote").with(user("test").roles("PARLATECI_DI"))
                            .param("squadra", squadraTest.getId())
                            .param("individuazione_messaggio", "8")
                            .param("correttezza_lessicale", "10")
                            .param("argomentazione", "7")
                            .param("trattazione", "9"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Argomentazione fuori range (>10) restituisce 400")
        void argomentazioneOutOfRangeReturnsBadRequest() throws Exception {
            mockMvc.perform(post("/parlateci-di/vote").with(user("test").roles("PARLATECI_DI"))
                            .param("squadra", squadraTest.getId())
                            .param("individuazione_messaggio", "8")
                            .param("correttezza_lessicale", "5")
                            .param("argomentazione", "15")
                            .param("trattazione", "9"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Trattazione fuori range (>10) restituisce 400")
        void trattazioneOutOfRangeReturnsBadRequest() throws Exception {
            mockMvc.perform(post("/parlateci-di/vote").with(user("test").roles("PARLATECI_DI"))
                            .param("squadra", squadraTest.getId())
                            .param("individuazione_messaggio", "8")
                            .param("correttezza_lessicale", "5")
                            .param("argomentazione", "7")
                            .param("trattazione", "15"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Valori negativi restituiscono 400")
        void negativeValuesReturnBadRequest() throws Exception {
            mockMvc.perform(post("/parlateci-di/vote").with(user("test").roles("PARLATECI_DI"))
                            .param("squadra", squadraTest.getId())
                            .param("individuazione_messaggio", "-1")
                            .param("correttezza_lessicale", "5")
                            .param("argomentazione", "7")
                            .param("trattazione", "9"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Squadra inesistente restituisce 400")
        void nonExistentSquadraReturnsBadRequest() throws Exception {
            mockMvc.perform(post("/parlateci-di/vote").with(user("test").roles("PARLATECI_DI"))
                            .param("squadra", "squadra-che-non-esiste")
                            .param("individuazione_messaggio", "8")
                            .param("correttezza_lessicale", "5")
                            .param("argomentazione", "7")
                            .param("trattazione", "9"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Doppio voto sulla stessa squadra restituisce 400")
        void doubleVoteReturnsBadRequest() throws Exception {
            // Puliamo prima
            SquadraEntity fresh = squadraService.findById(squadraTest.getId()).get();
            fresh.getParlateciDi().removeIf(v -> v.getGiudice().getUsername().equals("test"));
            squadraService.save(fresh);

            // Primo voto
            mockMvc.perform(post("/parlateci-di/vote").with(user("test").roles("PARLATECI_DI"))
                            .param("squadra", squadraTest.getId())
                            .param("individuazione_messaggio", "8")
                            .param("correttezza_lessicale", "5")
                            .param("argomentazione", "7")
                            .param("trattazione", "9"))
                    .andExpect(status().isOk());

            // Secondo voto - deve fallire
            mockMvc.perform(post("/parlateci-di/vote").with(user("test").roles("PARLATECI_DI"))
                            .param("squadra", squadraTest.getId())
                            .param("individuazione_messaggio", "8")
                            .param("correttezza_lessicale", "5")
                            .param("argomentazione", "7")
                            .param("trattazione", "9"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Utente non autenticato non può votare")
        void unauthenticatedCannotVote() throws Exception {
            mockMvc.perform(post("/parlateci-di/vote")
                            .param("squadra", squadraTest.getId())
                            .param("individuazione_messaggio", "8")
                            .param("correttezza_lessicale", "5")
                            .param("argomentazione", "7")
                            .param("trattazione", "9"))
                    .andExpect(status().is3xxRedirection());
        }
    }

    // ==================== PARLATECI DI INGLESE ====================

    @Nested
    @DisplayName("GET /parlateci-di-inglese")
    class GetParlateciDiInglese {

        @Test
        @DisplayName("Utente non autenticato viene reindirizzato al login")
        void unauthenticatedRedirectsToLogin() throws Exception {
            mockMvc.perform(get("/parlateci-di-inglese"))
                    .andExpect(status().is3xxRedirection());
        }

        @Test
        @DisplayName("Utente con ruolo PARLATECI_DI_INGLESE accede alla pagina")
        void authenticatedWithCorrectRoleReturnsOk() throws Exception {
            mockMvc.perform(get("/parlateci-di-inglese").with(user("test").roles("PARLATECI_DI_INGLESE")))
                    .andExpect(status().isOk())
                    .andExpect(view().name("select-squadra"))
                    .andExpect(model().attributeExists("titolo", "endpoint", "squadre", "metriche", "isTalentoOrParlateci"));
        }

        @Test
        @DisplayName("Utente con ruolo sbagliato riceve 403")
        void authenticatedWithWrongRoleGetsForbidden() throws Exception {
            mockMvc.perform(get("/parlateci-di-inglese").with(user("test").roles("PROVA_TALENTO")))
                    .andExpect(status().isForbidden());
        }
    }

    @Nested
    @DisplayName("POST /parlateci-di-inglese/vote")
    class PostParlateciDiIngleseVote {

        @Test
        @DisplayName("Voto inglese valido restituisce 200")
        void validVoteReturnsOk() throws Exception {
            // Puliamo prima il voto inglese per questo giudice
            SquadraEntity fresh = squadraService.findById(squadraTest.getId()).get();
            fresh.getParlateciDiIng().removeIf(v -> v.getGiudice().getUsername().equals("test"));
            squadraService.save(fresh);

            mockMvc.perform(post("/parlateci-di-inglese/vote").with(user("test").roles("PARLATECI_DI_INGLESE"))
                            .param("squadra", squadraTest.getId())
                            .param("inglese", "3"))
                    .andExpect(status().isOk());
        }

        @Test
        @DisplayName("Più giudici possono votare inglese per la stessa squadra")
        void multiJudgeEnglishVoteReturnsOk() throws Exception {
            // Puliamo prima
            SquadraEntity fresh = squadraService.findById(squadraTest.getId()).get();
            fresh.getParlateciDiIng().clear();
            squadraService.save(fresh);

            // Primo giudice (test è già nel DB tramite DBPopulator)
            mockMvc.perform(post("/parlateci-di-inglese/vote").with(user("test").roles("PARLATECI_DI_INGLESE"))
                            .param("squadra", squadraTest.getId())
                            .param("inglese", "3"))
                    .andExpect(status().isOk());

            // Secondo giudice (test2 è già nel DB tramite DBPopulator)
            mockMvc.perform(post("/parlateci-di-inglese/vote").with(user("test2").roles("PARLATECI_DI_INGLESE"))
                            .param("squadra", squadraTest.getId())
                            .param("inglese", "4"))
                    .andExpect(status().isOk());
            
            fresh = squadraService.findById(squadraTest.getId()).get();
            assertThat(fresh.getParlateciDiIng()).hasSize(2);
            assertThat(fresh.votoParlateciDiIng()).isEqualTo(3.5f);
        }

        @Test
        @DisplayName("Doppio voto inglese dallo stesso giudice restituisce 400")
        void doubleVoteReturnsConflict() throws Exception {
            // Puliamo prima
            SquadraEntity fresh = squadraService.findById(squadraTest.getId()).get();
            fresh.getParlateciDiIng().removeIf(v -> v.getGiudice().getUsername().equals("test"));
            squadraService.save(fresh);

            // Primo voto
            mockMvc.perform(post("/parlateci-di-inglese/vote").with(user("test").roles("PARLATECI_DI_INGLESE"))
                            .param("squadra", squadraTest.getId())
                            .param("inglese", "3"))
                    .andExpect(status().isOk());

            // Secondo voto dello stesso giudice - deve fallire
            mockMvc.perform(post("/parlateci-di-inglese/vote").with(user("test").roles("PARLATECI_DI_INGLESE"))
                            .param("squadra", squadraTest.getId())
                            .param("inglese", "2"))
                    .andExpect(status().isBadRequest());
        }
    }
}
