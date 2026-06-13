package com.automanager.catalogo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.automanager.catalogo.entity.Mercadoria;

public interface MercadoriaRepository extends JpaRepository<Mercadoria, Long> {
    List<Mercadoria> findByEmpresaId(Long empresaId);
}