package com.automanager.usuarios.config;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.automanager.usuarios.dto.UsuarioDto.CredencialCodigoBarraRequest;
import com.automanager.usuarios.dto.UsuarioDto.CredencialSenhaRequest;
import com.automanager.usuarios.dto.UsuarioDto.DocumentoRequest;
import com.automanager.usuarios.dto.UsuarioDto.EmailRequest;
import com.automanager.usuarios.dto.UsuarioDto.EnderecoRequest;
import com.automanager.usuarios.dto.UsuarioDto.TelefoneRequest;
import com.automanager.usuarios.dto.UsuarioDto.UsuarioRequest;
import com.automanager.usuarios.entity.PerfilUsuario;
import com.automanager.usuarios.entity.TipoDocumento;
import com.automanager.usuarios.repository.UsuarioRepository;
import com.automanager.usuarios.service.UsuarioService;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedUsuarios(UsuarioRepository usuarioRepository, UsuarioService usuarioService) {
        return args -> {
            if (usuarioRepository.count() > 0) {
                return;
            }

            usuarioService.criar(criarUsuario(
                "Administrador",
                "Admin AutoManager",
                1L,
                Set.of(PerfilUsuario.ROLE_ADMIN),
                "admin@automanager.local",
                "admin",
                "123456",
                100001L,
                TipoDocumento.CPF,
                "11111111111"
            ));

            usuarioService.criar(criarUsuario(
                "Gerente",
                "Gerente Loja Central",
                1L,
                Set.of(PerfilUsuario.ROLE_GERENTE),
                "gerente@automanager.local",
                "gerente",
                "123456",
                100002L,
                TipoDocumento.CPF,
                "22222222222"
            ));

            usuarioService.criar(criarUsuario(
                "Vendedor",
                "Vendedor Loja Central",
                1L,
                Set.of(PerfilUsuario.ROLE_VENDEDOR),
                "vendedor@automanager.local",
                "vendedor",
                "123456",
                100003L,
                TipoDocumento.CPF,
                "33333333333"
            ));

            usuarioService.criar(criarUsuario(
                "Cliente",
                "Cliente Premium",
                1L,
                Set.of(PerfilUsuario.ROLE_CLIENTE),
                "cliente@automanager.local",
                "cliente",
                "123456",
                100004L,
                TipoDocumento.CPF,
                "44444444444"
            ));
        };
    }

    private UsuarioRequest criarUsuario(String nome,
                                        String nomeSocial,
                                        Long empresaId,
                                        Set<PerfilUsuario> perfis,
                                        String email,
                                        String nomeUsuario,
                                        String senha,
                                        Long codigoBarra,
                                        TipoDocumento tipoDocumento,
                                        String numeroDocumento) {
        return new UsuarioRequest(
            nome,
            nomeSocial,
            empresaId,
            perfis,
            new EnderecoRequest("SP", "Sao Paulo", "Centro", "Rua Principal", "100", "01000000", "Seed acadêmico"),
            List.of(new TelefoneRequest("12", "999999999")),
            List.of(new DocumentoRequest(tipoDocumento, LocalDate.of(2024, 1, 1), numeroDocumento)),
            List.of(new EmailRequest(email)),
            List.of(new CredencialSenhaRequest(nomeUsuario, senha, false)),
            List.of(new CredencialCodigoBarraRequest(codigoBarra, false))
        );
    }
}