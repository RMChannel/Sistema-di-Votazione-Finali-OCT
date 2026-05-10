package com.oct.votazionev3.Controller.Admin;

import com.oct.votazionev3.Model.Giudice.GiudiceEntity;
import com.oct.votazionev3.Model.Giudice.GiudiceService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;

@Controller
public class AdminController {
    private final GiudiceService giudiceService;

    public AdminController(GiudiceService giudiceService) {
        this.giudiceService = giudiceService;
    }

    @GetMapping({"/admin","/admin/"})
    public String admin(Principal principal, Model model) {
        giudiceService.findByUsername(principal.getName()).ifPresent(g -> model.addAttribute("giudice", g));
        return "Admin/admin-home";
    }
}
