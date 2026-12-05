package org.example.ingresso.ingresso.controller;

import org.example.ingresso.ingresso.dto.ReceitaRequest;
import org.example.ingresso.ingresso.dto.ReceitaResponse;
import org.example.ingresso.ingresso.security.UserSS;
import org.example.ingresso.ingresso.service.ReceitaService;
import org.example.ingresso.ingresso.service.dto.PageQuery;
import org.example.ingresso.ingresso.service.dto.SortOrder;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/chef/receitas")
@PreAuthorize("hasAnyRole('CHEF','ADMIN')")
public class ChefReceitaController {

    private final ReceitaService receitaService;

    public ChefReceitaController(ReceitaService receitaService) {
        this.receitaService = receitaService;
    }

    @GetMapping
    public ResponseEntity<org.example.ingresso.ingresso.service.dto.PageResult<ReceitaResponse>> listar(
        @AuthenticationPrincipal UserSS actor,
        @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        var result = receitaService.listarDoChef(actor.getId(), actor.getAuthorities().stream()
            .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN")), toQuery(pageable));
        return ResponseEntity.ok(new org.example.ingresso.ingresso.service.dto.PageResult<>(
            result.content().stream().map(ReceitaHttpMapper::toResponse).toList(),
            result.pageNumber(),
            result.pageSize(),
            result.totalElements(),
            result.sort()
        ));
    }

    @PostMapping
    public ResponseEntity<ReceitaResponse> criar(
        @RequestBody @Valid ReceitaRequest request,
        @AuthenticationPrincipal UserSS actor
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ReceitaHttpMapper.toResponse(
            receitaService.criar(ReceitaHttpMapper.toCommand(request), actor.getId())
        ));
    }

    @PutMapping("/{id}")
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
    public ResponseEntity<ReceitaResponse> publicar(
        @PathVariable Long id,
        @AuthenticationPrincipal UserSS actor
    ) {
        return ResponseEntity.ok(ReceitaHttpMapper.toResponse(
            receitaService.publicar(id, actor.getId(), isAdmin(actor))
        ));
    }

    @PatchMapping("/{id}/inativar")
    public ResponseEntity<Void> inativar(
        @PathVariable Long id,
        @AuthenticationPrincipal UserSS actor
    ) {
        receitaService.inativar(id, actor.getId(), isAdmin(actor));
        return ResponseEntity.noContent().build();
    }

    private static PageQuery toQuery(Pageable pageable) {
        return new PageQuery(
            pageable.getPageNumber(),
            pageable.getPageSize(),
            pageable.getSort().stream()
                .map(order -> new SortOrder(order.getProperty(), order.isAscending()))
                .toList()
        );
    }

    private static boolean isAdmin(UserSS actor) {
        return actor.getAuthorities().stream()
            .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
    }
}
