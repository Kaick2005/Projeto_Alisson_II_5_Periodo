package org.example.ingresso.ingresso.controller;

import org.example.ingresso.ingresso.dto.PreparoRequest;
import org.example.ingresso.ingresso.dto.PreparoResponse;
import org.example.ingresso.ingresso.model.enums.PreparoStatus;
import org.example.ingresso.ingresso.security.UserSS;
import org.example.ingresso.ingresso.service.PreparoService;
import org.example.ingresso.ingresso.service.dto.PreparoContracts.PreparationView;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/preparos")
@PreAuthorize("hasRole('COZINHEIRO')")
public class PreparoController {

    private final PreparoService preparoService;

    public PreparoController(PreparoService preparoService) {
        this.preparoService = preparoService;
    }

    @PostMapping
    public ResponseEntity<PreparoResponse> agendar(
        @RequestBody @Valid PreparoRequest request,
        @AuthenticationPrincipal UserSS user
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(preparoService.agendar(
            new org.example.ingresso.ingresso.service.dto.PreparoContracts.ScheduleCommand(
                request.receitaId(), request.inicio(), request.porcoes()
            ),
            user.getId()
        )));
    }

    @GetMapping
    public ResponseEntity<List<PreparoResponse>> listar(
        @AuthenticationPrincipal UserSS user,
        @RequestParam(required = false) String status
    ) {
        return ResponseEntity.ok(preparoService.listar(user.getId(), status).stream()
            .map(PreparoController::toResponse)
            .toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PreparoResponse> obter(
        @PathVariable Long id,
        @AuthenticationPrincipal UserSS user
    ) {
        return ResponseEntity.ok(toResponse(preparoService.obter(id, user.getId())));
    }

    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<Void> cancelar(@PathVariable Long id, @AuthenticationPrincipal UserSS user) {
        preparoService.cancelar(id, user.getId());
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/iniciar")
    public ResponseEntity<PreparoResponse> iniciar(@PathVariable Long id, @AuthenticationPrincipal UserSS user) {
        return ResponseEntity.ok(toResponse(preparoService.iniciar(id, user.getId())));
    }

    @PatchMapping("/{id}/concluir")
    public ResponseEntity<PreparoResponse> concluir(@PathVariable Long id, @AuthenticationPrincipal UserSS user) {
        return ResponseEntity.ok(toResponse(preparoService.concluir(id, user.getId())));
    }

    private static PreparoResponse toResponse(PreparationView view) {
        return new PreparoResponse(
            view.id(), view.recipeId(), view.recipeName(), view.preparationMinutes(),
            view.start(), view.portions(), PreparoStatus.valueOf(view.status())
        );
    }
}
