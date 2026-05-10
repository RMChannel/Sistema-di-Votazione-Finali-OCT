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
public class AdminSemiBattleController {
    private final RagazzoService ragazzoService;
    private final GiudiceService giudiceService;

    public AdminSemiBattleController(RagazzoService ragazzoService, GiudiceService giudiceService) {
        this.ragazzoService = ragazzoService;
        this.giudiceService = giudiceService;
    }

    @GetMapping({"/admin/semi-battle","/admin/semi-battle/"})
    public String semiBattle(Principal principal, Model model) {
        List<RagazzoEntity> ragazzi = ragazzoService.findAll();
        Map<String, List<RagazzoEntity>> ragazziPerCategoria = new LinkedHashMap<>();
        Map<String, List<GiudiceEntity>> giudiciPerCategoria = new LinkedHashMap<>();

        for (String cat : ragazzoService.getCategorie()) {
            List<RagazzoEntity> list = ragazzi.stream()
                .filter(r -> r.getCategoria().equalsIgnoreCase(cat))
                .sorted((r1, r2) -> {
                    float v1 = r1.getVotiSemi().isEmpty() ? -1 : r1.votoSemi();
                    float v2 = r2.getVotiSemi().isEmpty() ? -1 : r2.votoSemi();
                    return Float.compare(v2, v1);
                })
                .toList();
            ragazziPerCategoria.put(cat, list);
            giudiciPerCategoria.put(cat, giudiceService.findAllByCategoria("BATTLE_" + cat.toUpperCase()));
        }

        model.addAttribute("ragazziPerCategoria", ragazziPerCategoria);
        model.addAttribute("giudiciPerCategoria", giudiciPerCategoria);
        model.addAttribute("mode",BattleMode.isFinal());
        model.addAttribute("giudici", giudiceService.findAll());
        return "Admin/gestione-semi-battle";
    }

    @PostMapping({"/admin/semi-battle/remove","/admin/semi-battle/remove/"})
    public ResponseEntity<Void> remove(Principal principal, Model model, @RequestParam("ragazzo") String ragazzo, @RequestParam("giudice") String giudice) {
        Optional<RagazzoEntity> os = ragazzoService.findById(ragazzo);
        if (os.isPresent()) {
            RagazzoEntity ragazzoEntity = os.get();
            ragazzoEntity.getVotiSemi().removeIf(voto -> voto.getGiudice().getUsername().equals(giudice));
            ragazzoService.save(ragazzoEntity);
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping({"/admin/semi-battle/change-mode","/admin/semi-battle/change-mode/"})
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
