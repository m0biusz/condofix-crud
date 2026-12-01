package br.edu.unoesc.condofix.domain;

import java.time.LocalDateTime;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "chamados")
public class Chamado extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "condominio_id", nullable = false)
    private Condominio condominio;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "autor_id", nullable = false)
    private Usuario autor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "responsavel_id")
    private Usuario responsavel;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "unidade_id")
    private Unidade unidade;

    @Column(nullable = false, length = 150)
    private String titulo;

    @Column(nullable = false, length = 2000)
    private String descricao;

    @Column(name = "local_texto", nullable = false, length = 180)
    private String localTexto;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "prioridade_sugerida", nullable = false, length = 12)
    private Prioridade prioridadeSugerida;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 12)
    private Prioridade prioridade;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private StatusChamado status;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 10)
    private Visibilidade visibilidade;

    @Column(name = "data_abertura", nullable = false)
    private LocalDateTime dataAbertura;

    @Column(name = "data_conclusao")
    private LocalDateTime dataConclusao;

    protected Chamado() {}

    public Chamado(Condominio condominio, Categoria categoria, Usuario autor,
                   Unidade unidade, String titulo, String descricao, String localTexto,
                   Prioridade prioridadeSugerida) {
        this.condominio = condominio;
        this.categoria = categoria;
        this.autor = autor;
        this.unidade = unidade;
        this.titulo = titulo;
        this.descricao = descricao;
        this.localTexto = localTexto;
        this.prioridadeSugerida = prioridadeSugerida;
        this.prioridade = Prioridade.NORMAL;
        this.status = StatusChamado.ABERTO;
        this.visibilidade = Visibilidade.PRIVADO;
        this.dataAbertura = LocalDateTime.now(java.time.Clock.systemUTC());
    }

    public Condominio getCondominio() { return condominio; }
    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }
    public Usuario getAutor() { return autor; }
    public Usuario getResponsavel() { return responsavel; }
    public void setResponsavel(Usuario responsavel) { this.responsavel = responsavel; }
    public Unidade getUnidade() { return unidade; }
    public void setUnidade(Unidade unidade) { this.unidade = unidade; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public String getLocalTexto() { return localTexto; }
    public void setLocalTexto(String localTexto) { this.localTexto = localTexto; }
    public Prioridade getPrioridadeSugerida() { return prioridadeSugerida; }
    public void setPrioridadeSugerida(Prioridade prioridadeSugerida) { this.prioridadeSugerida = prioridadeSugerida; }
    public Prioridade getPrioridade() { return prioridade; }
    public void setPrioridade(Prioridade prioridade) { this.prioridade = prioridade; }
    public StatusChamado getStatus() { return status; }
    public void setStatus(StatusChamado status) { this.status = status; }
    public Visibilidade getVisibilidade() { return visibilidade; }
    public void setVisibilidade(Visibilidade visibilidade) { this.visibilidade = visibilidade; }
    public LocalDateTime getDataAbertura() { return dataAbertura; }
    public LocalDateTime getDataConclusao() { return dataConclusao; }
    public void setDataConclusao(LocalDateTime dataConclusao) { this.dataConclusao = dataConclusao; }
}
