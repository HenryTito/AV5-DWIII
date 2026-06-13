package com.automanager.veiculos.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.automanager.veiculos.dto.VeiculoDto.VeiculoRequest;
import com.automanager.veiculos.dto.VeiculoDto.VeiculoResponse;
import com.automanager.veiculos.entity.Veiculo;
import com.automanager.veiculos.exception.NotFoundException;
import com.automanager.veiculos.repository.VeiculoRepository;

@Service
@Transactional
public class VeiculoServiceImpl implements VeiculoService {

    private final VeiculoRepository veiculoRepository;

    public VeiculoServiceImpl(VeiculoRepository veiculoRepository) {
        this.veiculoRepository = veiculoRepository;
    }

    @Override
    public VeiculoResponse criar(VeiculoRequest request) {
        Veiculo veiculo = new Veiculo();
        aplicar(veiculo, request);
        return toResponse(veiculoRepository.save(veiculo));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VeiculoResponse> listar(Long empresaId) {
        List<Veiculo> items = empresaId == null ? veiculoRepository.findAll() : veiculoRepository.findByEmpresaId(empresaId);
        return items.stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public VeiculoResponse buscarPorId(Long id) {
        return toResponse(obter(id));
    }

    @Override
    public VeiculoResponse atualizar(Long id, VeiculoRequest request) {
        Veiculo veiculo = obter(id);
        aplicar(veiculo, request);
        return toResponse(veiculoRepository.save(veiculo));
    }

    @Override
    public void excluir(Long id) {
        veiculoRepository.delete(obter(id));
    }

    private Veiculo obter(Long id) {
        return veiculoRepository.findById(id).orElseThrow(() -> new NotFoundException("Veículo não encontrado"));
    }

    private void aplicar(Veiculo veiculo, VeiculoRequest request) {
        veiculo.setTipo(request.tipo());
        veiculo.setModelo(request.modelo());
        veiculo.setPlaca(request.placa());
        veiculo.setProprietarioId(request.proprietarioId());
        veiculo.setEmpresaId(request.empresaId());
    }

    private VeiculoResponse toResponse(Veiculo veiculo) {
        return new VeiculoResponse(veiculo.getId(), veiculo.getTipo(), veiculo.getModelo(), veiculo.getPlaca(), veiculo.getProprietarioId(), veiculo.getEmpresaId());
    }
}