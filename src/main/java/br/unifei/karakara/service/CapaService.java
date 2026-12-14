package br.unifei.karakara.service;

import br.unifei.karakara.entity.Obra;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.time.Duration;
import java.util.Optional;

/**
 * Descobre a URL da capa de cada obra em APIs públicas:
 * filmes e séries no TMDB (exige chave), livros na Open Library,
 * álbuns no iTunes Search e, como alternativa, MusicBrainz + Cover Art Archive.
 * O endereço é guardado no banco; as imagens continuam hospedadas nas APIs de origem.
 */
@Service
public class CapaService {

    private static final Logger log = LoggerFactory.getLogger(CapaService.class);
    private static final String USER_AGENT = "Karakara/1.1 (projeto academico UNIFEI)";

    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(8))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();
    private final ObjectMapper json = new ObjectMapper();
    private final String tmdbChave;
    private boolean tmdbRecusouCredencial;

    public CapaService(@Value("${karakara.tmdb.api-key:}") String tmdbChave,
                       @Value("${karakara.tmdb.token:}") String tmdbToken) {
        this.tmdbChave = (tmdbChave.isBlank() ? tmdbToken : tmdbChave).trim();
    }

    private boolean temTmdb() {
        return !tmdbChave.isEmpty();
    }

    public Optional<String> buscar(Obra obra) {
        try {
            switch (obra.getTipo()) {
                case FILME: return tmdb("movie", "year", obra);
                case SERIE: return tmdb("tv", "first_air_date_year", obra);
                case LIVRO: return openLibrary(obra);
                case ALBUM: {
                    Optional<String> capa = itunes(obra);
                    return capa.isPresent() ? capa : musicBrainz(obra);
                }
                default: return Optional.empty();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return Optional.empty();
        } catch (Exception e) {
            // A URL de certos erros HTTP pode incluir a chave v3.
            log.debug("Falha ao buscar capa de \"{}\": {}", obra.getTitulo(), e.getClass().getSimpleName());
            return Optional.empty();
        }
    }

    // ---------- TMDB ----------

    private Optional<String> tmdb(String tipo, String paramAno, Obra obra) throws Exception {
        if (!temTmdb() || tmdbRecusouCredencial) return Optional.empty();
        String base = "https://api.themoviedb.org/3/search/" + tipo + "?language=pt-BR&query=" + enc(obra.getTitulo());
        // Tenta com o ano; se nada vier, tenta sem (séries às vezes têm ano de estreia diferente).
        for (String url : new String[] { base + "&" + paramAno + "=" + obra.getAno(), base }) {
            JsonNode raiz = tmdbGet(url);
            if (tmdbRecusouCredencial) return Optional.empty();
            if (raiz == null) continue;
            for (JsonNode r : raiz.path("results")) {
                String poster = r.path("poster_path").asText("");
                if (!poster.isEmpty()) return Optional.of("https://image.tmdb.org/t/p/w500" + poster);
            }
        }
        return Optional.empty();
    }

    /** Aceita a chave v3 (api_key na URL) ou o token v4 (começa com "eyJ", enviado como Bearer). */
    private JsonNode tmdbGet(String url) throws Exception {
        boolean bearer = tmdbChave.startsWith("eyJ");
        HttpRequest.Builder req = base(bearer ? url : url + "&api_key=" + enc(tmdbChave));
        if (bearer) req.header("Authorization", "Bearer " + tmdbChave);
        HttpResponse<String> resposta = http.send(req.GET().build(), HttpResponse.BodyHandlers.ofString());
        int status = resposta.statusCode();
        if (status == 401 || status == 403) {
            tmdbRecusouCredencial = true;
            log.debug("O TMDB recusou a credencial (HTTP {}).", status);
        }
        return status == 200 ? json.readTree(resposta.body()) : null;
    }

    // ---------- Livros ----------

    private Optional<String> openLibrary(Obra obra) throws Exception {
        String base = "https://openlibrary.org/search.json?limit=5&fields=title,cover_i&title=" + enc(obra.getTitulo());
        for (String url : new String[] { base + "&author=" + enc(obra.getCriador()), base }) {
            JsonNode raiz = enviar(base(url));
            if (raiz == null) continue;
            for (JsonNode doc : raiz.path("docs")) {
                long capa = doc.path("cover_i").asLong(0);
                if (capa > 0) return Optional.of("https://covers.openlibrary.org/b/id/" + capa + "-L.jpg");
            }
        }
        return Optional.empty();
    }

    // ---------- Álbuns ----------

    private Optional<String> itunes(Obra obra) throws Exception {
        String termo = obra.getTitulo() + (variosArtistas(obra) ? "" : " " + obra.getCriador());
        JsonNode raiz = enviar(base("https://itunes.apple.com/search?media=music&entity=album&country=BR&limit=10&term=" + enc(termo)));
        if (raiz == null) return Optional.empty();
        String alvo = simplificar(obra.getTitulo());
        for (JsonNode r : raiz.path("results")) {
            String nome = simplificar(r.path("collectionName").asText(""));
            String arte = r.path("artworkUrl100").asText("");
            if (!arte.isEmpty() && nome.contains(alvo)) {
                return Optional.of(arte.replace("100x100bb", "600x600bb"));
            }
        }
        return Optional.empty();
    }

    private Optional<String> musicBrainz(Obra obra) throws Exception {
        String titulo = obra.getTitulo().replace("\"", "");
        String consulta = "releasegroup:\"" + titulo + "\"";
        String[] consultas = variosArtistas(obra)
                ? new String[] { consulta }
                : new String[] { consulta + " AND artist:\"" + obra.getCriador().replace("\"", "") + "\"", consulta };
        String alvo = simplificar(obra.getTitulo());
        for (String q : consultas) {
            Thread.sleep(1100);   // MusicBrainz limita a ~1 requisição por segundo
            JsonNode raiz = enviar(base("https://musicbrainz.org/ws/2/release-group/?fmt=json&limit=5&query=" + enc(q)));
            if (raiz == null) continue;
            for (JsonNode rg : raiz.path("release-groups")) {
                if (!simplificar(rg.path("title").asText("")).contains(alvo)) continue;
                String capa = "https://coverartarchive.org/release-group/" + rg.path("id").asText() + "/front-500";
                if (existe(capa)) return Optional.of(capa);
            }
        }
        return Optional.empty();
    }

    // ---------- HTTP e utilidades ----------

    private HttpRequest.Builder base(String url) {
        return HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(12))
                .header("User-Agent", USER_AGENT).header("Accept", "application/json");
    }

    private JsonNode enviar(HttpRequest.Builder req) throws Exception {
        HttpResponse<String> r = http.send(req.GET().build(), HttpResponse.BodyHandlers.ofString());
        return r.statusCode() == 200 ? json.readTree(r.body()) : null;
    }

    private boolean existe(String url) throws Exception {
        HttpResponse<Void> r = http.send(base(url).method("HEAD", HttpRequest.BodyPublishers.noBody()).build(),
                HttpResponse.BodyHandlers.discarding());
        return r.statusCode() == 200;
    }

    private static boolean variosArtistas(Obra o) {
        return o.getCriador().toLowerCase().startsWith("vários");
    }

    private static String enc(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }

    /** Minúsculas, sem acentos nem pontuação: usada para comparar títulos. */
    private static String simplificar(String s) {
        return Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}", "")
                .toLowerCase().replaceAll("[^a-z0-9]", "");
    }
}
