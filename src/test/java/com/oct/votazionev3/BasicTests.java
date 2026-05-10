package com.oct.votazionev3;

import com.oct.votazionev3.Controller.Voti.Metrica;
import com.oct.votazionev3.Model.Giudice.CustomUserDetails;
import com.oct.votazionev3.Model.Giudice.GiudiceEntity;
import com.oct.votazionev3.Model.Squadra.SquadraEntity;
import com.oct.votazionev3.Model.Squadra.Voti.CortoGiuria;
import com.oct.votazionev3.Model.Squadra.Voti.CortoPopolare;
import com.oct.votazionev3.Model.Squadra.Voti.ParlateciDi;
import com.oct.votazionev3.Model.Squadra.Voti.ProvaTalento;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class BasicTests {

    @Autowired
    private MockMvc mockMvc;

    // ==================== MODEL: ProvaTalento ====================

    @Nested
    @DisplayName("Model: ProvaTalento")
    class ProvaTalentoModelTests {

        @Test
        @DisplayName("Costruttore di default inizializza tutti i valori a 0")
        void defaultConstructorInitializesToZero() {
            ProvaTalento pt = new ProvaTalento();
            assertThat(pt.getOriginalita()).isZero();
            assertThat(pt.getMultidisciplinareita()).isZero();
            assertThat(pt.getTecnica()).isZero();
            assertThat(pt.getCollaborazione()).isZero();
        }

        @Test
        @DisplayName("votoTotale() calcola la somma corretta")
        void votoTotaleCalculation() {
            GiudiceEntity giudice = new GiudiceEntity("test", "Test", "hash");
            SquadraEntity squadra = new SquadraEntity("Squadra Test");
            ProvaTalento pt = new ProvaTalento(squadra, giudice, 10, 7, 12, 8);
            assertThat(pt.votoTotale()).isEqualTo(37.0f);
        }

        @Test
        @DisplayName("votoTotale() con tutti zero restituisce 0")
        void votoTotaleAllZeros() {
            GiudiceEntity giudice = new GiudiceEntity("test", "Test", "hash");
            SquadraEntity squadra = new SquadraEntity("Squadra Test");
            ProvaTalento pt = new ProvaTalento(squadra, giudice, 0, 0, 0, 0);
            assertThat(pt.votoTotale()).isEqualTo(0.0f);
        }

        @Test
        @DisplayName("votoTotale() con valori massimi restituisce 50")
        void votoTotaleMaxValues() {
            GiudiceEntity giudice = new GiudiceEntity("test", "Test", "hash");
            SquadraEntity squadra = new SquadraEntity("Squadra Test");
            ProvaTalento pt = new ProvaTalento(squadra, giudice, 15, 10, 15, 10);
            assertThat(pt.votoTotale()).isEqualTo(50.0f);
        }

        @Test
        @DisplayName("Setter e getter funzionano correttamente")
        void setterGetterWork() {
            ProvaTalento pt = new ProvaTalento();
            pt.setOriginalita(5);
            pt.setMultidisciplinareita(3);
            pt.setTecnica(7);
            pt.setCollaborazione(4);
            assertThat(pt.getOriginalita()).isEqualTo(5);
            assertThat(pt.getMultidisciplinareita()).isEqualTo(3);
            assertThat(pt.getTecnica()).isEqualTo(7);
            assertThat(pt.getCollaborazione()).isEqualTo(4);
        }
    }

    // ==================== MODEL: ParlateciDi ====================

    @Nested
    @DisplayName("Model: ParlateciDi")
    class ParlateciDiModelTests {

        @Test
        @DisplayName("Costruttore di default inizializza tutti i valori a 0")
        void defaultConstructorInitializesToZero() {
            ParlateciDi pd = new ParlateciDi();
            assertThat(pd.getIndividuazione_del_messaggio()).isZero();
            assertThat(pd.getCorrettezza_lessicale()).isZero();
            assertThat(pd.getArgomentazione()).isZero();
            assertThat(pd.getConoscenza_argomento()).isZero();
        }

        @Test
        @DisplayName("getVotoTotale() calcola la somma corretta")
        void votoTotaleCalculation() {
            GiudiceEntity giudice = new GiudiceEntity("test", "Test", "hash");
            SquadraEntity squadra = new SquadraEntity("Squadra Test");
            ParlateciDi pd = new ParlateciDi(squadra, giudice, 8, 5, 7, 9);
            assertThat(pd.getVotoTotale()).isEqualTo(29);
        }

        @Test
        @DisplayName("getVotoTotale() con tutti zero restituisce 0")
        void votoTotaleAllZeros() {
            GiudiceEntity giudice = new GiudiceEntity("test", "Test", "hash");
            SquadraEntity squadra = new SquadraEntity("Squadra Test");
            ParlateciDi pd = new ParlateciDi(squadra, giudice, 0, 0, 0, 0);
            assertThat(pd.getVotoTotale()).isEqualTo(0);
        }

        @Test
        @DisplayName("getVotoTotale() con valori massimi restituisce 36")
        void votoTotaleMaxValues() {
            GiudiceEntity giudice = new GiudiceEntity("test", "Test", "hash");
            SquadraEntity squadra = new SquadraEntity("Squadra Test");
            ParlateciDi pd = new ParlateciDi(squadra, giudice, 10, 6, 10, 10);
            assertThat(pd.getVotoTotale()).isEqualTo(36);
        }

        @Test
        @DisplayName("Costruttore con 2 argomenti inizializza voti a 0")
        void twoArgConstructor() {
            GiudiceEntity giudice = new GiudiceEntity("test", "Test", "hash");
            SquadraEntity squadra = new SquadraEntity("Squadra Test");
            ParlateciDi pd = new ParlateciDi(squadra, giudice);
            assertThat(pd.getVotoTotale()).isEqualTo(0);
            assertThat(pd.getSquadra()).isEqualTo(squadra);
            assertThat(pd.getGiudice()).isEqualTo(giudice);
        }

        @Test
        @DisplayName("Setter e getter funzionano correttamente")
        void setterGetterWork() {
            ParlateciDi pd = new ParlateciDi();
            pd.setIndividuazione_del_messaggio(8);
            pd.setCorrettezza_lessicale(5);
            pd.setArgomentazione(7);
            pd.setConoscenza_argomento(9);
            assertThat(pd.getIndividuazione_del_messaggio()).isEqualTo(8);
            assertThat(pd.getCorrettezza_lessicale()).isEqualTo(5);
            assertThat(pd.getArgomentazione()).isEqualTo(7);
            assertThat(pd.getConoscenza_argomento()).isEqualTo(9);
        }
    }

    // ==================== MODEL: CortoGiuria ====================

    @Nested
    @DisplayName("Model: CortoGiuria")
    class CortoGiuriaModelTests {

        @Test
        @DisplayName("votoTotale() calcola la somma corretta")
        void votoTotaleCalculation() {
            CortoGiuria cg = new CortoGiuria(null, null, 4.5f, 2.0f, 2.0f, 2.5f, 2.0f);
            assertThat(cg.votoTotale()).isEqualTo(13.0f);
        }

        @Test
        @DisplayName("Setter e getter funzionano correttamente")
        void setterGetterWork() {
            CortoGiuria cg = new CortoGiuria();
            cg.setOriginalita(4.0f);
            cg.setRecitazione(2.0f);
            cg.setRegia(1.5f);
            cg.setAderenza(2.5f);
            cg.setLavoro_di_squadra(2.0f);
            assertThat(cg.getOriginalita()).isEqualTo(4.0f);
            assertThat(cg.getRecitazione()).isEqualTo(2.0f);
            assertThat(cg.getRegia()).isEqualTo(1.5f);
            assertThat(cg.getAderenza()).isEqualTo(2.5f);
            assertThat(cg.getLavoro_di_squadra()).isEqualTo(2.0f);
        }
    }

    // ==================== MODEL: CortoPopolare ====================

    @Nested
    @DisplayName("Model: CortoPopolare")
    class CortoPopolareModelTests {

        @Test
        @DisplayName("Costruttore e getter funzionano correttamente")
        void constructorAndGetters() {
            CortoPopolare cp = new CortoPopolare(null, null, 8, 1);
            assertThat(cp.getVoto()).isEqualTo(8);
            assertThat(cp.getGiorno()).isEqualTo(1);
        }

        @Test
        @DisplayName("Setter funzionano correttamente")
        void settersWork() {
            CortoPopolare cp = new CortoPopolare();
            cp.setVoto(10);
            cp.setGiorno(4);
            assertThat(cp.getVoto()).isEqualTo(10);
            assertThat(cp.getGiorno()).isEqualTo(4);
        }
    }

    // ==================== MODEL: SquadraEntity ====================

    @Nested
    @DisplayName("Model: SquadraEntity")
    class SquadraEntityModelTests {

        @Test
        @DisplayName("Nuova squadra non ha voti")
        void newSquadraHasNoVotes() {
            SquadraEntity squadra = new SquadraEntity("Test");
            assertThat(squadra.getProvaTalento()).isEmpty();
            assertThat(squadra.getParlateciDi()).isEmpty();
            assertThat(squadra.getParlateciDiIng()).isEmpty();
        }

        @Test
        @DisplayName("hasVotedParlateciDiIng con voto presente")
        void hasVotedParlateciDiIngWithVote() {
            SquadraEntity squadra = new SquadraEntity("Test");
            GiudiceEntity giudice = new GiudiceEntity("giudice1", "G1", "hash");
            com.oct.votazionev3.Model.Squadra.Voti.ParlateciDiIng voto = new com.oct.votazionev3.Model.Squadra.Voti.ParlateciDiIng(squadra, giudice, 3);
            squadra.addParlateciDiIng(voto);
            assertThat(squadra.hasVotedParlateciDiIng(giudice)).isTrue();
            assertThat(squadra.getParlateciDiIng()).contains(voto);
            assertThat(squadra.votoParlateciDiIng()).isEqualTo(3.0f);
        }

        @Test
        @DisplayName("getNome e setNome funzionano")
        void getSetNome() {
            SquadraEntity squadra = new SquadraEntity("Originale");
            assertThat(squadra.getNome()).isEqualTo("Originale");
            squadra.setNome("Nuovo");
            assertThat(squadra.getNome()).isEqualTo("Nuovo");
        }

        @Test
        @DisplayName("votoCortoPopolare calcola la media per il giorno specifico")
        void votoCortoPopolareCalculation() {
            SquadraEntity squadra = new SquadraEntity("Test");
            squadra.addCortoPopolare(new CortoPopolare(squadra, null, 8, 1));
            squadra.addCortoPopolare(new CortoPopolare(squadra, null, 10, 1));
            squadra.addCortoPopolare(new CortoPopolare(squadra, null, 5, 2));
            
            assertThat(squadra.votoCortoPopolare(1)).isEqualTo(9.0f);
            assertThat(squadra.votoCortoPopolare(2)).isEqualTo(5.0f);
            assertThat(squadra.votoCortoPopolare(3)).isEqualTo(0.0f);
        }

        @Test
        @DisplayName("votoCortoFinalePopolare calcola la somma per il giorno 4")
        void votoCortoFinalePopolareCalculation() {
            SquadraEntity squadra = new SquadraEntity("Test");
            squadra.addCortoPopolare(new CortoPopolare(squadra, null, 8, 4));
            squadra.addCortoPopolare(new CortoPopolare(squadra, null, 7, 4));
            squadra.addCortoPopolare(new CortoPopolare(squadra, null, 10, 1));
            
            assertThat(squadra.votoCortoFinalePopolare()).isEqualTo(5.0f);
        }
    }

    // ==================== MODEL: GiudiceEntity ====================

    @Nested
    @DisplayName("Model: GiudiceEntity")
    class GiudiceEntityModelTests {

        @Test
        @DisplayName("Costruttore con 3 argomenti")
        void threeArgConstructor() {
            GiudiceEntity g = new GiudiceEntity("user", "Nome Reale", "hash");
            assertThat(g.getUsername()).isEqualTo("user");
            assertThat(g.getRealName()).isEqualTo("Nome Reale");
            assertThat(g.getHashPassword()).isEqualTo("hash");
            assertThat(g.getRuoli()).isEmpty();
        }

        @Test
        @DisplayName("Costruttore con 4 argomenti (con ruoli)")
        void fourArgConstructor() {
            GiudiceEntity g = new GiudiceEntity("user", "Nome", "hash", List.of("ADMIN", "PROVA_TALENTO"));
            assertThat(g.getRuoli()).containsExactly("ADMIN", "PROVA_TALENTO");
        }

        @Test
        @DisplayName("addRuolo e removeRuolo funzionano")
        void addRemoveRuolo() {
            GiudiceEntity g = new GiudiceEntity("user", "Nome", "hash");
            g.addRuolo("ADMIN");
            assertThat(g.getRuoli()).contains("ADMIN");
            g.removeRuolo("ADMIN");
            assertThat(g.getRuoli()).doesNotContain("ADMIN");
        }

        @Test
        @DisplayName("removeRuolo lancia eccezione se ruolo non presente")
        void removeNonExistentRuoloThrows() {
            GiudiceEntity g = new GiudiceEntity("user", "Nome", "hash");
            org.junit.jupiter.api.Assertions.assertThrows(
                    com.oct.votazionev3.Model.Giudice.RuoloNotFoundException.class,
                    () -> g.removeRuolo("NON_ESISTE")
            );
        }

        @Test
        @DisplayName("hasAlreadyVotedFinali ritorna true se presente voto giorno 4")
        void hasAlreadyVotedFinaliTest() {
            GiudiceEntity g = new GiudiceEntity("user", "Nome", "hash");
            assertThat(g.hasAlreadyVotedFinali()).isFalse();
            
            g.getCortoPopolare().add(new CortoPopolare(null, g, 8, 1));
            assertThat(g.hasAlreadyVotedFinali()).isFalse();
            
            g.getCortoPopolare().add(new CortoPopolare(null, g, 10, 4));
            assertThat(g.hasAlreadyVotedFinali()).isTrue();
        }
    }

    // ==================== MODEL: CustomUserDetails ====================

    @Nested
    @DisplayName("Model: CustomUserDetails")
    class CustomUserDetailsTests {

        @Test
        @DisplayName("getAuthorities ritorna i ruoli con prefisso ROLE_")
        void getAuthoritiesReturnsRoles() {
            GiudiceEntity g = new GiudiceEntity("user", "Nome", "hash", List.of("ADMIN", "PROVA_TALENTO"));
            CustomUserDetails cud = new CustomUserDetails(g);
            assertThat(cud.getAuthorities()).extracting("authority")
                    .containsExactlyInAnyOrder("ROLE_ADMIN", "ROLE_PROVA_TALENTO");
        }

        @Test
        @DisplayName("Tutte le proprietà account sono true")
        void accountPropertiesAreTrue() {
            GiudiceEntity g = new GiudiceEntity("user", "Nome", "hash");
            CustomUserDetails cud = new CustomUserDetails(g);
            assertThat(cud.isAccountNonExpired()).isTrue();
            assertThat(cud.isAccountNonLocked()).isTrue();
            assertThat(cud.isCredentialsNonExpired()).isTrue();
            assertThat(cud.isEnabled()).isTrue();
        }

        @Test
        @DisplayName("getUsername e getPassword ritornano i valori corretti")
        void getUsernameAndPassword() {
            GiudiceEntity g = new GiudiceEntity("testuser", "Nome", "hashpwd");
            CustomUserDetails cud = new CustomUserDetails(g);
            assertThat(cud.getUsername()).isEqualTo("testuser");
            assertThat(cud.getPassword()).isEqualTo("hashpwd");
        }
    }

    // ==================== MODEL: Metrica ====================

    @Nested
    @DisplayName("Model: Metrica")
    class MetricaTests {

        @Test
        @DisplayName("Costruttore e getter funzionano")
        void constructorAndGetters() {
            Metrica m = new Metrica(0, 15, 1, "originalita", "Originalità e creatività");
            assertThat(m.getStartValue()).isEqualTo(0);
            assertThat(m.getFinalValue()).isEqualTo(15);
            assertThat(m.getStep()).isEqualTo(1);
            assertThat(m.getNome()).isEqualTo("originalita");
            assertThat(m.getDescrizione()).isEqualTo("Originalità e creatività");
        }
    }

    // ==================== SECURITY: Endpoint Access ====================

    @Nested
    @DisplayName("Security: Accesso Endpoint")
    class SecurityEndpointTests {

        @Test
        @DisplayName("Endpoint pubblici (/login, /) sono accessibili")
        void publicEndpointsAccessible() throws Exception {
            mockMvc.perform(get("/login"))
                    .andExpect(status().isOk());
        }

        @Test
        @DisplayName("Endpoint /admin richiede autenticazione")
        void adminRequiresAuth() throws Exception {
            mockMvc.perform(get("/admin"))
                    .andExpect(status().is3xxRedirection());
        }

        @Test
        @DisplayName("Utente non admin non accede a /admin")
        void nonAdminCannotAccessAdmin() throws Exception {
            mockMvc.perform(get("/admin").with(user("test").roles("PROVA_TALENTO")))
                    .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("Admin accede a /admin")
        void adminCanAccessAdmin() throws Exception {
            mockMvc.perform(get("/admin").with(user("rcito").roles("ADMIN")))
                    .andExpect(status().isOk());
        }

        @Test
        @DisplayName("Endpoint /home richiede autenticazione")
        void homeRequiresAuth() throws Exception {
            mockMvc.perform(get("/home"))
                    .andExpect(status().is3xxRedirection());
        }
    }
}
