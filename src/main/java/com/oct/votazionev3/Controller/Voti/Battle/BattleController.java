package com.oct.votazionev3.Controller.Voti.Battle;

import com.oct.votazionev3.Model.Battle.BattleMode;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class BattleController {
    @GetMapping("/battle")
    public String battle(@RequestParam String categoria) {
        if(BattleMode.isFinal()) {
            return "redirect:/final-battle?categoria=" + categoria;
        }
        else {
            return "redirect:/semi-battle?categoria=" + categoria;
        }
    }
}
