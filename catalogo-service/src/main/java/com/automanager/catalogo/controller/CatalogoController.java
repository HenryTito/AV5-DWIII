package com.automanager.catalogo.controller;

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

import com.automanager.catalogo.dto.CatalogoDto.MercadoriaRequest;
import com.automanager.catalogo.dto.CatalogoDto.MercadoriaResponse;
import com.automanager.catalogo.dto.CatalogoDto.ServicoRequest;
import com.automanager.catalogo.dto.CatalogoDto.ServicoResponse;
import com.automanager.catalogo.service.CatalogoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping
public class CatalogoController {

    private final CatalogoService catalogoService;

    public CatalogoController(CatalogoService catalogoService) {
        this.catalogoService = catalogoService;
    }

    @PostMapping("/mercadorias")
    @ResponseStatus(HttpStatus.CREATED)
    public MercadoriaResponse criarMercadoria(@Valid @RequestBody MercadoriaRequest request) {
        return catalogoService.criarMercadoria(request);
    }

    @GetMapping("/mercadorias")
    public List<MercadoriaResponse> listarMercadorias(@RequestParam(required = false) Long empresaId) {
        return catalogoService.listarMercadorias(empresaId);
    }

    @GetMapping("/mercadorias/{id}")
    public MercadoriaResponse buscarMercadoria(@PathVariable Long id) {
        return catalogoService.buscarMercadoria(id);
    }

    @PutMapping("/mercadorias/{id}")
    public MercadoriaResponse atualizarMercadoria(@PathVariable Long id, @Valid @RequestBody MercadoriaRequest request) {
        return catalogoService.atualizarMercadoria(id, request);
    }

    @DeleteMapping("/mercadorias/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluirMercadoria(@PathVariable Long id) {
        catalogoService.excluirMercadoria(id);
    }

    @GetMapping("/empresas/{empresaId}/mercadorias")
    public List<MercadoriaResponse> listarMercadoriasPorEmpresa(@PathVariable Long empresaId) {
        return catalogoService.listarMercadorias(empresaId);
    }

    @PostMapping("/servicos")
    @ResponseStatus(HttpStatus.CREATED)
    public ServicoResponse criarServico(@Valid @RequestBody ServicoRequest request) {
        return catalogoService.criarServico(request);
    }

    @GetMapping("/servicos")
    public List<ServicoResponse> listarServicos(@RequestParam(required = false) Long empresaId) {
        return catalogoService.listarServicos(empresaId);
    }

    @GetMapping("/servicos/{id}")
    public ServicoResponse buscarServico(@PathVariable Long id) {
        return catalogoService.buscarServico(id);
    }

    @PutMapping("/servicos/{id}")
    public ServicoResponse atualizarServico(@PathVariable Long id, @Valid @RequestBody ServicoRequest request) {
        return catalogoService.atualizarServico(id, request);
    }

    @DeleteMapping("/servicos/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluirServico(@PathVariable Long id) {
        catalogoService.excluirServico(id);
    }

    @GetMapping("/empresas/{empresaId}/servicos")
    public List<ServicoResponse> listarServicosPorEmpresa(@PathVariable Long empresaId) {
        return catalogoService.listarServicos(empresaId);
    }
}