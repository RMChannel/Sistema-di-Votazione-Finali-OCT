package com.oct.votazionev3.DBPopulator;

import com.oct.votazionev3.Model.Battle.Ragazzo.RagazzoEntity;
import com.oct.votazionev3.Model.Battle.Ragazzo.RagazzoService;
import com.oct.votazionev3.Model.Giudice.GiudiceEntity;
import com.oct.votazionev3.Model.Giudice.GiudiceService;
import com.oct.votazionev3.Model.PasswordUtility;
import com.oct.votazionev3.Model.Squadra.SquadraEntity;
import com.oct.votazionev3.Model.Squadra.SquadraService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Optional;

@Configuration
public class DBPopulator {
    private final GiudiceService giudiceService;
    private final SquadraService squadraService;
    private final RagazzoService ragazzoService;

    public DBPopulator(GiudiceService giudiceService, SquadraService squadraService, RagazzoService ragazzoService) {
        this.giudiceService = giudiceService;
        this.squadraService = squadraService;
        this.ragazzoService = ragazzoService;
    }

    private void populateDB() {
        Optional<GiudiceEntity> g=giudiceService.findByUsername("rcito");
        if(g.isEmpty()) {
            GiudiceEntity giudice = new GiudiceEntity("rcito","Roberto Cito", PasswordUtility.hashPassword("password"));
            giudice.addRuolo("ADMIN");
            giudiceService.save(giudice);
            System.out.println("Admin Roberto creato");
        }
        else {
            System.out.println("Admin Roberto già esistente");
        }
    }

    public void addDemoSquadre() {
        SquadraEntity squadra1 = new SquadraEntity("Squadra 1", true);
        SquadraEntity squadra2 = new SquadraEntity("Squadra 2", true);
        SquadraEntity squadra3 = new SquadraEntity("Squadra 3", true);
        SquadraEntity squadra4 = new SquadraEntity("Squadra 4", true);
        squadraService.save(squadra1);
        squadraService.save(squadra2);
        squadraService.save(squadra3);
        squadraService.save(squadra4);
        System.out.println("Squadre demo aggiunte");
        ragazzoService.save(new RagazzoEntity("Ragazzo","N1","Danza",squadra1));
        ragazzoService.save(new RagazzoEntity("Ragazzo","N2","Danza",squadra2));
        ragazzoService.save(new RagazzoEntity("Ragazzo","N3","Danza",squadra3));
        ragazzoService.save(new RagazzoEntity("Ragazzo","N4","Danza",squadra4));

        ragazzoService.save(new RagazzoEntity("Ragazzo","N1","Recitazione",squadra1));
        ragazzoService.save(new RagazzoEntity("Ragazzo","N2","Recitazione",squadra2));
        ragazzoService.save(new RagazzoEntity("Ragazzo","N3","Recitazione",squadra3));
        ragazzoService.save(new RagazzoEntity("Ragazzo","N4","Recitazione",squadra4));

        ragazzoService.save(new RagazzoEntity("Ragazzo","N1","Canto",squadra1));
        ragazzoService.save(new RagazzoEntity("Ragazzo","N2","Canto",squadra2));
        ragazzoService.save(new RagazzoEntity("Ragazzo","N3","Canto",squadra3));
        ragazzoService.save(new RagazzoEntity("Ragazzo","N4","Canto",squadra4));

        ragazzoService.save(new RagazzoEntity("Ragazzo","N1","Musica",squadra1));
        ragazzoService.save(new RagazzoEntity("Ragazzo","N2","Musica",squadra2));
        ragazzoService.save(new RagazzoEntity("Ragazzo","N3","Musica",squadra3));
        ragazzoService.save(new RagazzoEntity("Ragazzo","N4","Musica",squadra4));
        System.out.println("Ragazzi demo aggiunti");
    }

    @Bean
    CommandLineRunner initDatabase() {
        return args -> {
            populateDB();
        };
    }
}
