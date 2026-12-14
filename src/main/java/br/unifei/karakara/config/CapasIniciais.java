package br.unifei.karakara.config;

import br.unifei.karakara.entity.Obra;
import br.unifei.karakara.entity.TipoObra;

import java.util.Map;

/** URLs públicas das capas conferidas para as obras do catálogo inicial. */
final class CapasIniciais {
    private record ObraChave(TipoObra tipo, int ano, String titulo) {}

    private static final Map<ObraChave, String> URLS = Map.ofEntries(
            Map.entry(new ObraChave(TipoObra.SERIE, 2016, "3%"), "https://image.tmdb.org/t/p/w500/w9ixRllvnzpiDzu2r0e60U4aS8h.jpg"),
            Map.entry(new ObraChave(TipoObra.SERIE, 2001, "A Grande Família"), "https://image.tmdb.org/t/p/w500/draJzGrnfB8gEqCGJrPhNORu0nz.jpg"),
            Map.entry(new ObraChave(TipoObra.LIVRO, 1977, "A Hora da Estrela"), "https://covers.openlibrary.org/b/id/650866-M.jpg?default=false"),
            Map.entry(new ObraChave(TipoObra.FILME, 2024, "Ainda Estou Aqui"), "https://image.tmdb.org/t/p/w500/zNAw7jK8bwCK56rIW676pdgkwhd.jpg"),
            Map.entry(new ObraChave(TipoObra.FILME, 2016, "Aquarius"), "https://image.tmdb.org/t/p/w500/tEHOKQVW7Hw7T68uvJEUiJy13CR.jpg"),
            Map.entry(new ObraChave(TipoObra.FILME, 2019, "Bacurau"), "https://image.tmdb.org/t/p/w500/qvmLAVqNB5TbGUa9QqQvXiFC4UR.jpg"),
            Map.entry(new ObraChave(TipoObra.LIVRO, 1937, "Capitães da Areia"), "https://covers.openlibrary.org/b/id/4178919-M.jpg?default=false"),
            Map.entry(new ObraChave(TipoObra.SERIE, 1994, "Castelo Rá-Tim-Bum"), "https://image.tmdb.org/t/p/w500/p9Yo9plrovUUl8sa3UFt3Q9bxpE.jpg"),
            Map.entry(new ObraChave(TipoObra.FILME, 1998, "Central do Brasil"), "https://image.tmdb.org/t/p/w500/qfyWFhUhqeNRU9HmCaBDAxVKRZ9.jpg"),
            Map.entry(new ObraChave(TipoObra.SERIE, 2021, "Cidade Invisível"), "https://image.tmdb.org/t/p/w500/u9bQPxILScuQCZPV1clEYxqFTL8.jpg"),
            Map.entry(new ObraChave(TipoObra.FILME, 2002, "Cidade de Deus"), "https://image.tmdb.org/t/p/w500/gfnXixcGC060QcG6JPxN6AMdVsq.jpg"),
            Map.entry(new ObraChave(TipoObra.FILME, 1964, "Deus e o Diabo na Terra do Sol"), "https://image.tmdb.org/t/p/w500/vBSTJhHcVq5zffTudQ7jMG9vDwI.jpg"),
            Map.entry(new ObraChave(TipoObra.LIVRO, 1899, "Dom Casmurro"), "https://covers.openlibrary.org/b/id/647501-M.jpg?default=false"),
            Map.entry(new ObraChave(TipoObra.LIVRO, 1956, "Grande Sertão: Veredas"), "https://covers.openlibrary.org/b/isbn/9788535931983-M.jpg?default=false"),
            Map.entry(new ObraChave(TipoObra.LIVRO, 1928, "Macunaíma"), "https://covers.openlibrary.org/b/id/6921967-M.jpg?default=false"),
            Map.entry(new ObraChave(TipoObra.LIVRO, 1881, "Memórias Póstumas de Brás Cubas"), "https://covers.openlibrary.org/b/id/123152-M.jpg?default=false"),
            Map.entry(new ObraChave(TipoObra.FILME, 2000, "O Auto da Compadecida"), "https://image.tmdb.org/t/p/w500/y3IhuITELtprMhUd7bccu629rba.jpg"),
            Map.entry(new ObraChave(TipoObra.FILME, 1981, "Pixote: A Lei do Mais Fraco"), "https://image.tmdb.org/t/p/w500/g5NxPFGcoUCXOrHx9DHi6AAQWQu.jpg"),
            Map.entry(new ObraChave(TipoObra.LIVRO, 1960, "Quarto de Despejo"), "https://covers.openlibrary.org/b/id/295782-M.jpg?default=false"),
            Map.entry(new ObraChave(TipoObra.FILME, 2015, "Que Horas Ela Volta?"), "https://image.tmdb.org/t/p/w500/pLtU6oXgLmw3MweUMIALDlJYYDk.jpg"),
            Map.entry(new ObraChave(TipoObra.SERIE, 2017, "Sob Pressão"), "https://image.tmdb.org/t/p/w500/lGWf1lqeHOhuKZX9bQPeAKttxnb.jpg"),
            Map.entry(new ObraChave(TipoObra.LIVRO, 2019, "Torto Arado"), "https://covers.openlibrary.org/b/id/12369648-M.jpg?default=false"),
            Map.entry(new ObraChave(TipoObra.FILME, 2007, "Tropa de Elite"), "https://image.tmdb.org/t/p/w500/wFMkqerSlifIae2cja6K1fdvz2G.jpg"),
            Map.entry(new ObraChave(TipoObra.LIVRO, 1938, "Vidas Secas"), "https://covers.openlibrary.org/b/id/14158825-M.jpg?default=false"),
            Map.entry(new ObraChave(TipoObra.ALBUM, 1971, "Construção"), "https://coverartarchive.org/release/02256b45-45d2-38e3-9d0b-2e233ac49cc5/front-250"),
            Map.entry(new ObraChave(TipoObra.ALBUM, 1968, "Tropicália ou Panis et Circencis"), "https://coverartarchive.org/release-group/f8630f31-cff7-3a7d-a67a-053bf5b869dd/front-500"),
            Map.entry(new ObraChave(TipoObra.ALBUM, 1972, "Acabou Chorare"), "https://coverartarchive.org/release-group/65790705-6d7b-3596-a427-fe5b8ab6481d/front-500"),
            Map.entry(new ObraChave(TipoObra.ALBUM, 1972, "Clube da Esquina"), "https://coverartarchive.org/release-group/b29e94e7-0b0b-3a66-ab06-e02f8fa5054f/front-500"),
            Map.entry(new ObraChave(TipoObra.ALBUM, 1974, "Elis & Tom"), "https://coverartarchive.org/release-group/f9520003-6075-310e-b650-bbaa8aaeab4d/front-250"),
            Map.entry(new ObraChave(TipoObra.ALBUM, 1994, "Da Lama ao Caos"), "https://coverartarchive.org/release-group/b09ea0ac-051f-3d7d-b54b-432d1ad5cde6/front-500"),
            Map.entry(new ObraChave(TipoObra.ALBUM, 1977, "Refavela"), "https://coverartarchive.org/release-group/8541fa57-824d-31cb-af6b-4aa70f00a09c/front-500"),
            Map.entry(new ObraChave(TipoObra.ALBUM, 1973, "Secos & Molhados"), "https://coverartarchive.org/release-group/917bcbb3-77c2-3e0c-9bba-03bde7e3ef50/front-500")
    );

    private CapasIniciais() {}

    static boolean preencher(Obra obra) {
        if (obra.getCapaUrl() != null && !obra.getCapaUrl().isBlank()) return false;
        String url = URLS.get(new ObraChave(obra.getTipo(), obra.getAno(), obra.getTitulo()));
        if (url == null) return false;
        obra.setCapaUrl(url);
        return true;
    }
}
