package org.example.ingresso.ingresso.service.dto;

import java.math.BigDecimal;
import java.util.List;

public final class ReceitaContracts {

    private ReceitaContracts() {
    }

    public record IngredientCommand(String name, BigDecimal quantity, String unit) {
    }

    public record RecipeCommand(
        String name,
        String category,
        String description,
        int portions,
        String instructions,
        int preparationMinutes,
        String difficulty,
        List<IngredientCommand> ingredients
    ) {
    }

    public record IngredientView(String name, BigDecimal quantity, String unit) {
    }

    public record RecipeView(
        Long id,
        String name,
        String category,
        String description,
        int portions,
        String instructions,
        int preparationMinutes,
        String difficulty,
        String status,
        String author,
        List<IngredientView> ingredients
    ) {
    }
}
