package com.automanager.usuarios.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import com.automanager.usuarios.entity.PerfilUsuario;
import com.automanager.usuarios.entity.TipoDocumento;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public final class UsuarioDto {

    private UsuarioDto() {
    }

    public record EnderecoRequest(
        @NotBlank String estado,
        @NotBlank String cidade,
        @NotBlank String bairro,
        @NotBlank String rua,
        @NotBlank String numero,
        @NotBlank String codigoPostal,
        String informacoesAdicionais
    ) {
    }

    public record EnderecoResponse(
        Long id,
        String estado,
        String cidade,
        String bairro,
        String rua,
        String numero,
        String codigoPostal,
        String informacoesAdicionais
    ) {
    }

    public record TelefoneRequest(
        @NotBlank String ddd,
        @NotBlank String numero
    ) {
    }

    public record TelefoneResponse(
        Long id,
        String ddd,
        String numero
    ) {
    }

    public record DocumentoRequest(
        @NotNull TipoDocumento tipo,
        @NotNull LocalDate dataEmissao,
        @NotBlank String numero
    ) {
    }

    public record DocumentoResponse(
        Long id,
        TipoDocumento tipo,
        LocalDate dataEmissao,
        String numero
    ) {
    }

    public record EmailRequest(
        @NotBlank @Email String endereco
    ) {
    }

    public record EmailResponse(
        Long id,
        String endereco
    ) {
    }

    public record CredencialSenhaRequest(
        @NotBlank String nomeUsuario,
        @NotBlank String senha,
        boolean inativo
    ) {
    }

    public record CredencialCodigoBarraRequest(
        @NotNull Long codigo,
        boolean inativo
    ) {
    }

    public record CredencialResponse(
        Long id,
        String tipo,
        String nomeUsuario,
        Long codigo,
        LocalDateTime criacao,
        LocalDateTime ultimoAcesso,
        boolean inativo
    ) {
    }

    public record UsuarioRequest(
        @NotBlank String nome,
        String nomeSocial,
        Long empresaId,
        @NotEmpty Set<PerfilUsuario> perfis,
        @Valid EnderecoRequest endereco,
        @Valid List<TelefoneRequest> telefones,
        @Valid List<DocumentoRequest> documentos,
        @Valid List<EmailRequest> emails,
        @Valid List<CredencialSenhaRequest> credenciaisUsuarioSenha,
        @Valid List<CredencialCodigoBarraRequest> credenciaisCodigoBarra
    ) {
    }

    public record UsuarioResponse(
        Long id,
        String nome,
        String nomeSocial,
        Long empresaId,
        Set<PerfilUsuario> perfis,
        EnderecoResponse endereco,
        List<TelefoneResponse> telefones,
        List<DocumentoResponse> documentos,
        List<EmailResponse> emails,
        List<CredencialResponse> credenciais
    ) {
    }

    public record AuthUserResponse(
        Long userId,
        Long empresaId,
        String nome,
        Set<PerfilUsuario> perfis,
        String nomeUsuario,
        String senhaHash,
        Long codigoBarra,
        boolean inativo
    ) {
    }
}