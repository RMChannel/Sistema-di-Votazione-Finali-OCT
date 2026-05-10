package com.oct.votazionev3.Controller.Voti.Corto;

import com.oct.votazionev3.Controller.Voti.Metrica;
import com.oct.votazionev3.Model.Giudice.GiudiceEntity;
import com.oct.votazionev3.Model.Giudice.GiudiceService;
import com.oct.votazionev3.Model.Log;
import com.oct.votazionev3.Model.Squadra.SquadraEntity;
import com.oct.votazionev3.Model.Squadra.SquadraService;
import com.oct.votazionev3.Model.Squadra.Voti.CortoGiuria;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;
import java.util.*;

@Controller
public class CortoGiuriaController {
    private final GiudiceService giudiceService;
    private final SquadraService squadraService;
    private final Log log;

    public CortoGiuriaController(GiudiceService giudiceService, SquadraService squadraService, Log log) {
        this.giudiceService = giudiceService;
        this.squadraService = squadraService;
        this.log = log;
    }

    @GetMapping({"/corto","/corto/"})
    public String cortoGiuria(Principal principal, Model model) {
        GiudiceEntity giudice=giudiceService.findByUsername(principal.getName()).get();
        model.addAttribute("giudice",giudice);
        model.addAttribute("titolo","Cortometraggi (Giuria)");
        model.addAttribute("endpoint","/corto/vote");
        List<SquadraEntity> squadre=squadraService.findAll();
        List<SquadraEntity> squadreVotate=new ArrayList<>();
        List<SquadraEntity> squadreNonVotate=new ArrayList<>();

        Map<String, Map<String, Float>> historyMap = new HashMap<>();
        for(SquadraEntity s:squadre) {
            if(s.hasVotedCortoGiuria(giudice)) {
                squadreVotate.add(s);
                Optional<CortoGiuria> voto = s.getCortoGiuria().stream()
                        .filter(v -> v.getGiudice().getUsername().equals(giudice.getUsername()))
                        .findFirst();
                if (voto.isPresent()) {
                    Map<String, Float> scores = new HashMap<>();
                    scores.put("originalita", voto.get().getOriginalita());
                    scores.put("recitazione", voto.get().getRecitazione());
                    scores.put("regia", voto.get().getRegia());
                    scores.put("aderenza", voto.get().getAderenza());
                    scores.put("lavoro_di_squadra", voto.get().getLavoro_di_squadra());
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
        metriche.add(new Metrica(0,5,0.5f,"originalita","Originalità del punto di vista e della sceneggiatura"));
        metriche.add(new Metrica(0,2.5f,0.5f,"recitazione","Recitazione"));
        metriche.add(new Metrica(0,2.5f,0.5f,"regia","Regia e fotografia"));
        metriche.add(new Metrica(0,2.5f,0.5f,"aderenza","Aderenza al tema"));
        metriche.add(new Metrica(0,2.5f,0.5f,"lavoro_di_squadra","Lavoro di squadra"));
        model.addAttribute("metriche",metriche);
        return "select-squadra";
    }

    @PostMapping({"/corto/vote","/corto/vote/"})
    public ResponseEntity<byte[]> vote(Principal principal, Model model,
                               @RequestParam("squadra") String squadra,
                               @RequestParam("originalita") Float originalita,
                               @RequestParam("recitazione") Float recitazione,
                               @RequestParam("regia") Float regia,
                               @RequestParam("aderenza") Float aderenza,
                               @RequestParam("lavoro_di_squadra") Float lavoro_di_squadra
                       ) {
        GiudiceEntity giudice=giudiceService.findByUsername(principal.getName()).get();
        model.addAttribute("giudice",giudice);
        if(originalita==null || recitazione==null || regia==null || aderenza==null || lavoro_di_squadra==null) return ResponseEntity.badRequest().build();
        Optional<SquadraEntity> s=squadraService.findById(squadra);
        if(s.isEmpty()) return ResponseEntity.badRequest().build();
        SquadraEntity squadraEntity=s.get();
        if(squadraEntity.hasVotedCortoGiuria(giudice)) return ResponseEntity.badRequest().build();
        if(originalita>5 || originalita<0 || recitazione>2.5 || recitazione<0 || aderenza>2.5 || aderenza<0 || lavoro_di_squadra>2.5 || lavoro_di_squadra<0) return ResponseEntity.badRequest().build();

        CortoGiuria voto=new CortoGiuria(squadraEntity,giudice,originalita,recitazione,regia,aderenza,lavoro_di_squadra);
        squadraEntity.addCortoGiuria(voto);
        squadraService.save(squadraEntity);

        log.addLog(voto.toString());
        return ResponseEntity.ok().build();
    }
}
