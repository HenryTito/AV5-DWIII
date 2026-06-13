package com.automanager.vendas.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.automanager.vendas.entity.Venda;

public interface VendaRepository extends JpaRepository<Venda, Long> {
    List<Venda> findByEmpresaId(Long empresaId);
    List<Venda> findByEmpresaIdAndCadastroBetween(Long empresaId, LocalDateTime inicio, LocalDateTime fim);
}