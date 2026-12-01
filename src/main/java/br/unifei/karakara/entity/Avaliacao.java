package br.unifei.karakara.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "avaliacoes",
        uniqueConstraints = @UniqueConstraint(columnNames = {"usuario_id", "obra_id"}))
public class Avaliacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "obra_id")
    private Obra obra;

    @Column(nullable = false)
    private int nota;

    @Column(length = 2000)
    private String resenha;

    @Column(name = "criado_em", nullable = false)
    private Instant criadoEm = Instant.now();

    protected Avaliacao() {}

    public Avaliacao(Usuario usuario, Obra obra, int nota, String resenha) {
        this.usuario = usuario;
        this.obra = obra;
        this.nota = nota;
        this.resenha = resenha;
    }

    public void atualizar(int nota, String resenha) {
        this.nota = nota;
        this.resenha = resenha;
        this.criadoEm = Instant.now();
    }

    public Long getId() { return id; }
    public Usuario getUsuario() { return usuario; }
    public Obra getObra() { return obra; }
    public int getNota() { return nota; }
    public String getResenha() { return resenha; }
    public Instant getCriadoEm() { return criadoEm; }
}
