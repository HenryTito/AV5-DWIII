package com.automanager.catalogo.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public final class CatalogoDto {

    private CatalogoDto() {
    }

    public record MercadoriaRequest(
        @NotNull Long empresaId,
        @NotNull LocalDate validade,
        @NotNull LocalDate fabricacao,
        @NotBlank String nome,
        @NotNull BigDecimal valor,
        @PositiveOrZero long quantidade,
        String descricao
    ) {
    }

    public record MercadoriaResponse(
        Long id,
        Long versao,
        Long empresaId,
        LocalDate validade,
        LocalDate fabricacao,
        LocalDateTime cadastro,
        String nome,
        BigDecimal valor,
        long quantidade,
        String descricao,
        boolean disponivel
    ) {
    }

    public record ServicoRequest(
        @NotNull Long empresaId,
        @NotBlank String nome,
        @NotNull BigDecimal valor,
        String descricao
    ) {
    }

    public record ServicoResponse(
        Long id,
        Long empresaId,
        String nome,
        BigDecimal valor,
        String descricao,
        LocalDateTime cadastro
    ) {
    }
}