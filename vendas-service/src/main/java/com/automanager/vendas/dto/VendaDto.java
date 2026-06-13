package com.automanager.vendas.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.automanager.vendas.entity.StatusVenda;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public final class VendaDto {

    private VendaDto() {
    }

    public record ItemVendaRequest(
        Long mercadoriaId,
        @NotBlank String mercadoriaNomeSnapshot,
        @NotNull BigDecimal valorUnitarioSnapshot,
        @PositiveOrZero long quantidade
    ) {
    }

    public record ItemServicoRequest(
        Long servicoId,
        @NotBlank String servicoNomeSnapshot,
        @NotNull BigDecimal valorSnapshot
    ) {
    }

    public record VendaRequest(
        @NotBlank String identificacao,
        StatusVenda status,
        Long clienteId,
        String clienteNomeSnapshot,
        Long funcionarioId,
        String funcionarioNomeSnapshot,
        Long veiculoId,
        String veiculoPlacaSnapshot,
        @NotNull Long empresaId,
        @Valid List<ItemVendaRequest> itens,
        @Valid List<ItemServicoRequest> servicos
    ) {
    }

    public record ItemVendaResponse(
        Long id,
        Long mercadoriaId,
        String mercadoriaNomeSnapshot,
        BigDecimal valorUnitarioSnapshot,
        long quantidade,
        BigDecimal subtotal
    ) {
    }

    public record ItemServicoResponse(
        Long id,
        Long servicoId,
        String servicoNomeSnapshot,
        BigDecimal valorSnapshot,
        BigDecimal subtotal
    ) {
    }

    public record VendaResponse(
        Long id,
        LocalDateTime cadastro,
        String identificacao,
        StatusVenda status,
        Long clienteId,
        String clienteNomeSnapshot,
        Long funcionarioId,
        String funcionarioNomeSnapshot,
        Long veiculoId,
        String veiculoPlacaSnapshot,
        Long empresaId,
        List<ItemVendaResponse> itens,
        List<ItemServicoResponse> servicos,
        BigDecimal valorTotal
    ) {
    }
}