package org.example.ingresso.ingresso.controller;

import org.example.ingresso.ingresso.dto.AvaliacaoRequest;
import org.example.ingresso.ingresso.dto.ReceitaResponse;
import org.example.ingresso.ingresso.security.UserSS;
import org.example.ingresso.ingresso.service.FavoritoAvaliacaoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@PreAuthorize("hasRole('COZINHEIRO')")
public class FavoritoAvaliacaoController {

    private final FavoritoAvaliacaoService service;

    public FavoritoAvaliacaoController(FavoritoAvaliacaoService service) {
        this.service = service;
    }

    @GetMapping("/api/favoritos")
    public ResponseEntity<List<ReceitaResponse>> listar(@AuthenticationPrincipal UserSS user) {
        return ResponseEntity.ok(service.listarFavoritos(user.getId()).stream()
            .map(FavoritoAvaliacaoController::toResponse)
            .toList());
    }

    @PostMapping("/api/favoritos/{receitaId}")
    public ResponseEntity<Void> favoritar(
        @PathVariable Long receitaId,
        @AuthenticationPrincipal UserSS user
    ) {
        service.favoritar(user.getId(), receitaId);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @DeleteMapping("/api/favoritos/{receitaId}")
    public ResponseEntity<Void> desfavoritar(
        @PathVariable Long receitaId,
        @AuthenticationPrincipal UserSS user
    ) {
        service.desfavoritar(user.getId(), receitaId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/api/receitas/{receitaId}/avaliacoes")
    public ResponseEntity<Void> avaliar(
        @PathVariable Long receitaId,
        @RequestBody @Valid AvaliacaoRequest request,
        @AuthenticationPrincipal UserSS user
    ) {
        service.avaliar(user.getId(), receitaId, request.nota());
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    private static ReceitaResponse toResponse(org.example.ingresso.ingresso.service.dto.ReceitaContracts.RecipeView view) {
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
