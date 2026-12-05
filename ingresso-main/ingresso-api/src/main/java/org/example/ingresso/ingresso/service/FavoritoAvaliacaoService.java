package org.example.ingresso.ingresso.service;

import org.example.ingresso.ingresso.service.dto.ReceitaContracts.RecipeView;

import java.util.List;

public interface FavoritoAvaliacaoService {
    void favoritar(Long usuarioId, Long receitaId);
    void desfavoritar(Long usuarioId, Long receitaId);
    List<RecipeView> listarFavoritos(Long usuarioId);
    void avaliar(Long usuarioId, Long receitaId, int nota);
}
