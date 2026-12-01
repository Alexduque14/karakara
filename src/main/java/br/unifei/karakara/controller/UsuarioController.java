package br.unifei.karakara.controller;

import br.unifei.karakara.dto.Dtos.PerfilPublico;
import br.unifei.karakara.dto.Dtos.PerfilUpdateRequest;
import br.unifei.karakara.dto.Dtos.UsuarioResponse;
import br.unifei.karakara.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarios;

    public UsuarioController(UsuarioService usuarios) {
        this.usuarios = usuarios;
    }

    /** RF07: editar dados básicos do próprio perfil. */
    @PutMapping("/me")
    public UsuarioResponse atualizar(@Valid @RequestBody PerfilUpdateRequest req, Authentication auth) {
        return usuarios.atualizar(auth.getName(), req);
    }

    /** RF05: perfil público (sem e-mail). */
    @GetMapping("/{id}")
    public PerfilPublico perfil(@PathVariable Long id) {
        return usuarios.perfilPublico(id);
    }
}
