package org.example.ingresso.ingresso.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

public record ReceitaRequest(
    @NotBlank @Size(min = 3, max = 120) String nome,
    @NotBlank @Size(max = 80) String categoria,
    @Size(max = 3000) String descricao,
    @Min(1) @Max(100) int porcoes,
    @Size(max = 10000) String modoPreparo,
    @NotNull
    @Min(value = 1, message = "O tempo de preparo deve ser de pelo menos 1 minuto")
    @Max(value = 1440, message = "O tempo de preparo não pode ultrapassar 1.440 minutos")
    Integer tempoPreparoMinutos,
    @NotBlank @Size(max = 30) String dificuldade,
    @NotEmpty @Size(max = 50) List<@Valid IngredienteRequest> ingredientes
) {
    public ReceitaRequest {
        nome = nome == null ? null : nome.trim();
        categoria = categoria == null ? null : categoria.trim();
        dificuldade = dificuldade == null ? null : dificuldade.trim();
    }

    public record IngredienteRequest(
        @NotBlank @Size(max = 120) String nome,
        @NotNull @DecimalMin(value = "0", inclusive = false) BigDecimal quantidade,
        @NotBlank @Size(max = 40) String unidade
    ) {
    }
}
