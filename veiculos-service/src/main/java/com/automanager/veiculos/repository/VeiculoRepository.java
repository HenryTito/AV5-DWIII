package com.automanager.veiculos.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.automanager.veiculos.entity.Veiculo;

public interface VeiculoRepository extends JpaRepository<Veiculo, Long> {
    List<Veiculo> findByEmpresaId(Long empresaId);
}