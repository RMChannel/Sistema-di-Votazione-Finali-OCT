package com.oct.votazionev3.Model.Squadra.ExternalClassifica;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service per recuperare la classifica dall'altra piattaforma (VotazioneV1/V2).
 * L'URL base è configurabile tramite application.properties per supportare
 * sia localhost (sviluppo) che service name K8s (produzione).
 */
@Service
public class ExternalClassificaService {

    private static final Logger log = LoggerFactory.getLogger(ExternalClassificaService.class);

    private final RestClient restClient;
    private final String apiCode;

    public ExternalClassificaService(
            @Value("${external.classifica.base-url}") String baseUrl,
            @Value("${external.classifica.api-code}") String apiCode) {
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();
        this.apiCode = apiCode;
    }

    /**
     * Recupera la lista delle squadre con i punteggi dall'altra piattaforma.
     * In caso di errore, ritorna una lista vuota per non bloccare la classifica locale.
     */
    public List<ControlSquadraDTO> fetchClassificaEsterna() {
        try {
            List<ControlSquadraDTO> result = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/admin/getclassifica")
                            .queryParam("apicode", apiCode)
                            .build())
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<ControlSquadraDTO>>() {});

            if (result != null) {
                log.info("Classifica esterna recuperata con successo: {} squadre", result.size());
                return result;
            }
            return Collections.emptyList();
        } catch (Exception e) {
            log.warn("Impossibile recuperare la classifica esterna: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    public Integer fetchNumeroGiudici() {
        try {
            Integer result = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/admin/getngiudici")
                            .queryParam("apicode", apiCode)
                            .build())
                    .retrieve()
                    .body(Integer.class);
            System.out.println(result);
            return result;
        } catch (Exception ignored) {}
        return 0;
    }

    /**
     * Recupera i punteggi esterni come mappa: realName -> punteggioTotaleEsterno.
     * Usa realName come chiave per il matching con il nome locale della squadra.
     */
    public Map<String, Float> fetchPunteggiEsterni() {
        List<ControlSquadraDTO> classificaEsterna = fetchClassificaEsterna();
        return classificaEsterna.stream()
                .collect(Collectors.toMap(
                        ControlSquadraDTO::getRealName,
                        ControlSquadraDTO::getPunteggioTotaleEsterno,
                        (v1, v2) -> v1
                ));
    }

    /**
     * Recupera i dettagli completi come mappa: realName -> ControlSquadraDTO.
     * Usa realName come chiave per il matching con il nome locale della squadra.
     */
    public Map<String, ControlSquadraDTO> fetchDettagliEsterni() {
        List<ControlSquadraDTO> classificaEsterna = fetchClassificaEsterna();
        return classificaEsterna.stream()
                .collect(Collectors.toMap(
                        ControlSquadraDTO::getRealName,
                        dto -> dto,
                        (v1, v2) -> v1
                ));
    }
}
