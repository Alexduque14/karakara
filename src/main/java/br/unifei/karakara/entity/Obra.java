package br.unifei.karakara.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "obras")
public class Obra {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String titulo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoObra tipo;

    @Column(nullable = false)
    private int ano;

    /** Diretor, autor, artista ou emissora, conforme o tipo. */
    @Column(nullable = false, length = 200)
    private String criador;

    @Column(length = 100)
    private String genero;

    @Column(length = 1000)
    private String sinopse;

    /** Endereço da capa em uma API pública (TMDB, Open Library, iTunes, Cover Art Archive). */
    @Column(name = "capa_url", length = 500)
    private String capaUrl;

    protected Obra() {}

    public Obra(String titulo, TipoObra tipo, int ano, String criador, String genero, String sinopse) {
        this.titulo = titulo;
        this.tipo = tipo;
        this.ano = ano;
        this.criador = criador;
        this.genero = genero;
        this.sinopse = sinopse;
    }

    public Long getId() { return id; }
    public String getTitulo() { return titulo; }
    public TipoObra getTipo() { return tipo; }
    public int getAno() { return ano; }
    public String getCriador() { return criador; }
    public String getGenero() { return genero; }
    public String getSinopse() { return sinopse; }
    public String getCapaUrl() { return capaUrl; }
    public void setCapaUrl(String capaUrl) { this.capaUrl = capaUrl; }
}
