package com.automanager.empresas.config;

import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.automanager.empresas.dto.EmpresaDto.EmpresaRequest;
import com.automanager.empresas.dto.EmpresaDto.EnderecoRequest;
import com.automanager.empresas.dto.EmpresaDto.TelefoneRequest;
import com.automanager.empresas.repository.EmpresaRepository;
import com.automanager.empresas.service.EmpresaService;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedEmpresas(EmpresaRepository empresaRepository, EmpresaService empresaService) {
        return args -> {
            if (empresaRepository.count() > 0) {
                return;
            }
            empresaService.criar(new EmpresaRequest(
                "AutoManager Centro Automotivo LTDA",
                "AutoManager Centro",
                new EnderecoRequest("SP", "Sao Paulo", "Centro", "Avenida das Oficinas", "100", "01000000", "Unidade matriz"),
                List.of(new TelefoneRequest("12", "40001234"))
            ));
            empresaService.criar(new EmpresaRequest(
                "AutoManager Filial Norte LTDA",
                "AutoManager Norte",
                new EnderecoRequest("SP", "Sao Paulo", "Santana", "Rua dos Motores", "450", "02000000", "Unidade filial"),
                List.of(new TelefoneRequest("12", "40005678"))
            ));
        };
    }
}