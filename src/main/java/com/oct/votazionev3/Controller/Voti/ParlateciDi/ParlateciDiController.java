package com.oct.votazionev3.Controller.Voti.ParlateciDi;

import com.oct.votazionev3.Controller.Voti.Metrica;
import com.oct.votazionev3.Model.Giudice.GiudiceEntity;
import com.oct.votazionev3.Model.Giudice.GiudiceService;
import com.oct.votazionev3.Model.Log;
import com.oct.votazionev3.Model.Squadra.SquadraEntity;
import com.oct.votazionev3.Model.Squadra.SquadraService;
import com.oct.votazionev3.Model.Squadra.Voti.ParlateciDi;
import com.oct.votazionev3.Model.Squadra.Voti.ParlateciDiIng;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;
import java.util.*;

@Controller
public class ParlateciDiController {
    private final GiudiceService giudiceService;
    private final SquadraService squadraService;
    private final Log log;

    public ParlateciDiController(GiudiceService giudiceService, SquadraService squadraService, Log log) {
        this.giudiceService = giudiceService;
        this.squadraService = squadraService;
        this.log = log;
    }

    @GetMapping({"/parlateci-di","/parlateci-di/"})
    public String parlateciDi(Principal principal, Model model) {
        Optional<GiudiceEntity> oGiudice = giudiceService.findByUsername(principal.getName());
        if (oGiudice.isEmpty()) return "redirect:/login";
        GiudiceEntity giudice = oGiudice.get();

        model.addAttribute("giudice",giudice);
        model.addAttribute("titolo","Parlateci di...");
        model.addAttribute("endpoint","/parlateci-di/vote");
        List<SquadraEntity> squadre=squadraService.findAll();
        List<SquadraEntity> squadreVotate=new ArrayList<>();
        List<SquadraEntity> squadreNonVotate=new ArrayList<>();
        Map<String, Map<String, Integer>> historyMap = new HashMap<>();
        for(SquadraEntity s:squadre) {
            if(s.hasVotedParlateciDi(giudice)) {
                squadreVotate.add(s);
                Optional<ParlateciDi> voto = s.getParlateciDi().stream()
                        .filter(v -> v.getGiudice().getUsername().equals(giudice.getUsername()))
                        .findFirst();
                if (voto.isPresent()) {
                    Map<String, Integer> scores = new HashMap<>();
                    scores.put("individuazione_messaggio", voto.get().getIndividuazione_del_messaggio());
                    scores.put("correttezza_lessicale", voto.get().getCorrettezza_lessicale());
                    scores.put("argomentazione", voto.get().getArgomentazione());
                    scores.put("trattazione", voto.get().getConoscenza_argomento());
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
        model.addAttribute("isParlateci", true);
        List<Metrica> metriche=new ArrayList<>();
        metriche.add(new Metrica(0,10,1,"individuazione_messaggio","Individuazione del Messaggio"));
        metriche.add(new Metrica(0,6,1,"correttezza_lessicale","Correttezza Lessicale"));
        metriche.add(new Metrica(0,10,1,"argomentazione","Capacità espositiva e di argomentazione"));
        metriche.add(new Metrica(0,10,1,"trattazione","Conoscenza e trattazione dell'argomento"));
        model.addAttribute("metriche",metriche);
        return "select-squadra";
    }

    @PostMapping({"/parlateci-di/vote","/parlateci-di/vote/"})
    public ResponseEntity<byte[]> vote(Principal principal, Model model,
                               @RequestParam("squadra") String squadra,
                               @RequestParam("individuazione_messaggio") Integer individuazioneMessaggio,
                               @RequestParam("correttezza_lessicale") Integer correttezzaLessicale,
                               @RequestParam("argomentazione") Integer argomentazione,
                               @RequestParam("trattazione") Integer trattazione
                       ) {
        Optional<GiudiceEntity> oGiudice = giudiceService.findByUsername(principal.getName());
        if (oGiudice.isEmpty()) return ResponseEntity.status(401).build();
        GiudiceEntity giudice = oGiudice.get();

        if(individuazioneMessaggio==null || correttezzaLessicale==null || argomentazione==null || trattazione==null) {
            return ResponseEntity.badRequest().build();
        }
        Optional<SquadraEntity> s=squadraService.findById(squadra);
        if(s.isEmpty()) return ResponseEntity.badRequest().build();

        SquadraEntity squadraEntity=s.get();
        if(squadraEntity.hasVotedParlateciDi(giudice)) return ResponseEntity.badRequest().build();
        if(individuazioneMessaggio<0 || individuazioneMessaggio>10 || correttezzaLessicale<0 || correttezzaLessicale>6 || argomentazione<0 || argomentazione>10 || trattazione<0 || trattazione>10) return ResponseEntity.badRequest().build();

        ParlateciDi voto=new ParlateciDi(squadraEntity,giudice,individuazioneMessaggio,correttezzaLessicale,argomentazione,trattazione);
        squadraEntity.addParlateciDi(voto);
        squadraService.save(squadraEntity);

        log.addLog(voto.toString());
        return ResponseEntity.ok().build();
    }

    @GetMapping({"/parlateci-di-inglese","/parlateci-di-inglese/"})
    public String parlateciDiIng(Principal principal, Model model) {
        Optional<GiudiceEntity> oGiudice = giudiceService.findByUsername(principal.getName());
        if (oGiudice.isEmpty()) return "redirect:/login";
        GiudiceEntity giudice = oGiudice.get();

        model.addAttribute("giudice",giudice);
        model.addAttribute("titolo","Parlateci di... (Inglese)");
        model.addAttribute("endpoint","/parlateci-di-inglese/vote");
        List<SquadraEntity> squadre=squadraService.findAll();
        List<SquadraEntity> squadreVotate=new ArrayList<>();
        List<SquadraEntity> squadreNonVotate=new ArrayList<>();
        Map<String, Map<String, Integer>> historyMap = new HashMap<>();
        for(SquadraEntity s:squadre) {
            if(s.hasVotedParlateciDiIng(giudice)) {
                squadreVotate.add(s);
                Optional<ParlateciDiIng> voto=s.getParlateciDiIng().stream()
                        .filter(v -> v.getGiudice().getUsername().equals(giudice.getUsername()))
                        .findFirst();
                if(voto.isPresent()) {
                    Map<String, Integer> scores = new HashMap<>();
                    scores.put("inglese", voto.get().getParlateci_di_ing());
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
        model.addAttribute("isParlateci", true);
        List<Metrica> metriche=new ArrayList<>();
        metriche.add(new Metrica(0,4,1,"inglese","Inglese"));
        model.addAttribute("metriche",metriche);
        return "select-squadra";
    }

    @PostMapping({"/parlateci-di-inglese/vote","/parlateci-di-inglese/vote/"})
    public ResponseEntity<byte[]> voteIng(Principal principal, Model model,
                                       @RequestParam("squadra") String squadra,
                                       @RequestParam("inglese") Integer inglese
    ) {
        Optional<GiudiceEntity> oGiudice = giudiceService.findByUsername(principal.getName());
        if (oGiudice.isEmpty()) return ResponseEntity.status(401).build();
        GiudiceEntity giudice = oGiudice.get();

        model.addAttribute("giudice",giudice);
        if(inglese==null) {
            return ResponseEntity.badRequest().build();
        }
        Optional<SquadraEntity> s=squadraService.findById(squadra);
        if(s.isEmpty()) return ResponseEntity.badRequest().build();

        SquadraEntity squadraEntity=s.get();
        if(squadraEntity.hasVotedParlateciDiIng(giudice)) return ResponseEntity.badRequest().build();
        if(inglese<0 || inglese>4) return ResponseEntity.badRequest().build();

        squadraEntity.addParlateciDiIng(new ParlateciDiIng(squadraEntity,giudice,inglese));
        squadraService.save(squadraEntity);

        log.addLog("Voto inglese parlateci di: "+inglese+" per "+squadraEntity.getNome()+" di "+giudice.getRealName());
        return ResponseEntity.ok().build();
    }
}
