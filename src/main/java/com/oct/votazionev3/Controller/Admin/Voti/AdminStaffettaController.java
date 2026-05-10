package com.oct.votazionev3.Controller.Admin.Voti;

import com.oct.votazionev3.Model.Squadra.SquadraEntity;
import com.oct.votazionev3.Model.Squadra.SquadraService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;
import java.util.Optional;

@Controller
public class AdminStaffettaController {
    private final SquadraService squadraService;

    public AdminStaffettaController(SquadraService squadraService) {
        this.squadraService = squadraService;
    }

    @GetMapping({"/admin/staffetta","/admin/staffetta/"})
    public String staffetta(Principal principal, Model model) {
        model.addAttribute("squadre",squadraService.findAll());
        return "Admin/staffetta";
    }

    @PostMapping({"/admin/staffetta/remove","/admin/staffetta/remove/"})
    public ResponseEntity<Void> remove(Principal principal, Model model, @RequestParam("squadra") String squadra) {
        Optional<SquadraEntity> opt = squadraService.findById(squadra);
        if(opt.isPresent()) {
            SquadraEntity s = opt.get();
            s.setVotoStaffetta(null);
            squadraService.save(s);
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping({"/admin/staffetta/add","/admin/staffetta/add/"})
    public ResponseEntity<Void> add(@RequestParam("squadra") String squadra, @RequestParam("voto") Integer voto) {
        Optional<SquadraEntity> opt = squadraService.findById(squadra);
        if(opt.isPresent() && voto!=null && voto>=0 && voto<=9) {
            SquadraEntity s = opt.get();
            s.setVotoStaffetta(voto);
            squadraService.save(s);
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }
}
