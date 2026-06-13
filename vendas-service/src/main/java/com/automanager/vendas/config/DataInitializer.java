package com.automanager.vendas.config;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.automanager.vendas.dto.VendaDto.ItemServicoRequest;
import com.automanager.vendas.dto.VendaDto.ItemVendaRequest;
import com.automanager.vendas.dto.VendaDto.VendaRequest;
import com.automanager.vendas.repository.VendaRepository;
import com.automanager.vendas.service.VendaService;

@Configuration
public class DataInitializer {
    @Bean
    CommandLineRunner seedVendas(VendaRepository vendaRepository, VendaService vendaService) {
        return args -> {
            if (vendaRepository.count() > 0) {
                return;
            }
            vendaService.criar(new VendaRequest(
                "VEN-2026-0001",
                null,
                4L,
                "Cliente",
                3L,
                "Vendedor",
                1L,
                "ABC1D23",
                1L,
                List.of(new ItemVendaRequest(1L, "Filtro de oleo", BigDecimal.valueOf(39.90), 2)),
                List.of(new ItemServicoRequest(1L, "Troca de oleo", BigDecimal.valueOf(120.00)))
            ));
        };
    }
}