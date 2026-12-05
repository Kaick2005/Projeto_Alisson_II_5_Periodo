package org.example.ingresso.ingresso.repository;

import org.example.ingresso.ingresso.model.Receita;
import org.example.ingresso.ingresso.model.enums.ReceitaStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;
import jakarta.persistence.LockModeType;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReceitaRepository extends JpaRepository<Receita, Long> {

    @EntityGraph(attributePaths = {"autor", "categoria", "ingredientes"})
    List<Receita> findByStatus(ReceitaStatus status);

    @EntityGraph(attributePaths = {"autor", "categoria", "ingredientes"})
    List<Receita> findByAutor_Id(Long autorId);

    @EntityGraph(attributePaths = {"autor", "categoria", "ingredientes"})
    Optional<Receita> findWithDetailsById(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @EntityGraph(attributePaths = {"autor", "categoria", "ingredientes"})
    Optional<Receita> findWithLockById(Long id);
}
