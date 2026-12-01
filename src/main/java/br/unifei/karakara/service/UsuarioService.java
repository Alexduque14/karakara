package br.unifei.karakara.service;

import br.unifei.karakara.dto.Dtos.*;
import br.unifei.karakara.entity.Usuario;
import br.unifei.karakara.repository.AvaliacaoRepository;
import br.unifei.karakara.repository.HistoricoRepository;
import br.unifei.karakara.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarios;
    private final AvaliacaoRepository avaliacoes;
    private final HistoricoRepository historico;
    private final PasswordEncoder encoder;

    public UsuarioService(UsuarioRepository usuarios, AvaliacaoRepository avaliacoes,
                          HistoricoRepository historico, PasswordEncoder encoder) {
        this.usuarios = usuarios;
        this.avaliacoes = avaliacoes;
        this.historico = historico;
        this.encoder = encoder;
    }

    @Transactional
    public UsuarioResponse cadastrar(CredenciaisRequest req) {
        String email = req.email().trim().toLowerCase();
        if (usuarios.existsByEmailIgnoreCase(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe uma conta com este e-mail.");
        }
        String nome = email.substring(0, email.indexOf('@'));
        if (nome.length() > 60) nome = nome.substring(0, 60);
        Usuario u = usuarios.save(new Usuario(email, encoder.encode(req.senha()), nome));
        return paraResponse(u);
    }

    @Transactional(readOnly = true)
    public Usuario porEmail(String email) {
        return usuarios.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sessão inválida."));
    }

    @Transactional(readOnly = true)
    public UsuarioResponse eu(String email) {
        return paraResponse(porEmail(email));
    }

    @Transactional
    public UsuarioResponse atualizar(String email, PerfilUpdateRequest req) {
        Usuario u = porEmail(email);
        u.setNome(req.nome().trim());
        u.setBio(req.bio() == null || req.bio().isBlank() ? null : req.bio().trim());
        return paraResponse(usuarios.save(u));
    }

    @Transactional(readOnly = true)
    public PerfilPublico perfilPublico(Long id) {
        Usuario u = usuarios.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado."));
        List<AvaliacaoResponse> lista = avaliacoes.listarPorUsuario(id).stream()
                .map(AvaliacaoService::paraResponse).toList();
        return new PerfilPublico(u.getId(), u.getNome(), u.getBio(), u.getCriadoEm(),
                avaliacoes.countByUsuarioId(id), historico.countByUsuarioId(id), lista);
    }

    private static UsuarioResponse paraResponse(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getEmail(), u.getNome(), u.getBio());
    }
}
