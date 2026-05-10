package com.oct.votazionev3.Model.Squadra;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SquadraRepository extends JpaRepository<SquadraEntity, String> {
    Optional<SquadraEntity> findByNome(String nome);
}
