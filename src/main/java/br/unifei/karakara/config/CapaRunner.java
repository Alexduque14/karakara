package br.unifei.karakara.config;

import br.unifei.karakara.entity.Obra;
import br.unifei.karakara.repository.ObraRepository;
import br.unifei.karakara.service.CapaService;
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
        for (Obra o : pendentes) {
            var capa = capas.buscar(o);
            if (capa.isPresent()) {
                o.setCapaUrl(capa.get());
                obras.save(o);
            }
        }
    }
}
