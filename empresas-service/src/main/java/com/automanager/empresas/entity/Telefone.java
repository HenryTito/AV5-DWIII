package com.automanager.empresas.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

@Entity
public class Telefone {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String ddd;

    @Column(nullable = false)
    private String numero;

    @ManyToOne(fetch = FetchType.LAZY)
    private Empresa empresa;

    public Long getId() { return id; }
    public String getDdd() { return ddd; }
    public String getNumero() { return numero; }
    public Empresa getEmpresa() { return empresa; }
    public void setId(Long id) { this.id = id; }
    public void setDdd(String ddd) { this.ddd = ddd; }
    public void setNumero(String numero) { this.numero = numero; }
    public void setEmpresa(Empresa empresa) { this.empresa = empresa; }
}