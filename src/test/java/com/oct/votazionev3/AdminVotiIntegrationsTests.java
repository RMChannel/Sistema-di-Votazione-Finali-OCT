package com.oct.votazionev3;

import com.oct.votazionev3.Model.Battle.Ragazzo.RagazzoEntity;
import com.oct.votazionev3.Model.Giudice.GiudiceEntity;
import com.oct.votazionev3.Model.Squadra.SquadraEntity;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AdminVotiIntegrationsTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EntityManager entityManager;

    @BeforeEach
    void setUp() {
        // Pulizia e setup giudici con ruoli specifici
        GiudiceEntity g1 = new GiudiceEntity("giudice1", "Giudice P1", "pass");
        g1.addRuolo("PARLATECI_DI");
        g1.addRuolo("PROVA_TALENTO");
        g1.addRuolo("BATTLE_DANZA");
        
        GiudiceEntity g2 = new GiudiceEntity("giudice2", "Giudice P2", "pass");
        g2.addRuolo("PARLATECI_DI");
        g2.addRuolo("BATTLE_DANZA");
        
        GiudiceEntity g3 = new GiudiceEntity("giudice3", "Giudice Ing", "pass");
        g3.addRuolo("PARLATECI_DI_INGLESE");
        g3.addRuolo("COMMISSIONE_BATTLE_DANZA");
        g3.addRuolo("CORTO_GIURIA");

        GiudiceEntity g4 = new GiudiceEntity("giudice4", "Giudice Pop", "pass");
        g4.addRuolo("CORTO_POPOLARE");

        entityManager.persist(g1);
        entityManager.persist(g2);
        entityManager.persist(g3);
        entityManager.persist(g4);
        
        SquadraEntity s1 = new SquadraEntity("Squadra Test");
        entityManager.persist(s1);
        
        RagazzoEntity r1 = new RagazzoEntity("Mario", "Rossi", "Danza", s1);
        r1.setFinale(true);
        entityManager.persist(r1);
        
        entityManager.flush();
    }

    @Test
    @DisplayName("AdminParlateciDiController filtra correttamente i giudici per categoria")
    void parlateciDiFilteringTest() throws Exception {
        mockMvc.perform(get("/admin/parlateci-di").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(model().attribute("giudici", hasItem(hasProperty("username", is("giudice1")))))
                .andExpect(model().attribute("giudici", hasItem(hasProperty("username", is("giudice2")))))
                .andExpect(model().attribute("giudiciIng", hasItem(hasProperty("username", is("giudice3")))))
                .andExpect(content().string(containsString("/" + (entityManager.createQuery("SELECT COUNT(g) FROM GiudiceEntity g join g.ruoli r WHERE r = 'PARLATECI_DI'", Long.class).getSingleResult()))))
                .andExpect(content().string(containsString("/" + (entityManager.createQuery("SELECT COUNT(g) FROM GiudiceEntity g join g.ruoli r WHERE r = 'PARLATECI_DI_INGLESE'", Long.class).getSingleResult()))));
    }

    @Test
    @DisplayName("AdminProvaTalentoController filtra correttamente i giudici per categoria")
    void provaTalentoFilteringTest() throws Exception {
        mockMvc.perform(get("/admin/prova-talento").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(model().attribute("giudici", hasItem(hasProperty("username", is("giudice1")))))
                .andExpect(model().attribute("giudici", not(hasItem(hasProperty("username", is("giudice2"))))))
                .andExpect(content().string(containsString("/" + (entityManager.createQuery("SELECT COUNT(g) FROM GiudiceEntity g join g.ruoli r WHERE r = 'PROVA_TALENTO'", Long.class).getSingleResult()))));
    }

    @Test
    @DisplayName("AdminSemiBattleController filtra correttamente i giudici per categoria")
    void semiBattleFilteringTest() throws Exception {
        mockMvc.perform(get("/admin/semi-battle").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(model().attribute("giudiciPerCategoria", hasKey("Danza")))
                .andExpect(model().attribute("giudiciPerCategoria", hasEntry(is("Danza"), hasSize(greaterThanOrEqualTo(2)))))
                .andExpect(content().string(containsString("/" + (entityManager.createQuery("SELECT COUNT(g) FROM GiudiceEntity g join g.ruoli r WHERE r = 'BATTLE_DANZA'", Long.class).getSingleResult()))));
    }

    @Test
    @DisplayName("AdminFinaleBattleController filtra correttamente i giudici per categoria e commissione")
    void finaleBattleFilteringTest() throws Exception {
        mockMvc.perform(get("/admin/finale-battle").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(model().attribute("giudiciPerCategoria", hasKey("Danza")))
                .andExpect(model().attribute("commissionePerCategoria", hasKey("Danza")))
                .andExpect(model().attribute("giudiciPerCategoria", hasEntry(is("Danza"), hasItem(hasProperty("username", is("giudice1"))))))
                .andExpect(model().attribute("commissionePerCategoria", hasEntry(is("Danza"), hasItem(hasProperty("username", is("giudice3"))))))
                .andExpect(content().string(containsString("N: 0/" + (entityManager.createQuery("SELECT COUNT(g) FROM GiudiceEntity g join g.ruoli r WHERE r = 'BATTLE_DANZA'", Long.class).getSingleResult()))))
                .andExpect(content().string(containsString("C: 0/" + (entityManager.createQuery("SELECT COUNT(g) FROM GiudiceEntity g join g.ruoli r WHERE r = 'COMMISSIONE_BATTLE_DANZA'", Long.class).getSingleResult()))));
    }

    @Test
    @DisplayName("AdminCortoController filtra correttamente i giudici per categoria")
    void cortoFilteringTest() throws Exception {
        mockMvc.perform(get("/admin/corto").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(model().attribute("giudiciPopolare", hasItem(hasProperty("username", is("giudice4")))))
                .andExpect(model().attribute("giudiciGiuria", hasItem(hasProperty("username", is("giudice3")))))
                .andExpect(content().string(containsString("/" + (entityManager.createQuery("SELECT COUNT(g) FROM GiudiceEntity g join g.ruoli r WHERE r = 'CORTO_POPOLARE'", Long.class).getSingleResult()))))
                .andExpect(content().string(containsString("/" + (entityManager.createQuery("SELECT COUNT(g) FROM GiudiceEntity g join g.ruoli r WHERE r = 'CORTO_GIURIA'", Long.class).getSingleResult()))));
    }

    @Test
    @DisplayName("La classifica generale assegna correttamente il bonus corto di 1 punto")
    void generalRankingWithBonusCortoTest() throws Exception {
        // Recuperiamo la squadra creata nel setUp
        SquadraEntity s1 = entityManager.createQuery("SELECT s FROM SquadraEntity s WHERE s.nome = 'Squadra Test'", SquadraEntity.class).getSingleResult();
        GiudiceEntity g4 = entityManager.find(GiudiceEntity.class, "giudice4"); // Giudice Popolare

        // Aggiungiamo un voto popolare per rendere s1 vincitrice del corto
        com.oct.votazionev3.Model.Squadra.Voti.CortoPopolare cp = new com.oct.votazionev3.Model.Squadra.Voti.CortoPopolare(s1, g4, 10, 4); // Giorno 4 (Finale)
        s1.addCortoPopolare(cp);
        entityManager.persist(cp);
        entityManager.flush();

        mockMvc.perform(get("/admin/classifica").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("bestCorto"))
                .andExpect(model().attribute("bestCorto", hasProperty("present", is(true))))
                .andExpect(content().string(containsString("1 Bonus Pop.")));
    }
}
