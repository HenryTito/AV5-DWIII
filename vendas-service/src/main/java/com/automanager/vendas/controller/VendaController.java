package com.automanager.vendas.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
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

import com.automanager.vendas.dto.VendaDto.VendaRequest;
import com.automanager.vendas.dto.VendaDto.VendaResponse;
import com.automanager.vendas.service.VendaService;

import jakarta.validation.Valid;

@RestController
@RequestMapping
public class VendaController {

    private final VendaService vendaService;

    public VendaController(VendaService vendaService) {
        this.vendaService = vendaService;
    }

    @PostMapping("/vendas")
    @ResponseStatus(HttpStatus.CREATED)
    public VendaResponse criar(@Valid @RequestBody VendaRequest request) {
        return vendaService.criar(request);
    }

    @GetMapping("/vendas")
    public List<VendaResponse> listar(@RequestParam(required = false) Long empresaId,
                                      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
                                      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        return vendaService.listar(empresaId, inicio, fim);
    }

    @GetMapping("/vendas/{id}")
    public VendaResponse buscarPorId(@PathVariable Long id) {
        return vendaService.buscarPorId(id);
    }

    @PutMapping("/vendas/{id}")
    public VendaResponse atualizar(@PathVariable Long id, @Valid @RequestBody VendaRequest request) {
        return vendaService.atualizar(id, request);
    }

    @DeleteMapping("/vendas/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        vendaService.excluir(id);
    }

    @GetMapping("/empresas/{empresaId}/vendas")
    public List<VendaResponse> listarPorEmpresa(@PathVariable Long empresaId,
                                                @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
                                                @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        return vendaService.listar(empresaId, inicio, fim);
    }
}