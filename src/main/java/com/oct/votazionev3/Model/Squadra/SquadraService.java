package com.oct.votazionev3.Model.Squadra;


import com.oct.votazionev3.Model.Squadra.Voti.CortoPopolare;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class SquadraService {
    private final SquadraRepository squadraRepository;

    public SquadraService(SquadraRepository squadraRepository) {
        this.squadraRepository = squadraRepository;
    }

    public List<SquadraEntity> findAll() {
        return squadraRepository.findAll();
    }

    public Optional<SquadraEntity> findById(String id) {
        return squadraRepository.findById(id);
    }

    public Optional<SquadraEntity> findByNome(String nome) {
        return squadraRepository.findByNome(nome);
    }

    @Transactional
    public void save(SquadraEntity squadraEntity) {
        squadraRepository.save(squadraEntity);
    }

    @Transactional
    public void delete(SquadraEntity squadraEntity) {
        squadraRepository.delete(squadraEntity);
    }

    @Transactional
    public void deleteAll() {
        squadraRepository.deleteAll();
    }

    public Optional<SquadraEntity> findBestOfDayCorto(int day) {
        List<SquadraEntity> squadraEntities=findAll();
        Optional<SquadraEntity> best=Optional.empty();
        for (SquadraEntity s : squadraEntities) {
            s.votoCortoPopolare(day);
            if(s.votoCortoPopolare(day) > 0) {
                if(best.isEmpty() || s.votoCortoPopolare(day) > best.get().votoCortoPopolare(day)) {
                    best=Optional.of(s);
                }
            }
        }
        return best;
    }

    public Optional<SquadraEntity> findBestCortoGiuria() {
        List<SquadraEntity> squadraEntities=findAll();
        Optional<SquadraEntity> best=Optional.empty();
        for (SquadraEntity s : squadraEntities) {
            float currentVoto = s.votoCortoFinalePopolare();
            if(currentVoto > 0) {
                if(best.isEmpty() || currentVoto > best.get().votoCortoFinalePopolare()) {
                    best=Optional.of(s);
                }
            }
        }
        return best;
    }
}
