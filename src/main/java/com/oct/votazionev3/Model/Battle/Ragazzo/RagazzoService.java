package com.oct.votazionev3.Model.Battle.Ragazzo;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class RagazzoService {
    private final RagazzoRepository ragazzoRepository;
    private final ArrayList<String> categorie = new ArrayList<>();

    public RagazzoService(RagazzoRepository ragazzoRepository) {
        this.ragazzoRepository = ragazzoRepository;
        //Categorie valide
        categorie.add("Danza");
        categorie.add("Recitazione");
        categorie.add("Canto");
        categorie.add("Musica");
    }

    public List<RagazzoEntity> findAll() {
        return ragazzoRepository.findAll();
    }

    public Optional<RagazzoEntity> findById(String id) {
        return ragazzoRepository.findById(id);
    }

    public void save(RagazzoEntity ragazzoEntity) {
        ragazzoRepository.save(ragazzoEntity);
    }

    public void delete(RagazzoEntity ragazzoEntity) {
        ragazzoRepository.delete(ragazzoEntity);
    }

    public boolean isCategoryValid(String categoria) {
        return categorie.contains(categoria);
    }

    public List<String> getCategorie() {
        return categorie;
    }

    public List<RagazzoEntity> findAllByCategoria(String categoria) {
        return ragazzoRepository.findAllByCategoria(categoria);
    }

    public List<RagazzoEntity> findAllFinaleAndCategoria(String categoria) {
        return ragazzoRepository.findAllByCategoriaAndFinale(categoria, true);
    }

    public List<RagazzoEntity> findAllFinale() {
        return ragazzoRepository.findAllByFinale(true);
    }

    public boolean isRagazzoVincitore(RagazzoEntity ragazzo) {
        if(!ragazzo.isFinale() || ragazzo.votoFinale()==0) return false;
        List<RagazzoEntity> ragazzi = findAllFinaleAndCategoria(ragazzo.getCategoria());
        ragazzi.remove(ragazzo);
        for(RagazzoEntity r : ragazzi) {
            if(r.votoFinale() > ragazzo.votoFinale()) return false;
        }
        return true;
    }
}