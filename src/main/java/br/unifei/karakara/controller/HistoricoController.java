package br.unifei.karakara.controller;

import br.unifei.karakara.dto.Dtos.*;
import br.unifei.karakara.entity.StatusHistorico;
import br.unifei.karakara.service.HistoricoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/historico")
public class HistoricoController {

    private final HistoricoService service;

    public HistoricoController(HistoricoService service) {
        this.service = service;
    }

    @GetMapping
    public List<HistoricoResponse> listar(@RequestParam(required = false) StatusHistorico status, Authentication auth) {
        return service.listar(auth.getName(), status);
    }

    @GetMapping("/obra/{obraId}")
    public MeuRegistro registro(@PathVariable Long obraId, Authentication auth) {
        return service.registro(auth.getName(), obraId);
    }

    @PutMapping("/obra/{obraId}")
    public MeuRegistro definir(@PathVariable Long obraId, @Valid @RequestBody HistoricoRequest req,
                               Authentication auth) {
        return service.definirStatus(auth.getName(), obraId, req.status());
    }

    @DeleteMapping("/obra/{obraId}")
    public ResponseEntity<Void> remover(@PathVariable Long obraId, Authentication auth) {
        service.remover(auth.getName(), obraId);
        return ResponseEntity.noContent().build();
    }
}
