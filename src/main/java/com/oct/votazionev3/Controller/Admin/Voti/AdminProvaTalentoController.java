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
import java.util.List;
import java.util.Optional;

@Controller
public class AdminProvaTalentoController {
    private final SquadraService squadraService;
    private final GiudiceService giudiceService;

    public AdminProvaTalentoController(SquadraService squadraService, GiudiceService giudiceService) {
        this.squadraService = squadraService;
        this.giudiceService = giudiceService;
    }

    @GetMapping({"/admin/prova-talento","/admin/prova-talento/"})
    public String provaTalento(Principal principal, Model model) {
        model.addAttribute("squadre",squadraService.findAll());
        model.addAttribute("giudici",giudiceService.findAllByCategoria("PROVA_TALENTO"));
        return "Admin/prova-talento";
    }

    @PostMapping({"/admin/prova-talento/remove","/admin/prova-talento/remove/"})
    public ResponseEntity<Void> remove(@RequestParam("squadra") String squadra, @RequestParam("giudice") String giudice) {
        Optional<SquadraEntity> os = squadraService.findById(squadra);
        if (os.isPresent()) {
            SquadraEntity s = os.get();
            s.getProvaTalento().removeIf(voto -> voto.getGiudice().getUsername().equals(giudice));
            squadraService.save(s);
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }
}
