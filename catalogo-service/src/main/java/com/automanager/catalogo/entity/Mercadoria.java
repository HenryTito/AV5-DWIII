package com.automanager.catalogo.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import jakarta.persistence.Version;

@Entity
public class Mercadoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private Long versao;

    @Column(nullable = false)
    private Long empresaId;

    @Column(nullable = false)
    private LocalDate validade;

    @Column(nullable = false)
    private LocalDate fabricacao;

    @Column(nullable = false)
    private LocalDateTime cadastro;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal valor;

    @Column(nullable = false)
    private long quantidade;

    private String descricao;

    @Transient
    private boolean disponivel;

    public Long getId() { return id; }
    public Long getVersao() { return versao; }
    public Long getEmpresaId() { return empresaId; }
    public LocalDate getValidade() { return validade; }
    public LocalDate getFabricacao() { return fabricacao; }
    public LocalDateTime getCadastro() { return cadastro; }
    public String getNome() { return nome; }
    public BigDecimal getValor() { return valor; }
    public long getQuantidade() { return quantidade; }
    public String getDescricao() { return descricao; }
    public boolean isDisponivel() { return quantidade > 0; }
    public void setId(Long id) { this.id = id; }
    public void setVersao(Long versao) { this.versao = versao; }
    public void setEmpresaId(Long empresaId) { this.empresaId = empresaId; }
    public void setValidade(LocalDate validade) { this.validade = validade; }
    public void setFabricacao(LocalDate fabricacao) { this.fabricacao = fabricacao; }
    public void setCadastro(LocalDateTime cadastro) { this.cadastro = cadastro; }
    public void setNome(String nome) { this.nome = nome; }
    public void setValor(BigDecimal valor) { this.valor = valor; }
    public void setQuantidade(long quantidade) { this.quantidade = quantidade; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public void setDisponivel(boolean disponivel) { this.disponivel = disponivel; }
}