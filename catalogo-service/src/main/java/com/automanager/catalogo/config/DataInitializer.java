package com.automanager.catalogo.config;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.automanager.catalogo.dto.CatalogoDto.MercadoriaRequest;
import com.automanager.catalogo.dto.CatalogoDto.ServicoRequest;
import com.automanager.catalogo.repository.MercadoriaRepository;
import com.automanager.catalogo.service.CatalogoService;

@Configuration
public class DataInitializer {
    @Bean
    CommandLineRunner seedCatalogo(MercadoriaRepository mercadoriaRepository, CatalogoService catalogoService) {
        return args -> {
            if (mercadoriaRepository.count() > 0) {
                return;
            }
            catalogoService.criarMercadoria(new MercadoriaRequest(1L, LocalDate.now().plusMonths(6), LocalDate.now().minusMonths(1), "Filtro de oleo", BigDecimal.valueOf(39.90), 25, "Peça de reposição"));
            catalogoService.criarMercadoria(new MercadoriaRequest(1L, LocalDate.now().plusMonths(12), LocalDate.now().minusMonths(2), "Pastilha de freio", BigDecimal.valueOf(149.90), 12, "Item de segurança"));
            catalogoService.criarServico(new ServicoRequest(1L, "Troca de oleo", BigDecimal.valueOf(120.00), "Serviço de manutenção preventiva"));
            catalogoService.criarServico(new ServicoRequest(1L, "Alinhamento", BigDecimal.valueOf(89.90), "Alinhamento completo"));
        };
    }
}