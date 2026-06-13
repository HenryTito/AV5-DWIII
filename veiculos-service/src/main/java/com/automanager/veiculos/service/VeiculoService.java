package com.automanager.veiculos.service;

import java.util.List;

import com.automanager.veiculos.dto.VeiculoDto.VeiculoRequest;
import com.automanager.veiculos.dto.VeiculoDto.VeiculoResponse;

public interface VeiculoService {
    VeiculoResponse criar(VeiculoRequest request);
    List<VeiculoResponse> listar(Long empresaId);
    VeiculoResponse buscarPorId(Long id);
    VeiculoResponse atualizar(Long id, VeiculoRequest request);
    void excluir(Long id);
}