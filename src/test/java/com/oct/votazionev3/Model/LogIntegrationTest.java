package com.oct.votazionev3.Model;

import com.oct.votazionev3.Model.Battle.BattleMode;
import com.oct.votazionev3.Model.Battle.Ragazzo.RagazzoEntity;
import com.oct.votazionev3.Model.Battle.Ragazzo.RagazzoRepository;
import com.oct.votazionev3.Model.Giudice.GiudiceEntity;
import com.oct.votazionev3.Model.Giudice.GiudiceRepository;
import com.oct.votazionev3.Model.Squadra.SquadraEntity;
import com.oct.votazionev3.Model.Squadra.SquadraRepository;
import com.oct.votazionev3.Model.Squadra.Voti.CortoPopolare;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class LogIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private SquadraRepository squadraRepository;

    @Autowired
    private RagazzoRepository ragazzoRepository;

    @Autowired
    private GiudiceRepository giudiceRepository;

    private SquadraEntity squadra;
    private RagazzoEntity ragazzo;
    private GiudiceEntity giudice;
    private final File logFile = new File("log.txt");

    @BeforeEach
    void setUp() throws IOException {
        // Pulizia log file per ogni test
        if (logFile.exists()) {
            Files.write(logFile.toPath(), new byte[0]);
        }

        squadra = new SquadraEntity("Squadra Test Log");
        squadraRepository.save(squadra);

        ragazzo = new RagazzoEntity("Nome", "Cognome", "Danza");
        ragazzoRepository.save(ragazzo);

        giudice = new GiudiceEntity("log_judge", "Log Judge", "password", List.of("PARLATECI_DI", "PARLATECI_DI_INGLESE", "PROVA_TALENTO", "CORTO_GIURIA", "CORTO_POPOLARE", "BATTLE_DANZA", "FINAL_BATTLE_DANZA"));
        giudiceRepository.save(giudice);
    }

    private void assertLogContains(String expected) throws IOException {
        String content = Files.readString(logFile.toPath());
        assertThat(content).contains(expected);
    }

    @Test
    @DisplayName("Log: ParlateciDiController.vote scrive nel log")
    void parlateciDiVoteLogs() throws Exception {
        mockMvc.perform(post("/parlateci-di/vote").with(user("log_judge").roles("PARLATECI_DI"))
                        .param("squadra", squadra.getId())
                        .param("individuazione_messaggio", "8")
                        .param("correttezza_lessicale", "5")
                        .param("argomentazione", "7")
                        .param("trattazione", "9"))
                .andExpect(status().isOk());

        assertLogContains("ParlateciDi");
    }

    @Test
    @DisplayName("Log: ParlateciDiController.voteIng scrive nel log")
    void parlateciDiIngVoteLogs() throws Exception {
        mockMvc.perform(post("/parlateci-di-inglese/vote").with(user("log_judge").roles("PARLATECI_DI_INGLESE"))
                        .param("squadra", squadra.getId())
                        .param("inglese", "3"))
                .andExpect(status().isOk());

        assertLogContains("Voto inglese parlateci di: 3");
    }

    @Test
    @DisplayName("Log: ProvaTalentoController.vote scrive nel log")
    void provaTalentoVoteLogs() throws Exception {
        mockMvc.perform(post("/prova-talento/vote").with(user("log_judge").roles("PROVA_TALENTO"))
                        .param("squadra", squadra.getId())
                        .param("originalita", "10")
                        .param("multidisciplinareita", "7")
                        .param("tecnica", "12")
                        .param("collaborazione", "8"))
                .andExpect(status().isOk());

        assertLogContains("ProvaTalento");
    }

    @Test
    @DisplayName("Log: CortoGiuriaController.vote scrive nel log")
    void cortoGiuriaVoteLogs() throws Exception {
        mockMvc.perform(post("/corto/vote").with(user("log_judge").roles("CORTO_GIURIA"))
                        .param("squadra", squadra.getId())
                        .param("originalita", "4.0")
                        .param("recitazione", "2.0")
                        .param("regia", "2.0")
                        .param("aderenza", "2.0")
                        .param("lavoro_di_squadra", "2.0"))
                .andExpect(status().isOk());

        assertLogContains("CortoGiuria");
    }

    @Test
    @DisplayName("Log: CortoPopolareController.vote scrive nel log")
    void cortoPopolareVoteLogs() throws Exception {
        mockMvc.perform(post("/corto-popolare/vote").with(user("log_judge").roles("CORTO_POPOLARE"))
                        .param("squadra", squadra.getId())
                        .param("voto", "7"))
                .andExpect(status().isOk());

        assertLogContains("CortoPopolare");
    }

    @Test
    @DisplayName("Log: SemiBattleController.semiBattleVoto scrive nel log")
    void semiBattleVoteLogs() throws Exception {
        mockMvc.perform(post("/semi-battle/voto").with(user("log_judge").roles("BATTLE_DANZA"))
                        .param("categoria", "Danza")
                        .param("ragazzo", ragazzo.getId())
                        .param("voto", "8"))
                .andExpect(status().isOk());

        assertLogContains("VotoSemi");
    }

    @Test
    @DisplayName("Log: FinaleBattleController.finalBattleVoto scrive nel log")
    void finalBattleVoteLogs() throws Exception {
        BattleMode.changeMode();
        mockMvc.perform(post("/final-battle/voto").with(user("log_judge").roles("FINAL_BATTLE_DANZA"))
                        .param("categoria", "Danza")
                        .param("ragazzo", ragazzo.getId())
                        .param("voto", "9"))
                .andExpect(status().isOk());

        assertLogContains("VotoFinale");
    }

    @Test
    @DisplayName("Log: CortoPopolareFinaleController.vote scrive nel log")
    void cortoPopolareFinaleVoteLogs() throws Exception {
        SquadraEntity s1 = new SquadraEntity("S1_finale");
        SquadraEntity s2 = new SquadraEntity("S2_finale");
        SquadraEntity s3 = new SquadraEntity("S3_finale");
        squadraRepository.saveAll(List.of(s1, s2, s3));

        s1.addCortoPopolare(new CortoPopolare(s1, giudice, 10, 1));
        s2.addCortoPopolare(new CortoPopolare(s2, giudice, 10, 2));
        s3.addCortoPopolare(new CortoPopolare(s3, giudice, 10, 3));
        squadraRepository.saveAll(List.of(s1, s2, s3));

        mockMvc.perform(post("/corto-popolare-finale/vote").with(user("log_judge").roles("CORTO_POPOLARE"))
                        .param("squadra1", s1.getId())
                        .param("voto1", "8")
                        .param("squadra2", s2.getId())
                        .param("voto2", "7")
                        .param("squadra3", s3.getId())
                        .param("voto3", "9"))
                .andExpect(status().isOk());

        assertLogContains("Finale:");
    }
}
