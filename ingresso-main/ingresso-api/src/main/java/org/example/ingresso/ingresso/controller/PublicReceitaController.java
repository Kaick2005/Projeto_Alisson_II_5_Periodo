package org.example.ingresso.ingresso.controller;

import org.example.ingresso.ingresso.dto.ReceitaResponse;
import org.example.ingresso.ingresso.dto.ReceitaRequest;
import org.example.ingresso.ingresso.security.UserSS;
import org.example.ingresso.ingresso.service.ReceitaService;
import org.example.ingresso.ingresso.service.dto.PageQuery;
import org.example.ingresso.ingresso.service.dto.SortOrder;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.validation.annotation.Validated;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/api/receitas")
@Validated
public class PublicReceitaController {

    private final ReceitaService receitaService;

    public PublicReceitaController(ReceitaService receitaService) {
        this.receitaService = receitaService;
    }

    @GetMapping
    public ResponseEntity<org.example.ingresso.ingresso.service.dto.PageResult<ReceitaResponse>> listar(
        @RequestParam(required = false) String nome,
        @RequestParam(required = false) String categoria,
        @RequestParam(required = false) @Min(1) @Max(1440) Integer tempoMax,
        @PageableDefault(size = 20) Pageable pageable
    ) {
        PageQuery query = new PageQuery(
            pageable.getPageNumber(),
            pageable.getPageSize(),
            pageable.getSort().stream().map(order -> new SortOrder(order.getProperty(), order.isAscending())).toList()
        );
        var result = receitaService.listarPublicadas(nome, categoria, tempoMax, query);
        return ResponseEntity.ok(new org.example.ingresso.ingresso.service.dto.PageResult<>(
            result.content().stream().map(ReceitaHttpMapper::toResponse).toList(),
            result.pageNumber(),
            result.pageSize(),
            result.totalElements(),
            result.sort()
        ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReceitaResponse> obter(@PathVariable Long id) {
        return ResponseEntity.ok(ReceitaHttpMapper.toResponse(receitaService.obterPublicada(id)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('CHEF','ADMIN')")
    public ResponseEntity<ReceitaResponse> criar(
        @RequestBody @Valid ReceitaRequest request,
        @AuthenticationPrincipal UserSS actor
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ReceitaHttpMapper.toResponse(
            receitaService.criar(ReceitaHttpMapper.toCommand(request), actor.getId())
        ));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('CHEF','ADMIN')")
    public ResponseEntity<ReceitaResponse> atualizar(
        @PathVariable Long id,
        @RequestBody @Valid ReceitaRequest request,
        @AuthenticationPrincipal UserSS actor
    ) {
        return ResponseEntity.ok(ReceitaHttpMapper.toResponse(
            receitaService.atualizar(id, ReceitaHttpMapper.toCommand(request), actor.getId(), isAdmin(actor))
        ));
    }

    @PatchMapping("/{id}/publicar")
    @PreAuthorize("hasAnyRole('CHEF','ADMIN')")
    public ResponseEntity<ReceitaResponse> publicar(
        @PathVariable Long id,
        @AuthenticationPrincipal UserSS actor
    ) {
        return ResponseEntity.ok(ReceitaHttpMapper.toResponse(
            receitaService.publicar(id, actor.getId(), isAdmin(actor))
        ));
    }

    @PatchMapping("/{id}/inativar")
    @PreAuthorize("hasAnyRole('CHEF','ADMIN')")
    public ResponseEntity<Void> inativar(
        @PathVariable Long id,
        @AuthenticationPrincipal UserSS actor
    ) {
        receitaService.inativar(id, actor.getId(), isAdmin(actor));
        return ResponseEntity.noContent().build();
    }

    private static boolean isAdmin(UserSS actor) {
        return actor.getAuthorities().stream()
            .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
    }
}
