package com.oct.votazionev3.Controller.Admin.Gestione.Battle;

import com.oct.votazionev3.Model.Battle.Ragazzo.RagazzoEntity;
import com.oct.votazionev3.Model.Battle.Ragazzo.RagazzoService;
import com.oct.votazionev3.Model.Giudice.GiudiceService;
import com.oct.votazionev3.Model.Squadra.SquadraEntity;
import com.oct.votazionev3.Model.Squadra.SquadraService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;
import java.util.Optional;

@Controller
public class GestioneRagazziController {
    private final RagazzoService ragazzoService;
    private final GiudiceService giudiceService;
    private final SquadraService squadraService;

    public GestioneRagazziController(RagazzoService ragazzoService, GiudiceService giudiceService, SquadraService squadraService) {
        this.ragazzoService = ragazzoService;
        this.giudiceService = giudiceService;
        this.squadraService = squadraService;
    }

    @GetMapping({"/admin/gestione-ragazzi","/admin/gestione-ragazzi/"})
    public String gestioneRagazzi(Principal principal, Model model) {
        giudiceService.findByUsername(principal.getName()).ifPresent(g -> model.addAttribute("giudice", g));
        model.addAttribute("ragazzi",ragazzoService.findAll());
        model.addAttribute("categorie",ragazzoService.getCategorie());
        model.addAttribute("squadre",squadraService.findAll());
        return "Admin/gestione-ragazzi";
    }

    @PostMapping({"/admin/gestione-ragazzi/remove","/admin/gestione-ragazzi/remove/"})
    public ResponseEntity<Void> removeRagazzo(@RequestParam("ragazzo") String ragazzo) {
        Optional<RagazzoEntity> os=ragazzoService.findById(ragazzo);
        if(os.isPresent()) {
            ragazzoService.delete(os.get());
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping({"/admin/gestione-ragazzi/add","/admin/gestione-ragazzi/add/"})
    public ResponseEntity<Void> addRagazzo(@Valid NewRagazzoForm ragazzoForm, BindingResult bindingResult) {
        if(bindingResult.hasErrors()) return ResponseEntity.badRequest().build();
        Optional<SquadraEntity> opt=squadraService.findById(ragazzoForm.getSquadra());
        if(opt.isEmpty()) return ResponseEntity.badRequest().build();
        SquadraEntity s=opt.get();
        RagazzoEntity ragazzo=new RagazzoEntity(ragazzoForm.getNome(),ragazzoForm.getCognome(),ragazzoForm.getCategoria(), s);
        ragazzo.setFinale(ragazzoForm.isFinale());
        ragazzoService.save(ragazzo);
        return ResponseEntity.ok().build();
    }

    @PostMapping({"/admin/gestione-ragazzi/edit","/admin/gestione-ragazzi/edit/"})
    public ResponseEntity<Void> editRagazzo(@Valid EditRagazzoForm ragazzoForm, BindingResult bindingResult) {
        if(bindingResult.hasErrors()) return ResponseEntity.badRequest().build();
        Optional<RagazzoEntity> os=ragazzoService.findById(ragazzoForm.getUuid());
        if(os.isEmpty()) return ResponseEntity.badRequest().build();
        Optional<SquadraEntity> opt=squadraService.findById(ragazzoForm.getSquadra());
        if(opt.isEmpty()) return ResponseEntity.badRequest().build();
        SquadraEntity s=opt.get();
        RagazzoEntity ragazzo=os.get();
        ragazzo.setNome(ragazzoForm.getNome());
        ragazzo.setCognome(ragazzoForm.getCognome());
        ragazzo.setCategoria(ragazzoForm.getCategoria());
        ragazzo.setFinale(ragazzoForm.isFinale());
        ragazzo.setSquadra(s);
        ragazzoService.save(ragazzo);
        return ResponseEntity.ok().build();
    }
}
