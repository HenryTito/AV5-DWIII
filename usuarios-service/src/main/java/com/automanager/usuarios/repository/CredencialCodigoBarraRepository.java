package com.automanager.usuarios.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.automanager.usuarios.entity.CredencialCodigoBarra;

public interface CredencialCodigoBarraRepository extends JpaRepository<CredencialCodigoBarra, Long> {
    Optional<CredencialCodigoBarra> findByCodigo(Long codigo);
}