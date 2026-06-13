package com.automanager.vendas.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;

@Entity
public class Venda {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime cadastro;

    @Column(nullable = false)
    private String identificacao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusVenda status = StatusVenda.ABERTA;

    private Long clienteId;
    private String clienteNomeSnapshot;
    private Long funcionarioId;
    private String funcionarioNomeSnapshot;
    private Long veiculoId;
    private String veiculoPlacaSnapshot;

    @Column(nullable = false)
    private Long empresaId;

    @OneToMany(mappedBy = "venda", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ItemVenda> itens = new ArrayList<>();

    @OneToMany(mappedBy = "venda", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ItemServico> servicos = new ArrayList<>();

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valorTotal;

    public void addItem(ItemVenda item) {
        item.setVenda(this);
        itens.add(item);
    }

    public void addServico(ItemServico item) {
        item.setVenda(this);
        servicos.add(item);
    }

    public void clearFilhos() {
        itens.forEach(item -> item.setVenda(null));
        servicos.forEach(item -> item.setVenda(null));
        itens.clear();
        servicos.clear();
    }

    public Long getId() { return id; }
    public LocalDateTime getCadastro() { return cadastro; }
    public String getIdentificacao() { return identificacao; }
    public StatusVenda getStatus() { return status; }
    public Long getClienteId() { return clienteId; }
    public String getClienteNomeSnapshot() { return clienteNomeSnapshot; }
    public Long getFuncionarioId() { return funcionarioId; }
    public String getFuncionarioNomeSnapshot() { return funcionarioNomeSnapshot; }
    public Long getVeiculoId() { return veiculoId; }
    public String getVeiculoPlacaSnapshot() { return veiculoPlacaSnapshot; }
    public Long getEmpresaId() { return empresaId; }
    public List<ItemVenda> getItens() { return itens; }
    public List<ItemServico> getServicos() { return servicos; }
    public BigDecimal getValorTotal() { return valorTotal; }
    public void setId(Long id) { this.id = id; }
    public void setCadastro(LocalDateTime cadastro) { this.cadastro = cadastro; }
    public void setIdentificacao(String identificacao) { this.identificacao = identificacao; }
    public void setStatus(StatusVenda status) { this.status = status; }
    public void setClienteId(Long clienteId) { this.clienteId = clienteId; }
    public void setClienteNomeSnapshot(String clienteNomeSnapshot) { this.clienteNomeSnapshot = clienteNomeSnapshot; }
    public void setFuncionarioId(Long funcionarioId) { this.funcionarioId = funcionarioId; }
    public void setFuncionarioNomeSnapshot(String funcionarioNomeSnapshot) { this.funcionarioNomeSnapshot = funcionarioNomeSnapshot; }
    public void setVeiculoId(Long veiculoId) { this.veiculoId = veiculoId; }
    public void setVeiculoPlacaSnapshot(String veiculoPlacaSnapshot) { this.veiculoPlacaSnapshot = veiculoPlacaSnapshot; }
    public void setEmpresaId(Long empresaId) { this.empresaId = empresaId; }
    public void setItens(List<ItemVenda> itens) { this.itens = itens; }
    public void setServicos(List<ItemServico> servicos) { this.servicos = servicos; }
    public void setValorTotal(BigDecimal valorTotal) { this.valorTotal = valorTotal; }
}