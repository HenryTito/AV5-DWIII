package com.automanager.veiculos.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Veiculo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoVeiculo tipo;

    @Column(nullable = false)
    private String modelo;

    @Column(nullable = false, unique = true)
    private String placa;

    @Column(nullable = false)
    private Long proprietarioId;

    @Column(nullable = false)
    private Long empresaId;

    public Long getId() { return id; }
    public TipoVeiculo getTipo() { return tipo; }
    public String getModelo() { return modelo; }
    public String getPlaca() { return placa; }
    public Long getProprietarioId() { return proprietarioId; }
    public Long getEmpresaId() { return empresaId; }
    public void setId(Long id) { this.id = id; }
    public void setTipo(TipoVeiculo tipo) { this.tipo = tipo; }
    public void setModelo(String modelo) { this.modelo = modelo; }
    public void setPlaca(String placa) { this.placa = placa; }
    public void setProprietarioId(Long proprietarioId) { this.proprietarioId = proprietarioId; }
    public void setEmpresaId(Long empresaId) { this.empresaId = empresaId; }
}