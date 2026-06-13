package com.automanager.vendas.service;

import java.time.LocalDate;
import java.util.List;

import com.automanager.vendas.dto.VendaDto.VendaRequest;
import com.automanager.vendas.dto.VendaDto.VendaResponse;

public interface VendaService {
    VendaResponse criar(VendaRequest request);
    List<VendaResponse> listar(Long empresaId, LocalDate inicio, LocalDate fim);
    VendaResponse buscarPorId(Long id);
    VendaResponse atualizar(Long id, VendaRequest request);
    void excluir(Long id);
}