package br.unifei.karakara.controller;

import br.unifei.karakara.dto.Dtos.CredenciaisRequest;
import br.unifei.karakara.dto.Dtos.UsuarioResponse;
import br.unifei.karakara.service.UsuarioService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UsuarioService usuarios;
    private final AuthenticationManager authManager;
    private final HttpSessionSecurityContextRepository repo = new HttpSessionSecurityContextRepository();

    public AuthController(UsuarioService usuarios, AuthenticationManager authManager) {
        this.usuarios = usuarios;
        this.authManager = authManager;
    }

    /** RF01: cadastro (já inicia a sessão). */
    @PostMapping("/register")
    public ResponseEntity<UsuarioResponse> registrar(@Valid @RequestBody CredenciaisRequest req,
                                                     HttpServletRequest request, HttpServletResponse response) {
        UsuarioResponse criado = usuarios.cadastrar(req);
        iniciarSessao(req, request, response);
        return ResponseEntity.status(HttpStatus.CREATED).body(criado);
    }

    /** RF02: autenticação com sessão. */
    @PostMapping("/login")
    public UsuarioResponse login(@Valid @RequestBody CredenciaisRequest req,
                                 HttpServletRequest request, HttpServletResponse response) {
        iniciarSessao(req, request, response);
        return usuarios.eu(req.email().trim());
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(Authentication auth, HttpServletRequest request, HttpServletResponse response) {
        new SecurityContextLogoutHandler().logout(request, response, auth);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    public UsuarioResponse me(Authentication auth) {
        return usuarios.eu(auth.getName());
    }

    private void iniciarSessao(CredenciaisRequest req, HttpServletRequest request, HttpServletResponse response) {
        Authentication auth = authManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(req.email().trim(), req.senha()));
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);
        request.getSession(true);
        request.changeSessionId();   // evita fixação de sessão
        repo.saveContext(context, request, response);
    }
}
