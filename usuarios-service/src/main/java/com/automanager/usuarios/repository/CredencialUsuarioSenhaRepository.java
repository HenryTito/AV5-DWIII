package com.automanager.usuarios.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.automanager.usuarios.entity.CredencialUsuarioSenha;

public interface CredencialUsuarioSenhaRepository extends JpaRepository<CredencialUsuarioSenha, Long> {
    Optional<CredencialUsuarioSenha> findByNomeUsuarioIgnoreCase(String nomeUsuario);
}