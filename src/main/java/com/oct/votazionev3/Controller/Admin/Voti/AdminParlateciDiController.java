package com.oct.votazionev3.Controller.Admin.Voti;

import com.oct.votazionev3.Model.Giudice.GiudiceService;
import com.oct.votazionev3.Model.Squadra.SquadraEntity;
import com.oct.votazionev3.Model.Squadra.SquadraService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;

@Controller
public class AdminParlateciDiController {
    private final SquadraService squadraService;
    private final GiudiceService giudiceService;

    public AdminParlateciDiController(SquadraService squadraService, GiudiceService giudiceService) {
        this.squadraService = squadraService;
        this.giudiceService = giudiceService;
    }

    @GetMapping({"/admin/parlateci-di","/admin/parlateci-di/"})
    public String parlateciDi(Principal principal, Model model) {
        model.addAttribute("squadre",squadraService.findAll());
        model.addAttribute("giudici",giudiceService.findAllByCategoria("PARLATECI_DI"));
        model.addAttribute("giudiciIng",giudiceService.findAllByCategoria("PARLATECI_DI_INGLESE"));
        return "Admin/parlateci-di";
    }

    @PostMapping({"/admin/parlateci-di/remove","/admin/parlateci-di/remove/"})
    public ResponseEntity<Void> remove(@RequestParam("squadra") String squadra, @RequestParam("giudice") String giudice) {
        java.util.Optional<SquadraEntity> os = squadraService.findById(squadra);
        if (os.isPresent()) {
            SquadraEntity s = os.get();
            s.getParlateciDi().removeIf(voto -> voto.getGiudice().getUsername().equals(giudice));
            squadraService.save(s);
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping({"/admin/parlateci-di/remove-ing","/admin/parlateci-di/remove-ing/"})
    public ResponseEntity<Void> removeIng(@RequestParam("squadra") String squadra, @RequestParam("giudice") String giudice) {
        java.util.Optional<SquadraEntity> os = squadraService.findById(squadra);
        if (os.isPresent()) {
            SquadraEntity s = os.get();
            s.getParlateciDiIng().removeIf(voto -> voto.getGiudice().getUsername().equals(giudice));
            squadraService.save(s);
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }
}
