package com.automanager.empresas.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.automanager.empresas.entity.Empresa;

public interface EmpresaRepository extends JpaRepository<Empresa, Long> {
}