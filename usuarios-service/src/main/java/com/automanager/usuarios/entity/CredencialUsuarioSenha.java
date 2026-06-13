package com.automanager.usuarios.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;

@Entity
public class CredencialUsuarioSenha extends Credencial {

    @Column(nullable = false, unique = true)
    private String nomeUsuario;

    @Column(nullable = false)
    private String senha;

    public String getNomeUsuario() {
        return nomeUsuario;
    }

    public String getSenha() {
        return senha;
    }

    public void setNomeUsuario(String nomeUsuario) {
        this.nomeUsuario = nomeUsuario;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }
}