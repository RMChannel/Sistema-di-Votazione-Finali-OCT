package com.oct.votazionev3.Controller.Admin.Gestione.Giudice;

import com.oct.votazionev3.Model.Giudice.GiudiceEntity;
import com.oct.votazionev3.Model.Giudice.GiudiceService;
import com.oct.votazionev3.Model.PasswordUtility;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Controller
public class GestioneGiudiciController {
    private final GiudiceService giudiceService;

    public GestioneGiudiciController(GiudiceService giudiceService) {
        this.giudiceService = giudiceService;
    }

    @GetMapping({"/admin/gestione-giudici","/admin/gestione-giudici/"})
    public String gestioneGiudici(Principal principal, Model model) {
        giudiceService.findByUsername(principal.getName()).ifPresent(g -> model.addAttribute("giudice", g));
        model.addAttribute("giudici",giudiceService.findAll());
        return "Admin/gestione-giudici";
    }

    @PostMapping({"/admin/gestione-giudici/remove","/admin/gestione-giudici/remove/"})
    public ResponseEntity<Void> removeGiudice(Principal principal, Model model, @RequestParam("giudice") String giudice) {
        Optional<GiudiceEntity> os = giudiceService.findByUsername(giudice);
        if(os.isEmpty()) return ResponseEntity.badRequest().build();
        else {
            GiudiceEntity g = os.get();
            if(g.getUsername().equals(principal.getName())) return ResponseEntity.badRequest().build();
            giudiceService.delete(g);
            return ResponseEntity.ok().build();
        }
    }

    private static final List<String> VALID_ROLES = List.of(
            "ADMIN", "PARLATECI_DI", "PARLATECI_DI_INGLESE", "PROVA_TALENTO",
            "CORTO_GIURIA", "CORTO_POPOLARE", "BATTLE_DANZA", 
            "BATTLE_RECITAZIONE", "BATTLE_CANTO", "BATTLE_MUSICA"
    );

    @PostMapping({"/admin/gestione-giudici/add","/admin/gestione-giudici/add/"})
    public ResponseEntity<Void> addGiudice(
            @RequestParam("username") String username,
            @RequestParam("nome") String nome,
            @RequestParam("password") String password,
            @RequestParam(value = "ruoli", required = false) List<String> ruoli,
            @RequestParam(value = "isCommissione", required = false) Boolean isCommissione) {
            
        if(username == null || username.trim().isEmpty() || username.length() > 50) return ResponseEntity.badRequest().build();
        if(nome == null || nome.trim().isEmpty() || nome.length() > 50) return ResponseEntity.badRequest().build();
        if(password == null || password.trim().isEmpty() || password.length() < 8) return ResponseEntity.badRequest().build();
        
        if(giudiceService.findByUsername(username).isPresent()) return ResponseEntity.badRequest().build();
        
        if(ruoli == null) {
            ruoli = new ArrayList<>();
        }
        for (String s : ruoli) {
            if(!VALID_ROLES.contains(s)) return ResponseEntity.badRequest().build();
        }
        if(isCommissione!=null && isCommissione) {
            ruoli.replaceAll(r -> r.replace("BATTLE_", "COMMISSIONE_BATTLE_"));
        }
        GiudiceEntity giu = new GiudiceEntity(username, nome, PasswordUtility.hashPassword(password), ruoli);
        giudiceService.save(giu);
        return ResponseEntity.ok().build();
    }

    @PostMapping({"/admin/gestione-giudici/edit","/admin/gestione-giudici/edit/"})
    public ResponseEntity<Void> editGiudice(
            @RequestParam("oldUsername") String oldUsername,
            @RequestParam("nome") String nome,
            @RequestParam(value = "password", required = false) String password,
            @RequestParam(value = "ruoli", required = false) List<String> ruoli,
            @RequestParam(value = "isCommissione", required = false) Boolean isCommissione) {
            
        if(nome == null || nome.trim().isEmpty() || nome.length() > 50) return ResponseEntity.badRequest().build();
        
        Optional<GiudiceEntity> os = giudiceService.findByUsername(oldUsername);
        if(os.isEmpty()) return ResponseEntity.badRequest().build();
        GiudiceEntity giu = os.get();

        giu.setRealName(nome);
        
        if(password != null && !password.isEmpty()) {
            if(password.length()<8) return ResponseEntity.badRequest().build();
            giu.setHashPassword(PasswordUtility.hashPassword(password));
        }
        
        if(ruoli == null) {
            ruoli = new ArrayList<>();
        }
        for (String s : ruoli) {
            if (!VALID_ROLES.contains(s)) return ResponseEntity.badRequest().build();
        }
        if(isCommissione!=null && isCommissione) {
            ruoli.replaceAll(r -> r.replace("BATTLE_", "COMMISSIONE_BATTLE_"));
        }
        giu.setRuoli(ruoli);
        
        giudiceService.save(giu);
        return ResponseEntity.ok().build();
    }
}
