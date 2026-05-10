package com.oct.votazionev3.Controller;

import com.oct.votazionev3.Model.Giudice.GiudiceEntity;
import com.oct.votazionev3.Model.Giudice.GiudiceService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;
import java.util.Optional;

@Controller
public class HomeController {
    private final GiudiceService giudiceService;

    public HomeController(GiudiceService giudiceService) {
        this.giudiceService = giudiceService;
    }

    @GetMapping({"/", "/login"})
    public String login(Principal principal) {
        if (principal != null) {
            Optional<GiudiceEntity> g=giudiceService.findByUsername(principal.getName());
            if(g.isPresent()) {
                if(g.get().getRuoli().contains("ADMIN")) return "redirect:/admin";
                return "redirect:/home";
            }
        }
        return "index";
    }

    @GetMapping("/home")
    public String home(Principal principal, Model model) {
        if (principal != null) {
            Optional<GiudiceEntity> g=giudiceService.findByUsername(principal.getName());
            if(g.isPresent()) {
                if(g.get().getRuoli().contains("ADMIN")) return "redirect:/admin";
                model.addAttribute("giudice", g.get());
                model.addAttribute("ruoli", g.get().getRuoli());
                return "home";
            }
        }
        return "redirect:/login";
    }
}