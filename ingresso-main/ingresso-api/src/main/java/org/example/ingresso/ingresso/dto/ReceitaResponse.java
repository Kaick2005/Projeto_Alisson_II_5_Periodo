package org.example.ingresso.ingresso.dto;

import org.example.ingresso.ingresso.model.enums.ReceitaStatus;

import java.math.BigDecimal;
import java.util.List;

public record ReceitaResponse(
    Long id,
    String nome,
    String categoria,
    String descricao,
    int porcoes,
    String modoPreparo,
    int tempoPreparoMinutos,
    String dificuldade,
    ReceitaStatus status,
    String autor,
    List<IngredienteResponse> ingredientes
) {
    public record IngredienteResponse(String nome, BigDecimal quantidade, String unidade) {
    }
}
