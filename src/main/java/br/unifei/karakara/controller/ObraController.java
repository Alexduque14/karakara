package br.unifei.karakara.controller;

import br.unifei.karakara.dto.Dtos.*;
import br.unifei.karakara.entity.TipoObra;
import br.unifei.karakara.service.AvaliacaoService;
import br.unifei.karakara.service.ObraService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/obras")
public class ObraController {

    private final ObraService obras;
    private final AvaliacaoService avaliacoes;

    public ObraController(ObraService obras, AvaliacaoService avaliacoes) {
        this.obras = obras;
        this.avaliacoes = avaliacoes;
    }

    @GetMapping
    public List<ObraResponse> listar(@RequestParam(required = false) TipoObra tipo,
                                     @RequestParam(required = false) String q) {
        return obras.listar(tipo, q);
    }

    @GetMapping("/destaques")
    public List<ObraResponse> destaques() {
        return obras.destaques(4);
    }

    @GetMapping("/{id}")
    public ObraResponse buscar(@PathVariable Long id) {
        return obras.buscar(id);
    }

    @GetMapping("/{id}/avaliacoes")
    public List<AvaliacaoResponse> avaliacoes(@PathVariable Long id) {
        return avaliacoes.listarPorObra(id);
    }

    @PutMapping("/{id}/avaliacao")
    public AvaliacaoResponse avaliar(@PathVariable Long id, @Valid @RequestBody AvaliacaoRequest req,
                                     Authentication auth) {
        return avaliacoes.salvar(auth.getName(), id, req);
    }

    @DeleteMapping("/{id}/avaliacao")
    public ResponseEntity<Void> removerAvaliacao(@PathVariable Long id, Authentication auth) {
        avaliacoes.remover(auth.getName(), id);
        return ResponseEntity.noContent().build();
    }
}
