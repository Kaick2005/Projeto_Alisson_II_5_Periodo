package org.example.ingresso.ingresso.service.mapper;

import org.example.ingresso.ingresso.model.Receita;
import org.example.ingresso.ingresso.service.dto.ReceitaContracts.IngredientView;
import org.example.ingresso.ingresso.service.dto.ReceitaContracts.RecipeView;

public final class ReceitaViewMapper {

    private ReceitaViewMapper() {
    }

    public static RecipeView toView(Receita recipe) {
        return new RecipeView(
            recipe.getId(),
            recipe.getNome(),
            recipe.getCategoria().getNome(),
            recipe.getDescricao(),
            recipe.getPorcoes(),
            recipe.getModoPreparo(),
            recipe.getTempoPreparoMinutos(),
            recipe.getDificuldade(),
            recipe.getStatus().name(),
            recipe.getAutor().getNome(),
            recipe.getIngredientes().stream()
                .map(item -> new IngredientView(item.getNome(), item.getQuantidade(), item.getUnidade()))
                .toList()
        );
    }
}
