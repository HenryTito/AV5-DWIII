package com.automanager.auth.dto;

import java.time.Instant;
import java.util.Set;

public final class AuthDtos {

    private AuthDtos() {
    }

    public record LoginRequest(String nomeUsuario, String senha, Long codigoBarra) {
    }

    public record RefreshRequest(String token) {
    }

    public record TokenResponse(String accessToken, String tokenType, Instant expiresAt) {
    }

    public record TokenValidationResponse(boolean valid, Long userId, Long empresaId, Set<String> roles, Instant expiresAt) {
    }

    public record AuthUserResponse(Long userId,
                                   Long empresaId,
                                   String nome,
                                   Set<String> perfis,
                                   String nomeUsuario,
                                   String senhaHash,
                                   Long codigoBarra,
                                   boolean inativo) {
    }
}