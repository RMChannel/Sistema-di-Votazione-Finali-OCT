package com.oct.votazionev3.Controller.Admin.Voti;

import com.oct.votazionev3.Model.Battle.Ragazzo.RagazzoEntity;
import com.oct.votazionev3.Model.Battle.Ragazzo.RagazzoService;
import com.oct.votazionev3.Model.Squadra.ExternalClassifica.ControlSquadraDTO;
import com.oct.votazionev3.Model.Squadra.ExternalClassifica.ExternalClassificaService;
import com.oct.votazionev3.Model.Squadra.SquadraEntity;
import com.oct.votazionev3.Model.Squadra.SquadraService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.io.IOException;
import java.io.PrintWriter;
import java.security.Principal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
public class ClassificaController {
    private final SquadraService squadraService;
    private final RagazzoService ragazzoService;
    private final ExternalClassificaService externalClassificaService;

    public ClassificaController(SquadraService squadraService, RagazzoService ragazzoService,
                                ExternalClassificaService externalClassificaService) {
        this.squadraService = squadraService;
        this.ragazzoService = ragazzoService;
        this.externalClassificaService = externalClassificaService;
    }

    /**
     * Struttura dati interna che raccoglie tutti i dati calcolati della classifica,
     * riutilizzata sia dalla vista HTML sia dall'export CSV.
     */
    private record ClassificaData(
            List<SquadraEntity> squadre,
            Optional<SquadraEntity> bestCorto,
            HashMap<String, Integer> battlePoints,
            HashMap<String, Float> votiGiudiciEsterni,
            HashMap<String, Integer> votiSquadreEsterni,
            HashMap<String, Integer> bonusVotiSquadre,
            HashMap<String, Float> punteggiEsterni,
            boolean paritaVotiSquadre
    ) {}

    /**
     * Calcola tutti i dati della classifica (punteggi, bonus, ordinamento).
     */
    private ClassificaData buildClassificaData() {
        List<SquadraEntity> squadre = squadraService.findAll();
        Optional<SquadraEntity> bestCorto = squadraService.findBestCortoGiuria();
        HashMap<String, Integer> battlePoints = new HashMap<>();
        for (SquadraEntity s : squadre) {
            int points = 0;
            for(RagazzoEntity r : s.getRagazzi()) {
                if(ragazzoService.isRagazzoVincitore(r)) {
                    points++;
                }
            }
            battlePoints.put(s.getId(), points);
        }

        //Recupero i giudici dall'altra piattaforma
        Integer nGiudici= externalClassificaService.fetchNumeroGiudici();
        if(nGiudici==null) nGiudici=0;

        // Recupera i punteggi dall'altra piattaforma (matching per nome squadra)
        Map<String, ControlSquadraDTO> dettagliEsterni = externalClassificaService.fetchDettagliEsterni();
        HashMap<String, Float> votiGiudiciEsterni = new HashMap<>();
        HashMap<String, Integer> votiSquadreEsterni = new HashMap<>();

        for (SquadraEntity s : squadre) {
            ControlSquadraDTO esterno = dettagliEsterni.get(s.getNome());
            if (esterno != null) {
                votiGiudiciEsterni.put(s.getNome(), esterno.getTotaleVotiGiudici()/nGiudici);
                votiSquadreEsterni.put(s.getNome(), esterno.getCountVotiSquadre());
            } else {
                votiGiudiciEsterni.put(s.getNome(), 0f);
                votiSquadreEsterni.put(s.getNome(), 0);
            }
        }

        // Calcola il bonus per voti squadre: 1 punto solo alla squadra con più voti,
        // in caso di parità nessuno riceve il punto
        int maxVotiSquadre = votiSquadreEsterni.values().stream()
                .mapToInt(Integer::intValue)
                .max()
                .orElse(0);

        boolean paritaVotiSquadre = false;
        HashMap<String, Integer> bonusVotiSquadre = new HashMap<>();

        if (maxVotiSquadre > 0) {
            long countMax = votiSquadreEsterni.values().stream()
                    .filter(v -> v == maxVotiSquadre)
                    .count();

            if (countMax == 1) {
                // Una sola squadra ha il massimo: riceve 1 punto bonus
                for (Map.Entry<String, Integer> entry : votiSquadreEsterni.entrySet()) {
                    bonusVotiSquadre.put(entry.getKey(), entry.getValue() == maxVotiSquadre ? 1 : 0);
                }
            } else {
                // Parità: nessuno riceve il bonus
                paritaVotiSquadre = true;
                for (String nome : votiSquadreEsterni.keySet()) {
                    bonusVotiSquadre.put(nome, 0);
                }
            }
        } else {
            for (String nome : votiSquadreEsterni.keySet()) {
                bonusVotiSquadre.put(nome, 0);
            }
        }

        // Calcola punteggio esterno totale: voti giudici + bonus (0 o 1)
        HashMap<String, Float> punteggiEsterni = new HashMap<>();
        for (SquadraEntity s : squadre) {
            float votiGiudici = votiGiudiciEsterni.getOrDefault(s.getNome(), 0f);
            int bonus = bonusVotiSquadre.getOrDefault(s.getNome(), 0);
            punteggiEsterni.put(s.getNome(), votiGiudici + bonus);
        }

        // Ordina includendo i punteggi esterni nel totale e il bonus corto
        squadre.sort((s1, s2) -> {
            float bonusCorto1 = (bestCorto.isPresent() && bestCorto.get().getId().equals(s1.getId())) ? 1f : 0f;
            float total1 = s1.getVotoTotaleGara()
                    + battlePoints.getOrDefault(s1.getId(), 0)
                    + punteggiEsterni.getOrDefault(s1.getNome(), 0f)
                    + bonusCorto1;

            float bonusCorto2 = (bestCorto.isPresent() && bestCorto.get().getId().equals(s2.getId())) ? 1f : 0f;
            float total2 = s2.getVotoTotaleGara()
                    + battlePoints.getOrDefault(s2.getId(), 0)
                    + punteggiEsterni.getOrDefault(s2.getNome(), 0f)
                    + bonusCorto2;
            return Float.compare(total2, total1);
        });

        return new ClassificaData(squadre, bestCorto, battlePoints,
                votiGiudiciEsterni, votiSquadreEsterni, bonusVotiSquadre,
                punteggiEsterni, paritaVotiSquadre);
    }

