package com.automanager.vendas.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.automanager.vendas.dto.VendaDto;
import com.automanager.vendas.dto.VendaDto.ItemServicoRequest;
import com.automanager.vendas.dto.VendaDto.ItemVendaRequest;
import com.automanager.vendas.dto.VendaDto.VendaRequest;
import com.automanager.vendas.dto.VendaDto.VendaResponse;
import com.automanager.vendas.entity.ItemServico;
import com.automanager.vendas.entity.ItemVenda;
import com.automanager.vendas.entity.StatusVenda;
import com.automanager.vendas.entity.Venda;
import com.automanager.vendas.exception.BusinessException;
import com.automanager.vendas.exception.NotFoundException;
import com.automanager.vendas.repository.VendaRepository;

@Service
@Transactional
public class VendaServiceImpl implements VendaService {

    private final VendaRepository vendaRepository;

    public VendaServiceImpl(VendaRepository vendaRepository) {
        this.vendaRepository = vendaRepository;
    }

    @Override
    public VendaResponse criar(VendaRequest request) {
        Venda venda = new Venda();
        venda.setCadastro(LocalDateTime.now());
        aplicar(venda, request);
        return toResponse(vendaRepository.save(venda));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VendaResponse> listar(Long empresaId, LocalDate inicio, LocalDate fim) {
        List<Venda> items;
        if (empresaId != null && inicio != null && fim != null) {
            items = vendaRepository.findByEmpresaIdAndCadastroBetween(empresaId, inicio.atStartOfDay(), fim.atTime(LocalTime.MAX));
        } else if (empresaId != null) {
            items = vendaRepository.findByEmpresaId(empresaId);
        } else {
            items = vendaRepository.findAll();
        }
        return items.stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public VendaResponse buscarPorId(Long id) {
        return toResponse(obter(id));
    }

    @Override
    public VendaResponse atualizar(Long id, VendaRequest request) {
        Venda venda = obter(id);
        aplicar(venda, request);
        return toResponse(vendaRepository.save(venda));
    }

    @Override
    public void excluir(Long id) {
        vendaRepository.delete(obter(id));
    }

    private Venda obter(Long id) {
        return vendaRepository.findById(id).orElseThrow(() -> new NotFoundException("Venda não encontrada"));
    }

    private void aplicar(Venda venda, VendaRequest request) {
        if ((request.itens() == null || request.itens().isEmpty()) && (request.servicos() == null || request.servicos().isEmpty())) {
            throw new BusinessException("A venda deve possuir ao menos um item de mercadoria ou serviço");
        }
        venda.setIdentificacao(request.identificacao());
        venda.setStatus(request.status() == null ? StatusVenda.ABERTA : request.status());
        venda.setClienteId(request.clienteId());
        venda.setClienteNomeSnapshot(request.clienteNomeSnapshot());
        venda.setFuncionarioId(request.funcionarioId());
        venda.setFuncionarioNomeSnapshot(request.funcionarioNomeSnapshot());
        venda.setVeiculoId(request.veiculoId());
        venda.setVeiculoPlacaSnapshot(request.veiculoPlacaSnapshot());
        venda.setEmpresaId(request.empresaId());
        venda.clearFilhos();

        BigDecimal total = BigDecimal.ZERO;
        if (request.itens() != null) {
            for (ItemVendaRequest itemRequest : request.itens()) {
                ItemVenda item = new ItemVenda();
                item.setMercadoriaId(itemRequest.mercadoriaId());
                item.setMercadoriaNomeSnapshot(itemRequest.mercadoriaNomeSnapshot());
                item.setValorUnitarioSnapshot(itemRequest.valorUnitarioSnapshot());
                item.setQuantidade(itemRequest.quantidade());
                BigDecimal subtotal = itemRequest.valorUnitarioSnapshot().multiply(BigDecimal.valueOf(itemRequest.quantidade()));
                item.setSubtotal(subtotal);
                venda.addItem(item);
                total = total.add(subtotal);
            }
        }
        if (request.servicos() != null) {
            for (ItemServicoRequest itemRequest : request.servicos()) {
                ItemServico item = new ItemServico();
                item.setServicoId(itemRequest.servicoId());
                item.setServicoNomeSnapshot(itemRequest.servicoNomeSnapshot());
                item.setValorSnapshot(itemRequest.valorSnapshot());
                item.setSubtotal(itemRequest.valorSnapshot());
                venda.addServico(item);
                total = total.add(itemRequest.valorSnapshot());
            }
        }
        venda.setValorTotal(total);
    }

    private VendaResponse toResponse(Venda venda) {
        return new VendaResponse(
            venda.getId(),
            venda.getCadastro(),
            venda.getIdentificacao(),
            venda.getStatus(),
            venda.getClienteId(),
            venda.getClienteNomeSnapshot(),
            venda.getFuncionarioId(),
            venda.getFuncionarioNomeSnapshot(),
            venda.getVeiculoId(),
            venda.getVeiculoPlacaSnapshot(),
            venda.getEmpresaId(),
            venda.getItens().stream().map(item -> new VendaDto.ItemVendaResponse(item.getId(), item.getMercadoriaId(), item.getMercadoriaNomeSnapshot(), item.getValorUnitarioSnapshot(), item.getQuantidade(), item.getSubtotal())).toList(),
            venda.getServicos().stream().map(item -> new VendaDto.ItemServicoResponse(item.getId(), item.getServicoId(), item.getServicoNomeSnapshot(), item.getValorSnapshot(), item.getSubtotal())).toList(),
            venda.getValorTotal()
        );
    }
}