package org.example.ingresso.ingresso.service.dto;

import java.time.Instant;
import java.util.List;

public final class PreparoContracts {

    private PreparoContracts() {
    }

    public record ScheduleCommand(Long recipeId, Instant start, int portions) {
    }

    public record PreparationView(
        Long id,
        Long recipeId,
        String recipeName,
        int preparationMinutes,
        Instant start,
        int portions,
        String status
    ) {
    }

    public record UsageReport(
        long totalAgendados,
        long totalEmPreparo,
        long totalConcluidos,
        long totalCancelados,
        long tempoTotalPreparoMinutos,
        List<RecipeUsage> receitasMaisAgendadas
    ) {
    }

    public record RecipeUsage(Long receitaId, String nome, long totalAgendamentos) {
    }
}
