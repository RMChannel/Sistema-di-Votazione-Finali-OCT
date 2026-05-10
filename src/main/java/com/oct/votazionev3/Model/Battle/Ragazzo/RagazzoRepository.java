package com.oct.votazionev3.Model.Battle.Ragazzo;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RagazzoRepository extends JpaRepository<RagazzoEntity, String> {
    List<RagazzoEntity> findAllByCategoria(String categoria);

    List<RagazzoEntity> findAllByCategoriaAndFinale(String categoria, boolean finale);

    List<RagazzoEntity> findAllByFinale(boolean finale);
}
