package org.example.ingresso.ingresso.dto;

import org.example.ingresso.ingresso.model.enums.PreparoStatus;

import java.time.Instant;

public record PreparoResponse(
    Long id,
    Long receitaId,
    String receitaNome,
    int tempoPreparoMinutos,
    Instant inicio,
    int porcoes,
    PreparoStatus status
) {
}
