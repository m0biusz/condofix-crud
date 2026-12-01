package br.edu.unoesc.condofix.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "unidades")
public class Unidade extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "condominio_id", nullable = false)
    private Condominio condominio;

    @Column(nullable = false, length = 30)
    private String bloco;

    @Column(nullable = false, length = 20)
    private String numero;

    protected Unidade() {}

    public Unidade(Condominio condominio, String bloco, String numero) {
        this.condominio = condominio;
        this.bloco = bloco;
        this.numero = numero;
    }

    public Condominio getCondominio() { return condominio; }
    public void setCondominio(Condominio condominio) { this.condominio = condominio; }
    public String getBloco() { return bloco; }
    public void setBloco(String bloco) { this.bloco = bloco; }
    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }
}
