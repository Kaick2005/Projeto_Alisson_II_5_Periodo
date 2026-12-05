package org.example.ingresso.ingresso.repository;

import org.example.ingresso.ingresso.model.PreparoAgendado;
import org.example.ingresso.ingresso.model.enums.PreparoStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Collection;
import java.util.List;

@Repository
public interface PreparoAgendadoRepository extends JpaRepository<PreparoAgendado, Long> {

    @EntityGraph(attributePaths = {"receita", "usuario"})
    List<PreparoAgendado> findByUsuario_IdOrderByInicioDesc(Long usuarioId);

    @EntityGraph(attributePaths = {"receita", "usuario"})
    List<PreparoAgendado> findByUsuario_IdAndStatusIn(Long usuarioId, Collection<PreparoStatus> status);

    List<PreparoAgendado> findByUsuario_IdAndStatusAndInicioGreaterThanEqualAndInicioLessThan(
        Long usuarioId, PreparoStatus status, Instant inicio, Instant fim
    );

    List<PreparoAgendado> findByReceita_Id(Long receitaId);

    long countByStatus(PreparoStatus status);

    long countByReceita_IdAndStatus(Long receitaId, PreparoStatus status);
}
