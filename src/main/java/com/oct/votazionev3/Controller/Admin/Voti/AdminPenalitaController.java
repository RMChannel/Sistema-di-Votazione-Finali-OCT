package com.oct.votazionev3.Controller.Admin.Voti;

import com.oct.votazionev3.Model.Squadra.SquadraEntity;
import com.oct.votazionev3.Model.Squadra.SquadraService;
import com.oct.votazionev3.Model.Squadra.Voti.Penalita;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;
import java.util.Optional;

@Controller
public class AdminPenalitaController {
    private final SquadraService squadraService;

    public AdminPenalitaController(SquadraService squadraService) {
        this.squadraService = squadraService;
    }

    @GetMapping({"/admin/penalita","/admin/penalita/"})
    public String penalita(Principal principal, Model model) {
        model.addAttribute("squadre",squadraService.findAll());
        return "Admin/penalita";
    }

    @PostMapping({"/admin/penalita/add","/admin/penalita/add/"})
    public ResponseEntity<Void> addPenalita(@RequestParam("squadra") String squadra, @RequestParam("penProvaTalento") Boolean penProvaTalento, @RequestParam("penParlateciDi") Boolean penParlateciDi, @RequestParam("penCorto") Integer penCorto, @RequestParam("altro") Integer altro, @RequestParam(value = "motivazione", required = false) String motivazione) {
        if(penProvaTalento==null || penParlateciDi==null || penCorto==null || altro==null) return ResponseEntity.badRequest().build();
        Optional<SquadraEntity> opt=squadraService.findById(squadra);
        if(opt.isEmpty()) return ResponseEntity.badRequest().build();
        SquadraEntity squadraEntity=opt.get();
        Penalita pen=new Penalita(penProvaTalento,penParlateciDi,penCorto,altro, motivazione != null ? motivazione : "");
        squadraEntity.setPenalita(pen);
        squadraService.save(squadraEntity);
        return ResponseEntity.ok().build();
    }
}
