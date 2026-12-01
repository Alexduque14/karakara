package br.unifei.karakara.service;

import br.unifei.karakara.dto.Dtos.*;
import br.unifei.karakara.entity.*;
import br.unifei.karakara.repository.AvaliacaoRepository;
import br.unifei.karakara.repository.HistoricoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/** RF06: gerenciamento do diário pessoal (adicionar, atualizar status, remover). */
@Service
public class HistoricoService {

    private final HistoricoRepository historico;
    private final AvaliacaoRepository avaliacoes;
    private final ObraService obraService;
    private final UsuarioService usuarioService;
    private final AvaliacaoService avaliacaoService;

    public HistoricoService(HistoricoRepository historico, AvaliacaoRepository avaliacoes,
                            ObraService obraService, UsuarioService usuarioService,
                            AvaliacaoService avaliacaoService) {
        this.historico = historico;
        this.avaliacoes = avaliacoes;
        this.obraService = obraService;
        this.usuarioService = usuarioService;
        this.avaliacaoService = avaliacaoService;
    }

    @Transactional(readOnly = true)
    public List<HistoricoResponse> listar(String email, StatusHistorico status) {
        Usuario u = usuarioService.porEmail(email);
        return historico.listarPorUsuario(u.getId()).stream()
                .filter(h -> status == null || h.getStatus() == status)
                .map(h -> new HistoricoResponse(h.getId(), obraService.paraResponse(h.getObra()),
                        h.getStatus(), h.getAtualizadoEm()))
                .toList();
    }

    @Transactional(readOnly = true)
    public MeuRegistro registro(String email, Long obraId) {
        Usuario u = usuarioService.porEmail(email);
        StatusHistorico status = historico.findByUsuarioIdAndObraId(u.getId(), obraId)
                .map(HistoricoItem::getStatus).orElse(null);
        return new MeuRegistro(avaliacaoService.minha(u.getId(), obraId), status);
    }

    @Transactional
    public MeuRegistro definirStatus(String email, Long obraId, StatusHistorico status) {
        Usuario u = usuarioService.porEmail(email);
        Obra obra = obraService.entidade(obraId);
        if (status == StatusHistorico.AVALIADA
                && avaliacoes.findByUsuarioIdAndObraId(u.getId(), obraId).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Para marcar como avaliada, registre uma nota na obra.");
        }
        HistoricoItem item = historico.findByUsuarioIdAndObraId(u.getId(), obraId)
                .orElseGet(() -> new HistoricoItem(u, obra, status));
        item.setStatus(status);
        historico.save(item);
        return new MeuRegistro(avaliacaoService.minha(u.getId(), obraId), status);
    }

    @Transactional
    public void remover(String email, Long obraId) {
        Usuario u = usuarioService.porEmail(email);
        HistoricoItem item = historico.findByUsuarioIdAndObraId(u.getId(), obraId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Obra não está no seu diário."));
        historico.delete(item);
    }
}
