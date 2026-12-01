package br.unifei.karakara.repository;

import br.unifei.karakara.entity.Avaliacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface AvaliacaoRepository extends JpaRepository<Avaliacao, Long> {

    @Query("select a from Avaliacao a join fetch a.usuario join fetch a.obra where a.obra.id = :obraId order by a.criadoEm desc")
    List<Avaliacao> listarPorObra(Long obraId);

    @Query("select a from Avaliacao a join fetch a.usuario join fetch a.obra where a.usuario.id = :usuarioId order by a.criadoEm desc")
    List<Avaliacao> listarPorUsuario(Long usuarioId);

    Optional<Avaliacao> findByUsuarioIdAndObraId(Long usuarioId, Long obraId);

    long countByUsuarioId(Long usuarioId);

    /** Resumo [obraId, média, total] para todas as obras com avaliação. */
    @Query("select a.obra.id, avg(a.nota), count(a) from Avaliacao a group by a.obra.id")
    List<Object[]> resumoPorObra();
}
