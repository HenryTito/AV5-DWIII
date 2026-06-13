package com.automanager.veiculos.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.automanager.veiculos.dto.VeiculoDto.VeiculoRequest;
import com.automanager.veiculos.entity.TipoVeiculo;
import com.automanager.veiculos.repository.VeiculoRepository;
import com.automanager.veiculos.service.VeiculoService;

@Configuration
public class DataInitializer {
    @Bean
    CommandLineRunner seedVeiculos(VeiculoRepository veiculoRepository, VeiculoService veiculoService) {
        return args -> {
            if (veiculoRepository.count() > 0) {
                return;
            }
            veiculoService.criar(new VeiculoRequest(TipoVeiculo.HATCH, "Onix", "ABC1D23", 4L, 1L));
            veiculoService.criar(new VeiculoRequest(TipoVeiculo.SUV, "Tiguan", "XYZ9K87", 4L, 1L));
        };
    }
}