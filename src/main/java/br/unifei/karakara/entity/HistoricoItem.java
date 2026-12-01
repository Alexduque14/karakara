package br.unifei.karakara.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "historico",
        uniqueConstraints = @UniqueConstraint(columnNames = {"usuario_id", "obra_id"}))
public class HistoricoItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "obra_id")
    private Obra obra;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusHistorico status;

    @Column(name = "atualizado_em", nullable = false)
    private Instant atualizadoEm = Instant.now();

    protected HistoricoItem() {}

    public HistoricoItem(Usuario usuario, Obra obra, StatusHistorico status) {
        this.usuario = usuario;
        this.obra = obra;
        this.status = status;
    }

    public void setStatus(StatusHistorico status) {
        this.status = status;
        this.atualizadoEm = Instant.now();
    }

    public Long getId() { return id; }
    public Usuario getUsuario() { return usuario; }
    public Obra getObra() { return obra; }
    public StatusHistorico getStatus() { return status; }
    public Instant getAtualizadoEm() { return atualizadoEm; }
}
