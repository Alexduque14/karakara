package br.unifei.karakara.service;

import br.unifei.karakara.dto.Dtos.ObraResponse;
import br.unifei.karakara.entity.Obra;
import br.unifei.karakara.entity.TipoObra;
import br.unifei.karakara.repository.AvaliacaoRepository;
import br.unifei.karakara.repository.ObraRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.text.Normalizer;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class ObraService {

    private record Resumo(double media, long total) {}

    private final ObraRepository obras;
    private final AvaliacaoRepository avaliacoes;

    public ObraService(ObraRepository obras, AvaliacaoRepository avaliacoes) {
        this.obras = obras;
        this.avaliacoes = avaliacoes;
    }

    /** RF03: consulta ao catálogo, com filtro por tipo e busca por título/criador/gênero. */
    public List<ObraResponse> listar(TipoObra tipo, String q) {
        Map<Long, Resumo> resumos = resumos();
        String termo = q == null ? "" : normalizar(q.trim());
        return obras.findAll(Sort.by("titulo")).stream()
                .filter(o -> tipo == null || o.getTipo() == tipo)
                .filter(o -> termo.isEmpty()
                        || normalizar(o.getTitulo()).contains(termo)
                        || normalizar(o.getCriador()).contains(termo)
                        || normalizar(o.getGenero() == null ? "" : o.getGenero()).contains(termo))
                .map(o -> paraResponse(o, resumos))
                .toList();
    }

    public ObraResponse buscar(Long id) {
        return paraResponse(entidade(id), resumos());
    }

    /** Obras mais bem avaliadas; sem avaliações, mantém a ordem curada do catálogo. */
    public List<ObraResponse> destaques(int limite) {
        Map<Long, Resumo> resumos = resumos();
        return obras.findAll(Sort.by("id")).stream()
                .map(o -> paraResponse(o, resumos))
                .sorted(Comparator.comparingDouble((ObraResponse o) -> o.notaMedia() == null ? 0 : o.notaMedia()).reversed())
                .limit(limite)
                .toList();
    }

    public Obra entidade(Long id) {
        return obras.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Obra não encontrada."));
    }

    public ObraResponse paraResponse(Obra o) {
        return paraResponse(o, resumos());
    }

    private ObraResponse paraResponse(Obra o, Map<Long, Resumo> resumos) {
        Resumo r = resumos.get(o.getId());
        Double media = r == null ? null : Math.round(r.media() * 10.0) / 10.0;
        return new ObraResponse(o.getId(), o.getTitulo(), o.getTipo(), o.getAno(), o.getCriador(),
                o.getGenero(), o.getSinopse(), o.getCapaUrl(), media, r == null ? 0 : r.total());
    }

    private Map<Long, Resumo> resumos() {
        Map<Long, Resumo> mapa = new HashMap<>();
        for (Object[] linha : avaliacoes.resumoPorObra()) {
            mapa.put((Long) linha[0], new Resumo(((Number) linha[1]).doubleValue(), ((Number) linha[2]).longValue()));
        }
        return mapa;
    }

    private static String normalizar(String s) {
        return Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase();
    }
}
