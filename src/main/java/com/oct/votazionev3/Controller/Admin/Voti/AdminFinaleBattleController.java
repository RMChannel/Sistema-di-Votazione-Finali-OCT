package com.oct.votazionev3.Controller.Admin.Voti;

import com.oct.votazionev3.Model.Battle.BattleMode;
import com.oct.votazionev3.Model.Battle.Ragazzo.RagazzoEntity;
import com.oct.votazionev3.Model.Battle.Ragazzo.RagazzoService;
import com.oct.votazionev3.Model.Giudice.GiudiceEntity;
import com.oct.votazionev3.Model.Giudice.GiudiceService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;
import java.util.*;

@Controller
public class AdminFinaleBattleController {
    private final RagazzoService ragazzoService;
    private final GiudiceService giudiceService;

    public AdminFinaleBattleController(RagazzoService ragazzoService, GiudiceService giudiceService) {
        this.ragazzoService = ragazzoService;
        this.giudiceService = giudiceService;
    }

    @GetMapping({"/admin/finale-battle","/admin/finale-battle/"})
    public String finaleBattle(Principal principal, Model model) {
        List<RagazzoEntity> ragazzi = ragazzoService.findAllFinale();
        Map<String, List<RagazzoEntity>> ragazziPerCategoria = new LinkedHashMap<>();
        Map<String, List<GiudiceEntity>> giudiciPerCategoria = new LinkedHashMap<>();
        Map<String, List<GiudiceEntity>> commissionePerCategoria = new LinkedHashMap<>();

        for (String cat : ragazzoService.getCategorie()) {
            List<RagazzoEntity> list = ragazzi.stream()
                    .filter(r -> r.getCategoria().equalsIgnoreCase(cat))
                    .sorted((r1, r2) -> {
                        float v1 = r1.getVotiFinale().isEmpty() ? -1 : r1.votoFinale();
                        float v2 = r2.getVotiFinale().isEmpty() ? -1 : r2.votoFinale();
                        return Float.compare(v2, v1);
                    })
                    .toList();
            ragazziPerCategoria.put(cat, list);
            giudiciPerCategoria.put(cat, giudiceService.findAllByCategoria("BATTLE_" + cat.toUpperCase()));
            commissionePerCategoria.put(cat, giudiceService.findAllByCategoria("COMMISSIONE_BATTLE_" + cat.toUpperCase()));
        }

        model.addAttribute("ragazziPerCategoria", ragazziPerCategoria);
        model.addAttribute("giudiciPerCategoria", giudiciPerCategoria);
        model.addAttribute("commissionePerCategoria", commissionePerCategoria);
        model.addAttribute("mode", BattleMode.isFinal());
        model.addAttribute("giudici", giudiceService.findAll());
        return "Admin/gestione-finale-battle";
    }

    @PostMapping({"/admin/finale-battle/remove","/admin/finale-battle/remove/"})
    public ResponseEntity<Void> remove(Principal principal, Model model, @RequestParam("ragazzo") String ragazzo, @RequestParam("giudice") String giudice) {
        Optional<RagazzoEntity> os = ragazzoService.findById(ragazzo);
        if (os.isPresent()) {
            RagazzoEntity ragazzoEntity = os.get();
            ragazzoEntity.getVotiFinale().removeIf(voto -> voto.getGiudice().getUsername().equals(giudice));
            ragazzoService.save(ragazzoEntity);
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping({"/admin/finale-battle/change-mode","/admin/finale-battle/change-mode/"})
    public ResponseEntity<Void> changeMode() {
        BattleMode.changeMode();
        if(BattleMode.isFinal()) {
            for(String cat : ragazzoService.getCategorie()) {
                List<RagazzoEntity> ragazzi = ragazzoService.findAllByCategoria(cat);
                List<RagazzoEntity> list = ragazzi.stream().sorted((r1, r2) -> {
                    float v1 = r1.getVotiSemi().isEmpty() ? -1 : r1.votoSemi();
                    float v2 = r2.getVotiSemi().isEmpty() ? -1 : r2.votoSemi();
                    return Float.compare(v2, v1);
                }).toList();
                if (list.size() >= 2) {
                    RagazzoEntity r1 = list.get(0);
                    RagazzoEntity r2 = list.get(1);
                    r1.setFinale(true);
                    r2.setFinale(true);
                    ragazzoService.save(r1);
                    ragazzoService.save(r2);
                } else if (list.size() == 1) {
                    RagazzoEntity r1 = list.get(0);
                    r1.setFinale(true);
                    ragazzoService.save(r1);
                }
            }
        }
        else {
            List<RagazzoEntity> ragazzi = ragazzoService.findAll();
            for(RagazzoEntity r : ragazzi) {
                r.setFinale(false);
                r.setVotiFinale(new ArrayList<>());
                ragazzoService.save(r);
            }
        }
        return ResponseEntity.ok().build();
    }
}
