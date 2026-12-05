package org.example.ingresso.ingresso.repository;

import org.example.ingresso.ingresso.model.Favorito;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FavoritoRepository extends JpaRepository<Favorito, Long> {
    Optional<Favorito> findByUsuario_IdAndReceita_Id(Long usuarioId, Long receitaId);
    List<Favorito> findByUsuario_Id(Long usuarioId);
}
