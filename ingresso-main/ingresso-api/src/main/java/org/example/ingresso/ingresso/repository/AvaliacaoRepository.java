package org.example.ingresso.ingresso.repository;

import org.example.ingresso.ingresso.model.Avaliacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AvaliacaoRepository extends JpaRepository<Avaliacao, Long> {
    Optional<Avaliacao> findByUsuario_IdAndReceita_Id(Long usuarioId, Long receitaId);
}
