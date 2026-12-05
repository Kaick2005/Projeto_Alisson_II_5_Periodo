package org.example.ingresso.ingresso.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.Instant;

public record PreparoRequest(
    @NotNull @Positive Long receitaId,
    @NotNull Instant inicio,
    @Min(1) @Max(100) int porcoes
) {
}
