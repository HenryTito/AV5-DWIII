package com.automanager.catalogo.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.automanager.catalogo.dto.CatalogoDto.MercadoriaRequest;
import com.automanager.catalogo.dto.CatalogoDto.MercadoriaResponse;
import com.automanager.catalogo.dto.CatalogoDto.ServicoRequest;
import com.automanager.catalogo.dto.CatalogoDto.ServicoResponse;
import com.automanager.catalogo.entity.Mercadoria;
import com.automanager.catalogo.entity.Servico;
import com.automanager.catalogo.exception.NotFoundException;
import com.automanager.catalogo.repository.MercadoriaRepository;
import com.automanager.catalogo.repository.ServicoRepository;

@Service
@Transactional
public class CatalogoServiceImpl implements CatalogoService {

    private final MercadoriaRepository mercadoriaRepository;
    private final ServicoRepository servicoRepository;

    public CatalogoServiceImpl(MercadoriaRepository mercadoriaRepository, ServicoRepository servicoRepository) {
        this.mercadoriaRepository = mercadoriaRepository;
        this.servicoRepository = servicoRepository;
    }

    @Override
    public MercadoriaResponse criarMercadoria(MercadoriaRequest request) {
        Mercadoria mercadoria = new Mercadoria();
        mercadoria.setCadastro(LocalDateTime.now());
        aplicarMercadoria(mercadoria, request);
        return toMercadoriaResponse(mercadoriaRepository.save(mercadoria));
    }

    @Override
    @Transactional(readOnly = true)
    public List<MercadoriaResponse> listarMercadorias(Long empresaId) {
        List<Mercadoria> items = empresaId == null ? mercadoriaRepository.findAll() : mercadoriaRepository.findByEmpresaId(empresaId);
        return items.stream().map(this::toMercadoriaResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public MercadoriaResponse buscarMercadoria(Long id) {
        return toMercadoriaResponse(obterMercadoria(id));
    }

    @Override
    public MercadoriaResponse atualizarMercadoria(Long id, MercadoriaRequest request) {
        Mercadoria mercadoria = obterMercadoria(id);
        aplicarMercadoria(mercadoria, request);
        return toMercadoriaResponse(mercadoriaRepository.save(mercadoria));
    }

    @Override
    public void excluirMercadoria(Long id) {
        mercadoriaRepository.delete(obterMercadoria(id));
    }

    @Override
    public ServicoResponse criarServico(ServicoRequest request) {
        Servico servico = new Servico();
        servico.setCadastro(LocalDateTime.now());
        aplicarServico(servico, request);
        return toServicoResponse(servicoRepository.save(servico));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ServicoResponse> listarServicos(Long empresaId) {
        List<Servico> items = empresaId == null ? servicoRepository.findAll() : servicoRepository.findByEmpresaId(empresaId);
        return items.stream().map(this::toServicoResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ServicoResponse buscarServico(Long id) {
        return toServicoResponse(obterServico(id));
    }

    @Override
    public ServicoResponse atualizarServico(Long id, ServicoRequest request) {
        Servico servico = obterServico(id);
        aplicarServico(servico, request);
        return toServicoResponse(servicoRepository.save(servico));
    }

    @Override
    public void excluirServico(Long id) {
        servicoRepository.delete(obterServico(id));
    }

    private Mercadoria obterMercadoria(Long id) {
        return mercadoriaRepository.findById(id).orElseThrow(() -> new NotFoundException("Mercadoria não encontrada"));
    }

    private Servico obterServico(Long id) {
        return servicoRepository.findById(id).orElseThrow(() -> new NotFoundException("Serviço não encontrado"));
    }

    private void aplicarMercadoria(Mercadoria mercadoria, MercadoriaRequest request) {
        mercadoria.setEmpresaId(request.empresaId());
        mercadoria.setValidade(request.validade());
        mercadoria.setFabricacao(request.fabricacao());
        mercadoria.setNome(request.nome());
        mercadoria.setValor(request.valor());
        mercadoria.setQuantidade(request.quantidade());
        mercadoria.setDescricao(request.descricao());
    }

    private void aplicarServico(Servico servico, ServicoRequest request) {
        servico.setEmpresaId(request.empresaId());
        servico.setNome(request.nome());
        servico.setValor(request.valor());
        servico.setDescricao(request.descricao());
    }

    private MercadoriaResponse toMercadoriaResponse(Mercadoria mercadoria) {
        return new MercadoriaResponse(
            mercadoria.getId(),
            mercadoria.getVersao(),
            mercadoria.getEmpresaId(),
            mercadoria.getValidade(),
            mercadoria.getFabricacao(),
            mercadoria.getCadastro(),
            mercadoria.getNome(),
            mercadoria.getValor(),
            mercadoria.getQuantidade(),
            mercadoria.getDescricao(),
            mercadoria.isDisponivel()
        );
    }

    private ServicoResponse toServicoResponse(Servico servico) {
        return new ServicoResponse(
            servico.getId(),
            servico.getEmpresaId(),
            servico.getNome(),
            servico.getValor(),
            servico.getDescricao(),
            servico.getCadastro()
        );
    }
}