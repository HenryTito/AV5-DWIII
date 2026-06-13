package com.automanager.usuarios.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.automanager.usuarios.dto.UsuarioDto.AuthUserResponse;
import com.automanager.usuarios.service.UsuarioService;

@RestController
@RequestMapping("/internal/auth/usuarios")
public class InternalAuthController {

    private final UsuarioService usuarioService;

    public InternalAuthController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/username/{nomeUsuario}")
    public AuthUserResponse buscarPorNomeUsuario(@PathVariable String nomeUsuario) {
        return usuarioService.buscarParaAutenticacaoPorNomeUsuario(nomeUsuario);
    }

    @GetMapping("/barcode/{codigoBarra}")
    public AuthUserResponse buscarPorCodigoBarra(@PathVariable Long codigoBarra) {
        return usuarioService.buscarParaAutenticacaoPorCodigoBarra(codigoBarra);
    }
}