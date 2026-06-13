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
public class ItemServico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long servicoId;
    private String servicoNomeSnapshot;

    @Column(precision = 10, scale = 2, nullable = false)
    private BigDecimal valorSnapshot;

    @Column(precision = 10, scale = 2, nullable = false)
    private BigDecimal subtotal;

    @ManyToOne(fetch = FetchType.LAZY)
    private Venda venda;

    public Long getId() { return id; }
    public Long getServicoId() { return servicoId; }
    public String getServicoNomeSnapshot() { return servicoNomeSnapshot; }
    public BigDecimal getValorSnapshot() { return valorSnapshot; }
    public BigDecimal getSubtotal() { return subtotal; }
    public Venda getVenda() { return venda; }
    public void setId(Long id) { this.id = id; }
    public void setServicoId(Long servicoId) { this.servicoId = servicoId; }
    public void setServicoNomeSnapshot(String servicoNomeSnapshot) { this.servicoNomeSnapshot = servicoNomeSnapshot; }
    public void setValorSnapshot(BigDecimal valorSnapshot) { this.valorSnapshot = valorSnapshot; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }
    public void setVenda(Venda venda) { this.venda = venda; }
}