package com.oct.votazionev3.Controller.Admin.Voti;

import com.oct.votazionev3.Model.Giudice.GiudiceService;
import com.oct.votazionev3.Model.Squadra.SquadraEntity;
import com.oct.votazionev3.Model.Squadra.SquadraService;
import com.oct.votazionev3.Model.Squadra.Voti.GiornoCortoPopolare;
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
public class AdminCortoController {
    private final SquadraService squadraService;
    private final GiudiceService giudiceService;

    public AdminCortoController(SquadraService squadraService, GiudiceService giudiceService) {
        this.squadraService = squadraService;
        this.giudiceService = giudiceService;
    }

    @GetMapping({"/admin/corto","/admin/corto/"})
    public String corto(Principal principal, Model model, @RequestParam(value = "viewDay", required = false) Integer viewDay) {
        int activeDay = GiornoCortoPopolare.getGiorno();
        if (viewDay == null) {
            viewDay = activeDay;
        }
        model.addAttribute("squadre",squadraService.findAll());
        model.addAttribute("viewDay", viewDay);
        model.addAttribute("activeDay", activeDay);
        model.addAttribute("bestCorto", squadraService.findBestCortoGiuria());

        model.addAttribute("f1", squadraService.findBestOfDayCorto(1).orElse(null));
        model.addAttribute("f2", squadraService.findBestOfDayCorto(2).orElse(null));
        model.addAttribute("f3", squadraService.findBestOfDayCorto(3).orElse(null));

        model.addAttribute("giudici", giudiceService.findAll());
        model.addAttribute("giudiciPopolare", giudiceService.findAllByCategoria("CORTO_POPOLARE"));
        model.addAttribute("giudiciGiuria", giudiceService.findAllByCategoria("CORTO_GIURIA"));
        return "Admin/corto";
    }

    @PostMapping({"/admin/set-active-day","/admin/set-active-day/"})
    public ResponseEntity<Void> setActiveDay(@RequestParam("day") Integer day) {
        if(day==null) return ResponseEntity.badRequest().build();
        else if(day<1 || day>4) return ResponseEntity.badRequest().build();
        else {
            GiornoCortoPopolare.setGiorno(day);
            return ResponseEntity.ok().build();
        }
    }

    @PostMapping({"/admin/corto/remove","/admin/corto/remove/"})
    public ResponseEntity<Void> remove(Principal principal, Model model, @RequestParam("squadra") String squadra, @RequestParam("giudice") String giudice) {
        Optional<SquadraEntity> os = squadraService.findById(squadra);
        if (os.isPresent()) {
            SquadraEntity s = os.get();
            s.getCortoGiuria().removeIf(voto -> voto.getGiudice().getUsername().equals(giudice));
            squadraService.save(s);
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping({"/admin/corto-popolare/remove","/admin/corto-popolare/remove/"})
    public ResponseEntity<Void> removePopolare(Principal principal, Model model, @RequestParam("squadra") String squadra, @RequestParam("giudice") String giudice) {
        Optional<SquadraEntity> os = squadraService.findById(squadra);
        if (os.isPresent()) {
            SquadraEntity s = os.get();
            s.getCortoPopolare().removeIf(voto -> voto.getGiudice().getUsername().equals(giudice));
            squadraService.save(s);
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }
}
