package com.automanager.auth.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import com.automanager.auth.dto.AuthDtos.AuthUserResponse;

@Component
public class UsuarioAuthClient {

    private final RestClient restClient;
    private final String baseUrl;

    public UsuarioAuthClient(RestClient restClient,
                             @Value("${integrations.usuarios-service.base-url}") String baseUrl) {
        this.restClient = restClient;
        this.baseUrl = baseUrl;
    }

    public AuthUserResponse buscarPorNomeUsuario(String nomeUsuario) {
        return restClient.get()
            .uri(baseUrl + "/internal/auth/usuarios/username/{nomeUsuario}", nomeUsuario)
            .retrieve()
            .body(AuthUserResponse.class);
    }

    public AuthUserResponse buscarPorCodigoBarra(Long codigoBarra) {
        return restClient.get()
            .uri(baseUrl + "/internal/auth/usuarios/barcode/{codigoBarra}", codigoBarra)
            .retrieve()
            .body(AuthUserResponse.class);
    }
}