package com.automanager.empresas.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;

@Entity
public class Empresa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String razaoSocial;

    private String nomeFantasia;

    @Column(nullable = false)
    private LocalDateTime cadastro;

    @OneToMany(mappedBy = "empresa", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Telefone> telefones = new ArrayList<>();

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    private Endereco endereco;

    public void addTelefone(Telefone telefone) {
        telefone.setEmpresa(this);
        telefones.add(telefone);
    }

    public void clearTelefones() {
        telefones.forEach(item -> item.setEmpresa(null));
        telefones.clear();
    }

    public Long getId() { return id; }
    public String getRazaoSocial() { return razaoSocial; }
    public String getNomeFantasia() { return nomeFantasia; }
    public LocalDateTime getCadastro() { return cadastro; }
    public List<Telefone> getTelefones() { return telefones; }
    public Endereco getEndereco() { return endereco; }
    public void setId(Long id) { this.id = id; }
    public void setRazaoSocial(String razaoSocial) { this.razaoSocial = razaoSocial; }
    public void setNomeFantasia(String nomeFantasia) { this.nomeFantasia = nomeFantasia; }
    public void setCadastro(LocalDateTime cadastro) { this.cadastro = cadastro; }
    public void setTelefones(List<Telefone> telefones) { this.telefones = telefones; }
    public void setEndereco(Endereco endereco) { this.endereco = endereco; }
}