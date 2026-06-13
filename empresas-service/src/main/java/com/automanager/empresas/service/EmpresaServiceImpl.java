package com.automanager.empresas.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.automanager.empresas.dto.EmpresaDto;
import com.automanager.empresas.dto.EmpresaDto.EmpresaRequest;
import com.automanager.empresas.dto.EmpresaDto.EmpresaResponse;
import com.automanager.empresas.entity.Empresa;
import com.automanager.empresas.entity.Endereco;
import com.automanager.empresas.entity.Telefone;
import com.automanager.empresas.exception.NotFoundException;
import com.automanager.empresas.repository.EmpresaRepository;

@Service
@Transactional
public class EmpresaServiceImpl implements EmpresaService {

    private final EmpresaRepository empresaRepository;

    public EmpresaServiceImpl(EmpresaRepository empresaRepository) {
        this.empresaRepository = empresaRepository;
    }

    @Override
    public EmpresaResponse criar(EmpresaRequest request) {
        Empresa empresa = new Empresa();
        empresa.setCadastro(LocalDateTime.now());
        aplicar(empresa, request);
        return toResponse(empresaRepository.save(empresa));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmpresaResponse> listar() {
        return empresaRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public EmpresaResponse buscarPorId(Long id) {
        return toResponse(obter(id));
    }

    @Override
    public EmpresaResponse atualizar(Long id, EmpresaRequest request) {
        Empresa empresa = obter(id);
        aplicar(empresa, request);
        return toResponse(empresaRepository.save(empresa));
    }

    @Override
    public void excluir(Long id) {
        empresaRepository.delete(obter(id));
    }

    private Empresa obter(Long id) {
        return empresaRepository.findById(id).orElseThrow(() -> new NotFoundException("Empresa não encontrada"));
    }

    private void aplicar(Empresa empresa, EmpresaRequest request) {
        empresa.setRazaoSocial(request.razaoSocial());
        empresa.setNomeFantasia(request.nomeFantasia());
        empresa.setEndereco(toEndereco(request.endereco()));
        empresa.clearTelefones();
        if (request.telefones() != null) {
            request.telefones().forEach(item -> {
                Telefone telefone = new Telefone();
                telefone.setDdd(item.ddd());
                telefone.setNumero(item.numero());
                empresa.addTelefone(telefone);
            });
        }
    }

    private Endereco toEndereco(EmpresaDto.EnderecoRequest request) {
        if (request == null) {
            return null;
        }
        Endereco endereco = new Endereco();
        endereco.setEstado(request.estado());
        endereco.setCidade(request.cidade());
        endereco.setBairro(request.bairro());
        endereco.setRua(request.rua());
        endereco.setNumero(request.numero());
        endereco.setCodigoPostal(request.codigoPostal());
        endereco.setInformacoesAdicionais(request.informacoesAdicionais());
        return endereco;
    }

    private EmpresaResponse toResponse(Empresa empresa) {
        return new EmpresaResponse(
            empresa.getId(),
            empresa.getRazaoSocial(),
            empresa.getNomeFantasia(),
            empresa.getCadastro(),
            empresa.getEndereco() == null ? null : new EmpresaDto.EnderecoResponse(
                empresa.getEndereco().getId(),
                empresa.getEndereco().getEstado(),
                empresa.getEndereco().getCidade(),
                empresa.getEndereco().getBairro(),
                empresa.getEndereco().getRua(),
                empresa.getEndereco().getNumero(),
                empresa.getEndereco().getCodigoPostal(),
                empresa.getEndereco().getInformacoesAdicionais()
            ),
            empresa.getTelefones().stream()
                .map(item -> new EmpresaDto.TelefoneResponse(item.getId(), item.getDdd(), item.getNumero()))
                .toList()
        );
    }
}