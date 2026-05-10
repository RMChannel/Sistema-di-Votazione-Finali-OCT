package com.oct.votazionev3.Model.Giudice;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GiudiceRepository extends JpaRepository<GiudiceEntity, String> {
    Optional<GiudiceEntity> findByUsername(String username);

    List<GiudiceEntity> findAllByRuoliContaining(String ruolo);
}
