package com.automanager.empresas.service;

import java.util.List;

import com.automanager.empresas.dto.EmpresaDto.EmpresaRequest;
import com.automanager.empresas.dto.EmpresaDto.EmpresaResponse;

public interface EmpresaService {

    EmpresaResponse criar(EmpresaRequest request);

    List<EmpresaResponse> listar();

    EmpresaResponse buscarPorId(Long id);

    EmpresaResponse atualizar(Long id, EmpresaRequest request);

    void excluir(Long id);
}