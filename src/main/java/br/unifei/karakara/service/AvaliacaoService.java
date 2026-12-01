package br.unifei.karakara.service;

import br.unifei.karakara.dto.Dtos.AvaliacaoRequest;
import br.unifei.karakara.dto.Dtos.AvaliacaoResponse;
import br.unifei.karakara.entity.*;
import br.unifei.karakara.repository.AvaliacaoRepository;
import br.unifei.karakara.repository.HistoricoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class AvaliacaoService {

    private final AvaliacaoRepository avaliacoes;
    private final HistoricoRepository historico;
    private final ObraService obraService;
    private final UsuarioService usuarioService;

    public AvaliacaoService(AvaliacaoRepository avaliacoes, HistoricoRepository historico,
                            ObraService obraService, UsuarioService usuarioService) {
        this.avaliacoes = avaliacoes;
        this.historico = historico;
        this.obraService = obraService;
        this.usuarioService = usuarioService;
    }

    /** RF05: avaliações públicas de uma obra. */
    @Transactional(readOnly = true)
    public List<AvaliacaoResponse> listarPorObra(Long obraId) {
        obraService.entidade(obraId);
        return avaliacoes.listarPorObra(obraId).stream().map(AvaliacaoService::paraResponse).toList();
    }

    /** RF04: cria ou atualiza a avaliação do usuário; a obra passa ao estado "Avaliada" no diário. */
    @Transactional
    public AvaliacaoResponse salvar(String email, Long obraId, AvaliacaoRequest req) {
        Usuario u = usuarioService.porEmail(email);
        Obra obra = obraService.entidade(obraId);
        String resenha = req.resenha() == null || req.resenha().isBlank() ? null : req.resenha().trim();

        Avaliacao a = avaliacoes.findByUsuarioIdAndObraId(u.getId(), obraId)
                .map(existente -> { existente.atualizar(req.nota(), resenha); return existente; })
                .orElseGet(() -> new Avaliacao(u, obra, req.nota(), resenha));
        a = avaliacoes.save(a);

        HistoricoItem item = historico.findByUsuarioIdAndObraId(u.getId(), obraId)
                .orElseGet(() -> new HistoricoItem(u, obra, StatusHistorico.AVALIADA));
        item.setStatus(StatusHistorico.AVALIADA);
        historico.save(item);

        return paraResponse(a);
    }

    /** Remove a avaliação; no diário a obra volta ao estado "Concluída". */
    @Transactional
    public void remover(String email, Long obraId) {
        Usuario u = usuarioService.porEmail(email);
        Avaliacao a = avaliacoes.findByUsuarioIdAndObraId(u.getId(), obraId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Você ainda não avaliou esta obra."));
        avaliacoes.delete(a);
        historico.findByUsuarioIdAndObraId(u.getId(), obraId).ifPresent(h -> {
            if (h.getStatus() == StatusHistorico.AVALIADA) {
                h.setStatus(StatusHistorico.CONCLUIDA);
                historico.save(h);
            }
        });
    }

    @Transactional(readOnly = true)
    public AvaliacaoResponse minha(Long usuarioId, Long obraId) {
        return avaliacoes.findByUsuarioIdAndObraId(usuarioId, obraId).map(AvaliacaoService::paraResponse).orElse(null);
    }

    static AvaliacaoResponse paraResponse(Avaliacao a) {
        return new AvaliacaoResponse(a.getId(), a.getNota(), a.getResenha(), a.getCriadoEm(),
                a.getUsuario().getId(), a.getUsuario().getNome(),
                a.getObra().getId(), a.getObra().getTitulo(), a.getObra().getTipo());
    }
}
