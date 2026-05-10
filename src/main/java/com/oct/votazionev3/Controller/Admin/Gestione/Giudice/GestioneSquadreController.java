package com.oct.votazionev3.Controller.Admin.Gestione.Giudice;

import com.oct.votazionev3.Model.Giudice.GiudiceService;
import com.oct.votazionev3.Model.Squadra.SquadraEntity;
import com.oct.votazionev3.Model.Squadra.SquadraService;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.Principal;
import java.util.Optional;

@Controller
public class GestioneSquadreController {
    private final GiudiceService giudiceService;
    private final SquadraService squadraService;

    public GestioneSquadreController(GiudiceService giudiceService, SquadraService squadraService) {
        this.giudiceService = giudiceService;
        this.squadraService = squadraService;
    }

    @GetMapping({"/admin/gestione-squadre","/admin/gestione-squadre/"})
    public String gestioneSquadre(Principal principal, Model model) {
        giudiceService.findByUsername(principal.getName()).ifPresent(g -> model.addAttribute("giudice", g));
        model.addAttribute("squadre",squadraService.findAll());
        return "Admin/gestione-squadre";
    }

    @PostMapping({"/admin/gestione-squadre/remove-squadra","/admin/gestione-squadre/remove-squadra/"})
    public ResponseEntity<Void> removeSquadra(@RequestParam("squadra") String squadra) {
        Optional<SquadraEntity> os = squadraService.findById(squadra);
        if (os.isPresent()) {
            squadraService.delete(os.get());
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping({"/admin/remove-all-squadre","/admin/remove-all-squadre/"})
    public ResponseEntity<Void> removeAllSquadre() {
        squadraService.deleteAll();
        return ResponseEntity.ok().build();
    }

    @PostMapping({"/admin/gestione-squadre/add-squadra","/admin/gestione-squadre/add-squadra/"})
    public ResponseEntity<Void> addSquadra(@RequestParam("squadra") String squadra) {
        SquadraEntity s = new SquadraEntity(squadra);
        squadraService.save(s);
        return ResponseEntity.ok().build();
    }

    @PostMapping({"/admin/gestione-squadre/add-squadre","/admin/gestione-squadre/add-squadre/"})
    public ResponseEntity<Void> addSquadre(@RequestParam("squadre") String[] squadre) {
        for(String s : squadre) {
            SquadraEntity s1 = new SquadraEntity(s);
            squadraService.save(s1);
        }
        return ResponseEntity.ok().build();
    }

    @PostMapping({"/admin/gestione-squadre/add-squadre-csv","/admin/gestione-squadre/add-squadre-csv/"})
    public ResponseEntity<Void[]> addSquadreCSV(@RequestParam("file") MultipartFile file) {
        if(file.isEmpty()) return ResponseEntity.status(HttpStatus.FOUND).header(HttpHeaders.LOCATION, "/admin/users?error=Il file è vuoto").build();
        try (// Lettura del CSV in ingresso
             Reader reader = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8));
             CSVParser csvParser = new CSVParser(reader, CSVFormat.DEFAULT.withFirstRecordAsHeader())) {
            for (CSVRecord record : csvParser) {
                if (record.size() < 2) continue;
                String nomeReale=record.get(0);
                String username=nomeReale.replace(" ", "_").toLowerCase();
                String istituto=record.get(1);
                if(username.isEmpty() || nomeReale.isEmpty() || istituto.isEmpty()) {
                    continue; // Salta record non validi invece di bloccare tutto
                }

                boolean exists = true;
                if(squadraService.findByNome(nomeReale).isEmpty()) exists = false;

                if (exists) continue; // Salta se già esiste

                SquadraEntity s = new SquadraEntity(nomeReale);
                squadraService.save(s);
            }

            return ResponseEntity.ok().build();
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.FOUND).header(HttpHeaders.LOCATION, "/admin/users?error=Errore durante la lettura del file").build();
        }
    }

    @PostMapping({"/admin/gestione-squadre/change-day","/admin/gestione-squadre/change-day/"})
    public ResponseEntity<Void> changeDay(@RequestParam("squadra") String squadra) {
        Optional<SquadraEntity> os = squadraService.findById(squadra);
        if (os.isPresent()) {
            SquadraEntity s = os.get();
            s.changePrimoGiornoTalento();
            squadraService.save(s);
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }
}