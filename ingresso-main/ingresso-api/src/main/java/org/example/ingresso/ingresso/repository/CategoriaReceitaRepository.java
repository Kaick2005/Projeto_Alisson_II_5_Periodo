package org.example.ingresso.ingresso.repository;

import org.example.ingresso.ingresso.model.CategoriaReceita;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CategoriaReceitaRepository extends JpaRepository<CategoriaReceita, Long> {
    Optional<CategoriaReceita> findByNomeIgnoreCase(String nome);
}
