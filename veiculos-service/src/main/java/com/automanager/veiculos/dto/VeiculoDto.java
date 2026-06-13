package com.automanager.veiculos.dto;

import com.automanager.veiculos.entity.TipoVeiculo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public final class VeiculoDto {

    private VeiculoDto() {
    }

    public record VeiculoRequest(
        @NotNull TipoVeiculo tipo,
        @NotBlank String modelo,
        @NotBlank String placa,
        @NotNull Long proprietarioId,
        @NotNull Long empresaId
    ) {
    }

    public record VeiculoResponse(
        Long id,
        TipoVeiculo tipo,
        String modelo,
        String placa,
        Long proprietarioId,
        Long empresaId
    ) {
    }
}