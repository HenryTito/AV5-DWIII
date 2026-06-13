package com.automanager.veiculos.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.automanager.veiculos.dto.VeiculoDto.VeiculoRequest;
import com.automanager.veiculos.dto.VeiculoDto.VeiculoResponse;
import com.automanager.veiculos.service.VeiculoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping
public class VeiculoController {

    private final VeiculoService veiculoService;

    public VeiculoController(VeiculoService veiculoService) {
        this.veiculoService = veiculoService;
    }

    @PostMapping("/veiculos")
    @ResponseStatus(HttpStatus.CREATED)
    public VeiculoResponse criar(@Valid @RequestBody VeiculoRequest request) {
        return veiculoService.criar(request);
    }

    @GetMapping("/veiculos")
    public List<VeiculoResponse> listar(@RequestParam(required = false) Long empresaId) {
        return veiculoService.listar(empresaId);
    }

    @GetMapping("/veiculos/{id}")
    public VeiculoResponse buscarPorId(@PathVariable Long id) {
        return veiculoService.buscarPorId(id);
    }

    @PutMapping("/veiculos/{id}")
    public VeiculoResponse atualizar(@PathVariable Long id, @Valid @RequestBody VeiculoRequest request) {
        return veiculoService.atualizar(id, request);
    }

    @DeleteMapping("/veiculos/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        veiculoService.excluir(id);
    }

    @GetMapping("/empresas/{empresaId}/veiculos")
    public List<VeiculoResponse> listarPorEmpresa(@PathVariable Long empresaId) {
        return veiculoService.listar(empresaId);
    }
}