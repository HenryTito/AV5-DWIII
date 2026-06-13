package com.automanager.usuarios.service;

import java.util.List;

import com.automanager.usuarios.dto.UsuarioDto.AuthUserResponse;
import com.automanager.usuarios.dto.UsuarioDto.UsuarioRequest;
import com.automanager.usuarios.dto.UsuarioDto.UsuarioResponse;
import com.automanager.usuarios.entity.PerfilUsuario;

public interface UsuarioService {

    UsuarioResponse criar(UsuarioRequest request);

    List<UsuarioResponse> listar(Long empresaId, PerfilUsuario perfil);

    UsuarioResponse buscarPorId(Long id);

    UsuarioResponse atualizar(Long id, UsuarioRequest request);

    void excluir(Long id);

    List<UsuarioResponse> listarClientesPorEmpresa(Long empresaId);

    List<UsuarioResponse> listarFuncionariosPorEmpresa(Long empresaId);

    AuthUserResponse buscarParaAutenticacaoPorNomeUsuario(String nomeUsuario);

    AuthUserResponse buscarParaAutenticacaoPorCodigoBarra(Long codigoBarra);
}