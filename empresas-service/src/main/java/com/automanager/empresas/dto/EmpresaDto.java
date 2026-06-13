package com.automanager.empresas.dto;

import java.time.LocalDateTime;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

public final class EmpresaDto {

    private EmpresaDto() {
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

    public record TelefoneResponse(Long id, String ddd, String numero) {
    }

    public record EmpresaRequest(
        @NotBlank String razaoSocial,
        String nomeFantasia,
        @Valid EnderecoRequest endereco,
        @Valid List<TelefoneRequest> telefones
    ) {
    }

    public record EmpresaResponse(
        Long id,
        String razaoSocial,
        String nomeFantasia,
        LocalDateTime cadastro,
        EnderecoResponse endereco,
        List<TelefoneResponse> telefones
    ) {
    }
}