package org.example.ingresso.ingresso.controller;

import org.example.ingresso.ingresso.dto.ReceitaRequest;
import org.example.ingresso.ingresso.dto.ReceitaResponse;
import org.example.ingresso.ingresso.service.dto.ReceitaContracts.IngredientCommand;
import org.example.ingresso.ingresso.service.dto.ReceitaContracts.IngredientView;
import org.example.ingresso.ingresso.service.dto.ReceitaContracts.RecipeCommand;
import org.example.ingresso.ingresso.service.dto.ReceitaContracts.RecipeView;

public final class ReceitaHttpMapper {

    private ReceitaHttpMapper() {
    }

    public static RecipeCommand toCommand(ReceitaRequest request) {
        return new RecipeCommand(
            request.nome(),
            request.categoria(),
            request.descricao(),
            request.porcoes(),
            request.modoPreparo(),
            request.tempoPreparoMinutos(),
            request.dificuldade(),
            request.ingredientes().stream()
                .map(item -> new IngredientCommand(item.nome(), item.quantidade(), item.unidade()))
                .toList()
        );
    }

    public static ReceitaResponse toResponse(RecipeView view) {
        return new ReceitaResponse(
            view.id(),
            view.name(),
            view.category(),
            view.description(),
            view.portions(),
            view.instructions(),
            view.preparationMinutes(),
            view.difficulty(),
            org.example.ingresso.ingresso.model.enums.ReceitaStatus.valueOf(view.status()),
            view.author(),
            view.ingredients().stream()
                .map(item -> new ReceitaResponse.IngredienteResponse(item.name(), item.quantity(), item.unit()))
                .toList()
        );
    }
}
