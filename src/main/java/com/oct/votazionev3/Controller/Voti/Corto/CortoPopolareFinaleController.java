package com.oct.votazionev3.Controller.Voti.Corto;

import com.oct.votazionev3.Model.Giudice.GiudiceEntity;
import com.oct.votazionev3.Model.Giudice.GiudiceService;
import com.oct.votazionev3.Model.Log;
import com.oct.votazionev3.Model.Squadra.SquadraEntity;
import com.oct.votazionev3.Model.Squadra.SquadraService;
import com.oct.votazionev3.Model.Squadra.Voti.CortoPopolare;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;
import java.util.Optional;

@Controller
public class CortoPopolareFinaleController {
    private final SquadraService squadraService;
    private final GiudiceService giudiceService;
    private final Log log;

    public CortoPopolareFinaleController(SquadraService squadraService, GiudiceService giudiceService, Log log) {
        this.squadraService = squadraService;
        this.giudiceService = giudiceService;
        this.log = log;
    }

    @GetMapping({"/corto-popolare-finale","/corto-popolare-finale/"})
    public String cortoPopolareFinale(Principal principal, Model model) {
        GiudiceEntity giudice=giudiceService.findByUsername(principal.getName()).get();
        if(giudice.hasAlreadyVotedFinali()) return "CortoPopolareFinale/already-voted";
        model.addAttribute("giudice",giudice);
        Optional<SquadraEntity> op=squadraService.findBestOfDayCorto(1);
        if(op.isEmpty()) return "CortoPopolareFinale/no-voted";
        SquadraEntity s1=op.get();
        op=squadraService.findBestOfDayCorto(2);
        if(op.isEmpty()) return "CortoPopolareFinale/no-voted";
        SquadraEntity s2=op.get();
        op=squadraService.findBestOfDayCorto(3);
        if(op.isEmpty()) return "CortoPopolareFinale/no-voted";
        SquadraEntity s3=op.get();
        model.addAttribute("s1",s1);
        model.addAttribute("s2",s2);
        model.addAttribute("s3",s3);
        return "CortoPopolareFinale/corto-popolare-finale";
    }

    @PostMapping({"/corto-popolare-finale/vote","/corto-popolare-finale/vote/"})
    public ResponseEntity<Void> vote(Principal principal,
                                     @RequestParam("squadra1") String squadra1, @RequestParam("voto1") Integer voto1,
                                     @RequestParam("squadra2") String squadra2, @RequestParam("voto2") Integer voto2,
                                     @RequestParam("squadra3") String squadra3, @RequestParam("voto3") Integer voto3) {
        GiudiceEntity giudice=giudiceService.findByUsername(principal.getName()).get();
        if(giudice.hasAlreadyVotedFinali()) return ResponseEntity.badRequest().build();

        if(voto1 == null || voto2 == null || voto3 == null) return ResponseEntity.badRequest().build();
        if(voto1 < 0 || voto1 > 10 || voto2 < 0 || voto2 > 10 || voto3 < 0 || voto3 > 10) return ResponseEntity.badRequest().build();

        processVote(squadra1, voto1, giudice);
        processVote(squadra2, voto2, giudice);
        processVote(squadra3, voto3, giudice);

        return ResponseEntity.ok().build();
    }

    private void processVote(String squadraId, Integer voto, GiudiceEntity giudice) {
        Optional<SquadraEntity> s = squadraService.findById(squadraId);
        if (s.isPresent()) {
            SquadraEntity squadraEntity = s.get();
            CortoPopolare votoFinale = new CortoPopolare(squadraEntity, giudice, voto, 4);
            squadraEntity.addCortoPopolare(votoFinale);
            squadraService.save(squadraEntity);
            log.addLog("Finale: " + votoFinale);
        }
    }
}
