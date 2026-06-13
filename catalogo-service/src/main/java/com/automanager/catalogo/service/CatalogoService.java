package com.automanager.catalogo.service;

import java.util.List;

import com.automanager.catalogo.dto.CatalogoDto.MercadoriaRequest;
import com.automanager.catalogo.dto.CatalogoDto.MercadoriaResponse;
import com.automanager.catalogo.dto.CatalogoDto.ServicoRequest;
import com.automanager.catalogo.dto.CatalogoDto.ServicoResponse;

public interface CatalogoService {
    MercadoriaResponse criarMercadoria(MercadoriaRequest request);
    List<MercadoriaResponse> listarMercadorias(Long empresaId);
    MercadoriaResponse buscarMercadoria(Long id);
    MercadoriaResponse atualizarMercadoria(Long id, MercadoriaRequest request);
    void excluirMercadoria(Long id);
    ServicoResponse criarServico(ServicoRequest request);
    List<ServicoResponse> listarServicos(Long empresaId);
    ServicoResponse buscarServico(Long id);
    ServicoResponse atualizarServico(Long id, ServicoRequest request);
    void excluirServico(Long id);
}