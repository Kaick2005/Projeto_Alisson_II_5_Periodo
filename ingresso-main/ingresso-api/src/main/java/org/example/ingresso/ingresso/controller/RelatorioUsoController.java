package org.example.ingresso.ingresso.controller;

import org.example.ingresso.ingresso.security.UserSS;
import org.example.ingresso.ingresso.service.PreparoService;
import org.example.ingresso.ingresso.service.dto.PreparoContracts.UsageReport;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/relatorios")
@PreAuthorize("hasAnyRole('ADMIN','CHEF')")
public class RelatorioUsoController {

    private final PreparoService preparoService;

    public RelatorioUsoController(PreparoService preparoService) {
        this.preparoService = preparoService;
    }

    @GetMapping("/uso")
    public ResponseEntity<UsageReport> relatorio(@AuthenticationPrincipal UserSS actor) {
        boolean admin = actor.getAuthorities().stream()
            .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
        return ResponseEntity.ok(preparoService.relatorio(actor.getId(), admin));
    }
}
