package com.oct.votazionev3.Controller.Voti.Battle;

import com.oct.votazionev3.Controller.Voti.Metrica;
import com.oct.votazionev3.Model.Battle.BattleMode;
import com.oct.votazionev3.Model.Battle.Ragazzo.RagazzoEntity;
import com.oct.votazionev3.Model.Battle.Ragazzo.RagazzoService;
import com.oct.votazionev3.Model.Battle.Voti.VotoFinale;
import com.oct.votazionev3.Model.Giudice.GiudiceEntity;
import com.oct.votazionev3.Model.Giudice.GiudiceService;
import com.oct.votazionev3.Model.Log;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;
import java.util.*;

@Controller
public class FinaleBattleController {
    private final GiudiceService giudiceService;
    private final RagazzoService ragazzoService;
    private final Log log;

    public FinaleBattleController(GiudiceService giudiceService, RagazzoService ragazzoService, Log log) {
        this.giudiceService = giudiceService;
        this.ragazzoService = ragazzoService;
        this.log = log;
    }

    @GetMapping({"/final-battle","/final-battle/"})
    public String finalBattle(Principal principal, Model model, @RequestParam String categoria) {
        if(!BattleMode.isFinal()) return "redirect:/battle";
        if(categoria.isEmpty() || !ragazzoService.getCategorie().contains(categoria)) {
            return "redirect:/";
        }
        GiudiceEntity giudice=giudiceService.findByUsername(principal.getName()).get();
        if(!giudice.getRuoli().contains("BATTLE_"+categoria.toUpperCase()) && !giudice.getRuoli().contains("COMMISSIONE_BATTLE_"+categoria.toUpperCase())) return "redirect:/";
        model.addAttribute("giudice",giudice);
        model.addAttribute("categoria",categoria);
        model.addAttribute("titolo","Finali Battle: "+categoria);
        model.addAttribute("endpoint","/final-battle/voto");

        List<RagazzoEntity> ragazzi = ragazzoService.findAllFinaleAndCategoria(categoria);
        List<RagazzoEntity> ragazziVotati = new ArrayList<>();
        List<RagazzoEntity> ragazziNonVotati = new ArrayList<>();
        Map<String, Map<String, Integer>> historyMap = new HashMap<>();

        for(RagazzoEntity r : ragazzi) {
            if(r.hasAlreadyVotedFinal(giudice)) {
                ragazziVotati.add(r);
                Optional<VotoFinale> voto = r.getVotiFinale().stream()
                        .filter(v -> v.getGiudice().getUsername().equals(giudice.getUsername()))
                        .findFirst();
                if (voto.isPresent()) {
                    Map<String, Integer> scores = new HashMap<>();
                    scores.put("voto", voto.get().getVoto());
                    historyMap.put(r.getId(), scores);
                }
            } else {
                ragazziNonVotati.add(r);
            }
        }

        model.addAttribute("ragazzi", ragazziNonVotati);
        model.addAttribute("ragazziVotati", ragazziVotati);
        model.addAttribute("historyMap", historyMap);

        List<Metrica> metriche = new ArrayList<>();
        metriche.add(new Metrica(0, 10, 1, "voto", "Voto Battle"));
        model.addAttribute("metriche", metriche);

        return "Battle/final-battle";
    }

    @PostMapping({"/final-battle/voto","/final-battle/voto/"})
    public ResponseEntity<Void> finalBattleVoto(Principal principal, Model model, @RequestParam String categoria, @RequestParam String ragazzo, @RequestParam Integer voto) {
        if(!BattleMode.isFinal()) return ResponseEntity.badRequest().build();
        if(voto==null || voto<0 || voto>10) return ResponseEntity.badRequest().build();
        Optional<RagazzoEntity> os=ragazzoService.findById(ragazzo);
        if(os.isEmpty()) return ResponseEntity.badRequest().build();
        RagazzoEntity ragazzoEntity=os.get();
        GiudiceEntity giudice=giudiceService.findByUsername(principal.getName()).get();

        if(!giudice.getRuoli().contains("BATTLE_"+categoria.toUpperCase()) && !giudice.getRuoli().contains("COMMISSIONE_BATTLE_"+categoria.toUpperCase())) return ResponseEntity.badRequest().build();
        if(ragazzoEntity.hasAlreadyVotedFinal(giudice)) return ResponseEntity.badRequest().build();

        VotoFinale votoFinale=new VotoFinale(ragazzoEntity,giudice,voto);
        ragazzoEntity.addVotoFinale(votoFinale);
        ragazzoService.save(ragazzoEntity);

        log.addLog(votoFinale.toString());
        return ResponseEntity.ok().build();
    }
}
