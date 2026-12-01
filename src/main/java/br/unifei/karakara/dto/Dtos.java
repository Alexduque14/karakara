package br.unifei.karakara.dto;

import br.unifei.karakara.entity.StatusHistorico;
import br.unifei.karakara.entity.TipoObra;
import jakarta.validation.constraints.*;

import java.time.Instant;
import java.util.List;

/** Objetos de transferência da API REST. Nunca expõem senha nem e-mail de terceiros. */
public final class Dtos {
    private Dtos() {}

    public record CredenciaisRequest(
            @NotBlank(message = "Informe o e-mail.")
            @Email(message = "E-mail inválido.")
            @Size(max = 160, message = "E-mail muito longo.")
            String email,
            @NotBlank(message = "Informe a senha.")
            @Size(min = 6, max = 100, message = "A senha deve ter de 6 a 100 caracteres.")
            String senha) {}

    public record UsuarioResponse(Long id, String email, String nome, String bio) {}

    public record PerfilUpdateRequest(
            @NotBlank(message = "Informe um nome.")
            @Size(max = 60, message = "O nome deve ter no máximo 60 caracteres.")
            String nome,
            @Size(max = 300, message = "A bio deve ter no máximo 300 caracteres.")
            String bio) {}

    public record PerfilPublico(Long id, String nome, String bio, Instant desde,
                                long totalAvaliacoes, long totalObras,
                                List<AvaliacaoResponse> avaliacoes) {}

    public record ObraResponse(Long id, String titulo, TipoObra tipo, int ano, String criador,
                               String genero, String sinopse, String capaUrl, Double notaMedia, long totalAvaliacoes) {}

    public record AvaliacaoRequest(
            @Min(value = 1, message = "A nota deve ser de 1 a 5.")
            @Max(value = 5, message = "A nota deve ser de 1 a 5.")
            int nota,
            @Size(max = 2000, message = "A resenha deve ter no máximo 2000 caracteres.")
            String resenha) {}

    public record AvaliacaoResponse(Long id, int nota, String resenha, Instant criadoEm,
                                    Long usuarioId, String usuarioNome,
                                    Long obraId, String obraTitulo, TipoObra obraTipo) {}

    public record HistoricoRequest(@NotNull(message = "Informe o status.") StatusHistorico status) {}

    public record HistoricoResponse(Long id, ObraResponse obra, StatusHistorico status, Instant atualizadoEm) {}

    /** Situação do usuário logado em relação a uma obra. */
    public record MeuRegistro(AvaliacaoResponse avaliacao, StatusHistorico status) {}

    public record Erro(String mensagem) {}
}
