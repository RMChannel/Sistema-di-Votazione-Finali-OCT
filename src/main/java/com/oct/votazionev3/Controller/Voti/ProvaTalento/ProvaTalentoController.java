package com.oct.votazionev3.Controller.Voti.ProvaTalento;

import com.oct.votazionev3.Controller.Voti.Metrica;
import com.oct.votazionev3.Model.Giudice.GiudiceEntity;
import com.oct.votazionev3.Model.Giudice.GiudiceService;
import com.oct.votazionev3.Model.Log;
import com.oct.votazionev3.Model.Squadra.SquadraEntity;
import com.oct.votazionev3.Model.Squadra.SquadraService;
import com.oct.votazionev3.Model.Squadra.Voti.ProvaTalento;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;
import java.util.*;

@Controller
public class ProvaTalentoController {
    private final GiudiceService giudiceService;
    private final SquadraService squadraService;
    private final Log log;

    public ProvaTalentoController(GiudiceService giudiceService, SquadraService squadraService, Log log) {
        this.giudiceService = giudiceService;
        this.squadraService = squadraService;
        this.log = log;
    }

    @GetMapping({"/prova-talento","/prova-talento/"})
    public String provaTalento(Principal principal, Model model) {
        Optional<GiudiceEntity> oGiudice = giudiceService.findByUsername(principal.getName());
        if (oGiudice.isEmpty()) return "redirect:/login";
        GiudiceEntity giudice = oGiudice.get();
        model.addAttribute("giudice",giudice);
        model.addAttribute("titolo","Prova Talento");
        model.addAttribute("endpoint","/prova-talento/vote");
        List<SquadraEntity> squadre=squadraService.findAll();
        List<SquadraEntity> squadreVotate=new ArrayList<>();
        List<SquadraEntity> squadreNonVotate=new ArrayList<>();

        Map<String, Map<String, Integer>> historyMap = new HashMap<>();
        for(SquadraEntity s:squadre) {
            if(s.hasVotedProvaTalento(giudice)) {
                squadreVotate.add(s);
                Optional<ProvaTalento> voto = s.getProvaTalento().stream()
                        .filter(v -> v.getGiudice().getUsername().equals(giudice.getUsername()))
                        .findFirst();
                if (voto.isPresent()) {
                    Map<String, Integer> scores = new HashMap<>();
                    scores.put("originalita", voto.get().getOriginalita());
                    scores.put("multidisciplinareita", voto.get().getMultidisciplinareita());
                    scores.put("tecnica", voto.get().getTecnica());
                    scores.put("collaborazione", voto.get().getCollaborazione());
                    historyMap.put(s.getId(), scores);
                }
            } else {
                squadreNonVotate.add(s);
            }
        }

        model.addAttribute("squadre",squadreNonVotate);
        model.addAttribute("squadreVotate",squadreVotate);
        model.addAttribute("historyMap", historyMap);
        model.addAttribute("isTalentoOrParlateci", true);
        model.addAttribute("isTalento", true);
        List<Metrica> metriche=new ArrayList<>();
        metriche.add(new Metrica(0,15,1,"originalita","Originalità e creatività"));
        metriche.add(new Metrica(0,10,1,"multidisciplinareita","Multidisciplinareità"));
        metriche.add(new Metrica(0,15,1,"tecnica","Tecnica e precisione"));
        metriche.add(new Metrica(0,10,1,"collaborazione","Collaborazione di squadra"));
        model.addAttribute("metriche",metriche);
        return "select-squadra";
    }

    @PostMapping({"/prova-talento/vote","/prova-talento/vote/"})
    public ResponseEntity<byte[]> vote(Principal principal, Model model,
                               @RequestParam("squadra") String squadra,
                               @RequestParam("originalita") Integer originalita,
                               @RequestParam("multidisciplinareita") Integer multidisciplinareita,
                               @RequestParam("tecnica") Integer tecnica,
                               @RequestParam("collaborazione") Integer collaborazione
                       ) {
        Optional<GiudiceEntity> oGiudice = giudiceService.findByUsername(principal.getName());
        if (oGiudice.isEmpty()) return ResponseEntity.status(401).build();
        GiudiceEntity giudice = oGiudice.get();
        if(originalita==null || multidisciplinareita==null || tecnica==null || collaborazione==null) return ResponseEntity.badRequest().build();
        Optional<SquadraEntity> s=squadraService.findById(squadra);
        if(s.isEmpty()) return ResponseEntity.badRequest().build();
        SquadraEntity squadraEntity=s.get();
        if(squadraEntity.hasVotedProvaTalento(giudice)) return ResponseEntity.badRequest().build();
        if(originalita<0 || originalita>15 || multidisciplinareita<0 || multidisciplinareita>10 || tecnica<0 || tecnica>15 || collaborazione<0 || collaborazione>10) return ResponseEntity.badRequest().build();

        ProvaTalento voto=new ProvaTalento(squadraEntity,giudice,originalita,multidisciplinareita,tecnica,collaborazione);
        squadraEntity.addProvaTalento(voto);
        squadraService.save(squadraEntity);

        log.addLog(voto.toString());
        return ResponseEntity.ok().build();
    }
}