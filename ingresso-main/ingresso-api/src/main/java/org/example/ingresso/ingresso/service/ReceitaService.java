package org.example.ingresso.ingresso.service;

import org.example.ingresso.ingresso.service.dto.PageQuery;
import org.example.ingresso.ingresso.service.dto.PageResult;
import org.example.ingresso.ingresso.service.dto.ReceitaContracts.RecipeCommand;
import org.example.ingresso.ingresso.service.dto.ReceitaContracts.RecipeView;

public interface ReceitaService {
    PageResult<RecipeView> listarPublicadas(String nome, String categoria, Integer tempoMaximo, PageQuery query);
    RecipeView obterPublicada(Long id);
    PageResult<RecipeView> listarDoChef(Long actorId, boolean admin, PageQuery query);
    RecipeView criar(RecipeCommand command, Long actorId);
    RecipeView atualizar(Long id, RecipeCommand command, Long actorId, boolean admin);
    RecipeView publicar(Long id, Long actorId, boolean admin);
    void inativar(Long id, Long actorId, boolean admin);
}
