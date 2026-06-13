package com.automanager.vendas.entity;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

@Entity
public class ItemVenda {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long mercadoriaId;
    private String mercadoriaNomeSnapshot;

    @Column(precision = 10, scale = 2, nullable = false)
    private BigDecimal valorUnitarioSnapshot;

    @Column(nullable = false)
    private long quantidade;

    @Column(precision = 10, scale = 2, nullable = false)
    private BigDecimal subtotal;

    @ManyToOne(fetch = FetchType.LAZY)
    private Venda venda;

    public Long getId() { return id; }
    public Long getMercadoriaId() { return mercadoriaId; }
    public String getMercadoriaNomeSnapshot() { return mercadoriaNomeSnapshot; }
    public BigDecimal getValorUnitarioSnapshot() { return valorUnitarioSnapshot; }
    public long getQuantidade() { return quantidade; }
    public BigDecimal getSubtotal() { return subtotal; }
    public Venda getVenda() { return venda; }
    public void setId(Long id) { this.id = id; }
    public void setMercadoriaId(Long mercadoriaId) { this.mercadoriaId = mercadoriaId; }
    public void setMercadoriaNomeSnapshot(String mercadoriaNomeSnapshot) { this.mercadoriaNomeSnapshot = mercadoriaNomeSnapshot; }
    public void setValorUnitarioSnapshot(BigDecimal valorUnitarioSnapshot) { this.valorUnitarioSnapshot = valorUnitarioSnapshot; }
    public void setQuantidade(long quantidade) { this.quantidade = quantidade; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }
    public void setVenda(Venda venda) { this.venda = venda; }
}