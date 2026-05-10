package com.oct.votazionev3.Controller.Voti.Corto;

import com.oct.votazionev3.Controller.Voti.Metrica;
import com.oct.votazionev3.Model.Giudice.GiudiceEntity;
import com.oct.votazionev3.Model.Giudice.GiudiceService;
import com.oct.votazionev3.Model.Log;
import com.oct.votazionev3.Model.Squadra.SquadraEntity;
import com.oct.votazionev3.Model.Squadra.SquadraService;
import com.oct.votazionev3.Model.Squadra.Voti.CortoPopolare;
import com.oct.votazionev3.Model.Squadra.Voti.GiornoCortoPopolare;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;
import java.util.*;

@Controller
public class CortoPopolareController {
    private final GiudiceService giudiceService;
    private final SquadraService squadraService;
    private final Log log;

    public CortoPopolareController(GiudiceService giudiceService, SquadraService squadraService, Log log) {
        this.giudiceService = giudiceService;
        this.squadraService = squadraService;
        this.log = log;
    }

    @GetMapping({"/corto-popolare","/corto-popolare/"})
    public String cortoPopolare(Principal principal, Model model) {
        GiudiceEntity giudice=giudiceService.findByUsername(principal.getName()).get();
        model.addAttribute("giudice",giudice);
        model.addAttribute("titolo","Cortometraggi (Commissione Popolare)");
        model.addAttribute("endpoint","/corto-popolare/vote");
        List<SquadraEntity> squadre=squadraService.findAll();
        List<SquadraEntity> squadreVotate=new ArrayList<>();
        List<SquadraEntity> squadreNonVotate=new ArrayList<>();

        Map<String, Map<String, Integer>> historyMap = new HashMap<>();
        for(SquadraEntity s:squadre) {
            if(s.hasVotedCortoPopolare(giudice)) {
                squadreVotate.add(s);
                Optional<CortoPopolare> voto = s.getCortoPopolare().stream()
                        .filter(v -> v.getGiudice().getUsername().equals(giudice.getUsername()))
                        .findFirst();
                if (voto.isPresent()) {
                    Map<String, Integer> scores = new HashMap<>();
                    scores.put("voto", voto.get().getVoto());
                    scores.put("giorno",voto.get().getGiorno());
                    historyMap.put(s.getId(), scores);
                }
            } else {
                squadreNonVotate.add(s);
            }
        }

        model.addAttribute("squadre",squadreNonVotate);
        model.addAttribute("squadreVotate",squadreVotate);
        model.addAttribute("historyMap", historyMap);
        List<Metrica> metriche=new ArrayList<>();
        metriche.add(new Metrica(0,10,1,"voto","Voto"));
        model.addAttribute("metriche",metriche);
        return "select-squadra";
    }

    @PostMapping({"/corto-popolare/vote","/corto-popolare/vote/"})
    public ResponseEntity<byte[]> vote(Principal principal, Model model,
                               @RequestParam("squadra") String squadra,
                               @RequestParam("voto") Integer voto
    ) {
        GiudiceEntity giudice=giudiceService.findByUsername(principal.getName()).get();
        model.addAttribute("giudice",giudice);
        if(voto==null) return ResponseEntity.badRequest().build();
        Optional<SquadraEntity> s=squadraService.findById(squadra);
        if(s.isEmpty()) return ResponseEntity.badRequest().build();
        SquadraEntity squadraEntity=s.get();
        if(squadraEntity.hasVotedCortoPopolare(giudice)) return ResponseEntity.badRequest().build();
        if(voto<0 || voto>10) return ResponseEntity.badRequest().build();

        CortoPopolare votoCorto=new CortoPopolare(squadraEntity,giudice,voto, GiornoCortoPopolare.getGiorno());
        squadraEntity.addCortoPopolare(votoCorto);
        squadraService.save(squadraEntity);

        log.addLog(votoCorto.toString());
        return ResponseEntity.ok().build();
    }
}
