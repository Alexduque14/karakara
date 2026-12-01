package br.unifei.karakara.repository;

import br.unifei.karakara.entity.HistoricoItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface HistoricoRepository extends JpaRepository<HistoricoItem, Long> {

    @Query("select h from HistoricoItem h join fetch h.obra where h.usuario.id = :usuarioId order by h.atualizadoEm desc")
    List<HistoricoItem> listarPorUsuario(Long usuarioId);

    Optional<HistoricoItem> findByUsuarioIdAndObraId(Long usuarioId, Long obraId);

    long countByUsuarioId(Long usuarioId);
}