    @GetMapping({"/admin/classifica","/admin/classifica/"})
    public String classifica(Principal principal, Model model) {
        ClassificaData data = buildClassificaData();

        model.addAttribute("squadre", data.squadre());
        model.addAttribute("battlePoints", data.battlePoints());
        model.addAttribute("punteggiEsterni", data.punteggiEsterni());
        model.addAttribute("votiGiudiciEsterni", data.votiGiudiciEsterni());
        model.addAttribute("votiSquadreEsterni", data.votiSquadreEsterni());
        model.addAttribute("bonusVotiSquadre", data.bonusVotiSquadre());
        model.addAttribute("paritaVotiSquadre", data.paritaVotiSquadre());
        model.addAttribute("bestCorto", data.bestCorto());
        return "Admin/classifica";
    }

    @GetMapping("/admin/classifica/export-csv")
    public void exportCsv(HttpServletResponse response) throws IOException {
        ClassificaData data = buildClassificaData();

        response.setContentType("text/csv; charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"classifica.csv\"");
        // BOM UTF-8 per compatibilità Excel
        response.getOutputStream().write(new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF});

        PrintWriter writer = new PrintWriter(response.getOutputStream(), true);
        // Intestazione
        writer.println("Posizione;Squadra;Parlateci Di;Staffetta;Corto;Prova Talento;Battle;Penalità;Voti Giudici (Est.);Bonus Foto;Totale");

        int pos = 1;
        for (SquadraEntity s : data.squadre()) {
            float bonusCorto = (data.bestCorto().isPresent() && data.bestCorto().get().getId().equals(s.getId())) ? 1f : 0f;
            float totale = s.getVotoTotaleGara()
                    + data.battlePoints().getOrDefault(s.getId(), 0)
                    + data.punteggiEsterni().getOrDefault(s.getNome(), 0f)
                    + bonusCorto;

            String cortoLabel = String.format("%.2f", s.votoCortoGiuria());
            if (bonusCorto > 0) {
                cortoLabel += " (+1 Bonus Pop.)";
            }

            writer.printf("%d;%s;%.2f;%s;%s;%.2f;%d;%d;%.2f;%d;%.2f%n",
                    pos++,
                    escapeCsv(s.getNome()),
                    s.votoParlateciDi(),
                    s.getVotoStaffetta() != null ? s.getVotoStaffetta().toString() : "0",
                    cortoLabel,
                    s.votoProvaTalento(),
                    data.battlePoints().getOrDefault(s.getId(), 0),
                    s.getPenalita() != null ? s.getPenalita().totale() : 0,
                    data.votiGiudiciEsterni().getOrDefault(s.getNome(), 0f),
                    data.bonusVotiSquadre().getOrDefault(s.getNome(), 0),
                    totale
            );
        }

        writer.flush();
    }

    /**
     * Esegue l'escape di un campo CSV (separatore ;) racchiudendolo tra virgolette se necessario.
     */
    private String escapeCsv(String value) {
        if (value == null) return "";
        if (value.contains(";") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}

