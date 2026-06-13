package com.automanager.usuarios.controller;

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

import com.automanager.usuarios.dto.UsuarioDto.UsuarioRequest;
import com.automanager.usuarios.dto.UsuarioDto.UsuarioResponse;
import com.automanager.usuarios.entity.PerfilUsuario;
import com.automanager.usuarios.service.UsuarioService;

import jakarta.validation.Valid;

@RestController
@RequestMapping
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @PostMapping("/usuarios")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse criar(@Valid @RequestBody UsuarioRequest request) {
        return usuarioService.criar(request);
    }

    @GetMapping("/usuarios")
    public List<UsuarioResponse> listar(@RequestParam(required = false) Long empresaId,
                                        @RequestParam(required = false) PerfilUsuario perfil) {
        return usuarioService.listar(empresaId, perfil);
    }

    @GetMapping("/usuarios/{id}")
    public UsuarioResponse buscarPorId(@PathVariable Long id) {
        return usuarioService.buscarPorId(id);
    }

    @PutMapping("/usuarios/{id}")
    public UsuarioResponse atualizar(@PathVariable Long id, @Valid @RequestBody UsuarioRequest request) {
        return usuarioService.atualizar(id, request);
    }

    @DeleteMapping("/usuarios/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        usuarioService.excluir(id);
    }

    @GetMapping("/empresas/{empresaId}/clientes")
    public List<UsuarioResponse> listarClientes(@PathVariable Long empresaId) {
        return usuarioService.listarClientesPorEmpresa(empresaId);
    }

    @GetMapping("/empresas/{empresaId}/funcionarios")
    public List<UsuarioResponse> listarFuncionarios(@PathVariable Long empresaId) {
        return usuarioService.listarFuncionariosPorEmpresa(empresaId);
    }
}