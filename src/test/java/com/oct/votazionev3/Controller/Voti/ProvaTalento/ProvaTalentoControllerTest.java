package com.oct.votazionev3.Controller.Voti.ProvaTalento;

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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ProvaTalentoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private GiudiceService giudiceService;

    @Autowired
    private SquadraService squadraService;

    private SquadraEntity squadraTest;

    @BeforeEach
    void setUp() {
        // Assicuriamoci che il giudice di test esista
        if (giudiceService.findByUsername("test").isEmpty()) {
            GiudiceEntity testJudge = new GiudiceEntity("test", "Test Judge", "password");
            testJudge.addRuolo("PROVA_TALENTO");
            giudiceService.save(testJudge);
        }

        // Recuperiamo una squadra per i test di voto
        List<SquadraEntity> squadre = squadraService.findAll();
        if (squadre.isEmpty()) {
            squadraTest = new SquadraEntity("Squadra Test");
            squadraService.save(squadraTest);
        } else {
            squadraTest = squadre.getFirst();
        }
    }

    @Nested
    @DisplayName("GET /prova-talento")
    class GetProvaTalento {

        @Test
        @DisplayName("Utente non autenticato viene reindirizzato al login")
        void unauthenticatedRedirectsToLogin() throws Exception {
            mockMvc.perform(get("/prova-talento"))
                    .andExpect(status().is3xxRedirection());
        }

        @Test
        @DisplayName("Utente con ruolo PROVA_TALENTO accede alla pagina")
        void authenticatedWithCorrectRoleReturnsOk() throws Exception {
            mockMvc.perform(get("/prova-talento").with(user("test").roles("PROVA_TALENTO")))
                    .andExpect(status().isOk())
                    .andExpect(view().name("select-squadra"))
                    .andExpect(model().attributeExists("giudice", "titolo", "endpoint", "squadre", "metriche", "isTalentoOrParlateci"));
        }

        @Test
        @DisplayName("Utente con ruolo sbagliato riceve 403")
        void authenticatedWithWrongRoleGetsForbidden() throws Exception {
            mockMvc.perform(get("/prova-talento").with(user("test").roles("PARLATECI_DI")))
                    .andExpect(status().isForbidden());
        }
    }

    @Nested
    @DisplayName("POST /prova-talento/vote")
    class PostProvaTalentoVote {

        @Test
        @DisplayName("Voto valido restituisce 200")
        void validVoteReturnsOk() throws Exception {
            // Rimuoviamo eventuali voti precedenti per questa squadra
            SquadraEntity fresh = squadraService.findById(squadraTest.getId()).get();
            fresh.getProvaTalento().removeIf(v -> v.getGiudice().getUsername().equals("test"));
            squadraService.save(fresh);

            mockMvc.perform(post("/prova-talento/vote").with(user("test").roles("PROVA_TALENTO"))
                            .param("squadra", squadraTest.getId())
                            .param("originalita", "10")
                            .param("multidisciplinareita", "7")
                            .param("tecnica", "12")
                            .param("collaborazione", "8"))
                    .andExpect(status().isOk());
        }

        @Test
        @DisplayName("Originalità fuori range (>15) restituisce 400")
        void originalitaOutOfRangeReturnsBadRequest() throws Exception {
            mockMvc.perform(post("/prova-talento/vote").with(user("test").roles("PROVA_TALENTO"))
                            .param("squadra", squadraTest.getId())
                            .param("originalita", "20")
                            .param("multidisciplinareita", "5")
                            .param("tecnica", "10")
                            .param("collaborazione", "5"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Multidisciplinareità fuori range (>10) restituisce 400")
        void multidisciplinareitaOutOfRangeReturnsBadRequest() throws Exception {
            mockMvc.perform(post("/prova-talento/vote").with(user("test").roles("PROVA_TALENTO"))
                            .param("squadra", squadraTest.getId())
                            .param("originalita", "10")
                            .param("multidisciplinareita", "15")
                            .param("tecnica", "10")
                            .param("collaborazione", "5"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Tecnica fuori range (>15) restituisce 400")
        void tecnicaOutOfRangeReturnsBadRequest() throws Exception {
            mockMvc.perform(post("/prova-talento/vote").with(user("test").roles("PROVA_TALENTO"))
                            .param("squadra", squadraTest.getId())
                            .param("originalita", "10")
                            .param("multidisciplinareita", "5")
                            .param("tecnica", "20")
                            .param("collaborazione", "5"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Collaborazione fuori range (>10) restituisce 400")
        void collaborazioneOutOfRangeReturnsBadRequest() throws Exception {
            mockMvc.perform(post("/prova-talento/vote").with(user("test").roles("PROVA_TALENTO"))
                            .param("squadra", squadraTest.getId())
                            .param("originalita", "10")
                            .param("multidisciplinareita", "5")
                            .param("tecnica", "10")
                            .param("collaborazione", "15"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Valori negativi restituiscono 400")
        void negativeValuesReturnBadRequest() throws Exception {
            mockMvc.perform(post("/prova-talento/vote").with(user("test").roles("PROVA_TALENTO"))
                            .param("squadra", squadraTest.getId())
                            .param("originalita", "-1")
                            .param("multidisciplinareita", "5")
                            .param("tecnica", "10")
                            .param("collaborazione", "5"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Squadra inesistente restituisce 400")
        void nonExistentSquadraReturnsBadRequest() throws Exception {
            mockMvc.perform(post("/prova-talento/vote").with(user("test").roles("PROVA_TALENTO"))
                            .param("squadra", "squadra-che-non-esiste")
                            .param("originalita", "10")
                            .param("multidisciplinareita", "5")
                            .param("tecnica", "10")
                            .param("collaborazione", "5"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Doppio voto sulla stessa squadra restituisce 400")
        void doubleVoteReturnsBadRequest() throws Exception {
            // Primo voto - puliamo prima
            SquadraEntity fresh = squadraService.findById(squadraTest.getId()).get();
            fresh.getProvaTalento().removeIf(v -> v.getGiudice().getUsername().equals("test"));
            squadraService.save(fresh);

            mockMvc.perform(post("/prova-talento/vote").with(user("test").roles("PROVA_TALENTO"))
                            .param("squadra", squadraTest.getId())
                            .param("originalita", "10")
                            .param("multidisciplinareita", "5")
                            .param("tecnica", "10")
                            .param("collaborazione", "5"))
                    .andExpect(status().isOk());

            // Secondo voto - deve fallire
            mockMvc.perform(post("/prova-talento/vote").with(user("test").roles("PROVA_TALENTO"))
                            .param("squadra", squadraTest.getId())
                            .param("originalita", "10")
                            .param("multidisciplinareita", "5")
                            .param("tecnica", "10")
                            .param("collaborazione", "5"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Utente non autenticato non può votare")
        void unauthenticatedCannotVote() throws Exception {
            mockMvc.perform(post("/prova-talento/vote")
                            .param("squadra", squadraTest.getId())
                            .param("originalita", "10")
                            .param("multidisciplinareita", "5")
                            .param("tecnica", "10")
                            .param("collaborazione", "5"))
                    .andExpect(status().is3xxRedirection());
        }
    }
}
