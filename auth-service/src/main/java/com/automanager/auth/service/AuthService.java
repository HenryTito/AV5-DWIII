package com.automanager.auth.service;

import java.time.Instant;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.automanager.auth.dto.AuthDtos.AuthUserResponse;
import com.automanager.auth.dto.AuthDtos.LoginRequest;
import com.automanager.auth.dto.AuthDtos.RefreshRequest;
import com.automanager.auth.dto.AuthDtos.TokenResponse;
import com.automanager.auth.dto.AuthDtos.TokenValidationResponse;
import com.automanager.auth.security.JwtService;

import io.jsonwebtoken.Claims;

@Service
public class AuthService {

    private final UsuarioAuthClient usuarioAuthClient;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UsuarioAuthClient usuarioAuthClient,
                       JwtService jwtService,
                       PasswordEncoder passwordEncoder) {
        this.usuarioAuthClient = usuarioAuthClient;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
    }

    public TokenResponse login(LoginRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Requisição de login é obrigatória");
        }
        AuthUserResponse user = autenticar(request);
        String subject = request.nomeUsuario() != null && !request.nomeUsuario().isBlank()
            ? request.nomeUsuario()
            : "CB:" + request.codigoBarra();
        String token = jwtService.generateToken(user.userId(), user.empresaId(), user.perfis(), subject);
        return new TokenResponse(token, "Bearer", jwtService.expiration(token));
    }

    public TokenValidationResponse validate(String token) {
        Claims claims = jwtService.parse(stripBearer(token));
        return new TokenValidationResponse(
            true,
            claims.get("userId", Long.class),
            claims.get("empresaId", Long.class),
            jwtService.roles(claims),
            claims.getExpiration().toInstant()
        );
    }

    public TokenResponse refresh(RefreshRequest request) {
        TokenValidationResponse validation = validate(request.token());
        String newToken = jwtService.generateToken(
            validation.userId(),
            validation.empresaId(),
            validation.roles(),
            String.valueOf(validation.userId())
        );
        return new TokenResponse(newToken, "Bearer", Instant.ofEpochMilli(jwtService.parse(newToken).getExpiration().getTime()));
    }

    private AuthUserResponse autenticar(LoginRequest request) {
        if (request.nomeUsuario() != null && !request.nomeUsuario().isBlank()) {
            if (request.senha() == null || request.senha().isBlank()) {
                throw new IllegalArgumentException("Senha é obrigatória para login por nome de usuário");
            }
            AuthUserResponse user = usuarioAuthClient.buscarPorNomeUsuario(request.nomeUsuario());
            validarUsuarioAtivo(user);
            if (!passwordEncoder.matches(request.senha(), user.senhaHash())) {
                throw new SecurityException("Credenciais inválidas");
            }
            return user;
        }
        if (request.codigoBarra() != null) {
            AuthUserResponse user = usuarioAuthClient.buscarPorCodigoBarra(request.codigoBarra());
            validarUsuarioAtivo(user);
            return user;
        }
        throw new IllegalArgumentException("Informe nomeUsuario ou codigoBarra para autenticação");
    }

    private void validarUsuarioAtivo(AuthUserResponse user) {
        if (user == null || user.inativo()) {
            throw new SecurityException("Usuário ou credencial inativa");
        }
    }

    private String stripBearer(String token) {
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("Token é obrigatório");
        }
        return token.startsWith("Bearer ") ? token.substring(7) : token;
    }
}