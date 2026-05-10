package com.oct.votazionev3.Model.Battle.Ragazzo;

import com.oct.votazionev3.Model.Battle.Voti.VotoFinale;
import com.oct.votazionev3.Model.Battle.Voti.VotoSemi;
import com.oct.votazionev3.Model.Giudice.GiudiceEntity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class RagazzoModelTest {

    @Autowired
    private RagazzoService ragazzoService;

    @Nested
    @DisplayName("Model: RagazzoEntity & VotoSemi")
    class RagazzoEntityModelTests {

        @Test
        @DisplayName("votoSemi() calcola correttamente la media dei voti")
        void votoSemiCalculation() {
            RagazzoEntity r = new RagazzoEntity("Test", "Model", "Danza");
            GiudiceEntity g1 = new GiudiceEntity("j1", "J1", "pwd");
            GiudiceEntity g2 = new GiudiceEntity("j2", "J2", "pwd");
            
            r.addVotoSemi(new VotoSemi(r, g1, 8));
            r.addVotoSemi(new VotoSemi(r, g2, 6));

            assertThat(r.votoSemi()).isEqualTo(7.0f);
        }

        @Test
        @DisplayName("votoFinale() calcola correttamente la media pesata (40/60)")
        void votoFinaleCalculation() {
            RagazzoEntity r = new RagazzoEntity("Test", "Model", "Danza");
            
            // Giudice normale (40%)
            GiudiceEntity gN1 = new GiudiceEntity("n1", "N1", "pwd", List.of("BATTLE_DANZA"));
            // Giudice commissione (60%)
            GiudiceEntity gC1 = new GiudiceEntity("c1", "C1", "pwd", List.of("COMMISSIONE", "BATTLE_DANZA"));

            // Caso 1: Solo voti normali -> Media normale
            r.addVotoFinale(new VotoFinale(r, gN1, 10));
            assertThat(r.votoFinale()).isEqualTo(10.0f);

            // Caso 2: Solo voti commissione -> Media commissione
            RagazzoEntity r2 = new RagazzoEntity("Test2", "Model2", "Danza");
            r2.addVotoFinale(new VotoFinale(r2, gC1, 10));
            assertThat(r2.votoFinale()).isEqualTo(10.0f);

            // Caso 3: Entrambi -> Media pesata
            // Media Normale: 10
            // Media Commissione: 5
            // Risultato: (10 * 0.4) + (5 * 0.6) = 4 + 3 = 7
            r.addVotoFinale(new VotoFinale(r, gC1, 5));
            assertThat(r.votoFinale()).isEqualTo(7.0f);
        }

        @Test
        @DisplayName("hasAlreadyVoted() rileva correttamente se un giudice ha già votato")
        void hasAlreadyVotedWorks() {
            RagazzoEntity r = new RagazzoEntity("Test", "Model", "Danza");
            GiudiceEntity g1 = new GiudiceEntity("j1", "J1", "pwd");
            GiudiceEntity g2 = new GiudiceEntity("j2", "J2", "pwd");

            VotoSemi voto = new VotoSemi(r, g1, 10);
            r.addVotoSemi(voto);

            assertThat(r.hasAlreadyVoted(g1)).isTrue();
            assertThat(r.hasAlreadyVoted(g2)).isFalse();
        }

        @Test
        @DisplayName("addVotoSemi e removeVotoSemi aggiornano correttamente la lista")
        void addRemoveVotoWorks() {
            RagazzoEntity r = new RagazzoEntity("Test", "Model", "Danza");
            GiudiceEntity g1 = new GiudiceEntity("j1", "J1", "pwd");
            VotoSemi voto = new VotoSemi(r, g1, 8);
            
            r.addVotoSemi(voto);
            assertThat(r.getVotiSemi()).hasSize(1);
            assertThat(r.getVotiSemi().getFirst().getRagazzo()).isEqualTo(r);

            r.removeVotoSemi(voto);
            assertThat(r.getVotiSemi()).isEmpty();
        }

        @Test
        @DisplayName("VotoSemi default constructor setta il voto a 0")
        void votoSemiDefault() {
            VotoSemi v = new VotoSemi();
            assertThat(v.getVoto()).isEqualTo(0);
        }

        @Test
        @DisplayName("Getter e Setter coperti per entity")
        void gettersAndSetters() {
            RagazzoEntity r = new RagazzoEntity();
            r.setId("idx");
            r.setNome("N");
            r.setCognome("C");
            r.setCategoria("Cat");

            assertThat(r.getId()).isEqualTo("idx");
            assertThat(r.getNome()).isEqualTo("N");
            assertThat(r.getCognome()).isEqualTo("C");
            assertThat(r.getCategoria()).isEqualTo("Cat");

            List<VotoSemi> vs = List.of(new VotoSemi());
            r.setVotiSemi(vs);
            assertThat(r.getVotiSemi()).isEqualTo(vs);
        }
    }

    @Nested
    @DisplayName("Service: RagazzoService")
    class RagazzoServiceTests {
        @Test
        @DisplayName("isCategoryValid e getCategorie ritornano dati corretti")
        void validCategoriesList() {
            assertThat(ragazzoService.getCategorie()).containsExactly("Danza", "Recitazione", "Canto", "Musica");
            assertThat(ragazzoService.isCategoryValid("Danza")).isTrue();
            assertThat(ragazzoService.isCategoryValid("Magia")).isFalse();
        }

        @Test
        @DisplayName("CRUD base funzionano correttamente")
        void serviceCrud() {
            RagazzoEntity r = new RagazzoEntity("Nome", "Cognome", "Danza");
            ragazzoService.save(r);
            assertThat(r.getId()).isNotNull();

            List<RagazzoEntity> list = ragazzoService.findAllByCategoria("Danza");
            assertThat(list.stream().anyMatch(rag -> rag.getId().equals(r.getId()))).isTrue();

            ragazzoService.delete(r);
            assertThat(ragazzoService.findById(r.getId())).isEmpty();
        }
    }
}
