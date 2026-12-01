package br.unifei.karakara.config;

import br.unifei.karakara.entity.Obra;
import br.unifei.karakara.repository.ObraRepository;
import br.unifei.karakara.service.CapaService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Ao iniciar, busca em segundo plano as capas das obras que ainda não têm uma.
 * O servidor sobe normalmente enquanto isso; as capas aparecem conforme são encontradas.
 * Obras sem capa encontrada são tentadas de novo na próxima inicialização.
 */
@Component
@Order(2)
public class CapaRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(CapaRunner.class);

    private final ObraRepository obras;
    private final CapaService capas;
    private final boolean habilitado;

    public CapaRunner(ObraRepository obras, CapaService capas,
                      @Value("${karakara.capas.habilitado:true}") boolean habilitado) {
        this.obras = obras;
        this.capas = capas;
        this.habilitado = habilitado;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!habilitado) return;
        Thread t = new Thread(this::preencher, "busca-de-capas");
        t.setDaemon(true);
        t.start();
    }

    private void preencher() {
        List<Obra> pendentes = obras.findAll().stream().filter(o -> o.getCapaUrl() == null).toList();
        if (pendentes.isEmpty()) return;
        if (!capas.temTmdb()) {
            log.warn("Chave do TMDB não configurada (karakara.tmdb.api-key / TMDB_API_KEY): capas de filmes e séries serão puladas.");
        }
        log.info("Buscando capas de {} obras...", pendentes.size());
        int achadas = 0;
        for (Obra o : pendentes) {
            var capa = capas.buscar(o);
            if (capa.isPresent()) {
                o.setCapaUrl(capa.get());
                obras.save(o);
                achadas++;
            } else {
                log.info("Sem capa para \"{}\" ({})", o.getTitulo(), o.getTipo());
            }
        }
        log.info("Capas encontradas: {} de {}.", achadas, pendentes.size());
    }
}
