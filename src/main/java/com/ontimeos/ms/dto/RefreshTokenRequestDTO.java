package com.ontimeos.ms.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * DTO para requisições de refresh token.
 * Contém o refresh token necessário para renovar o access token.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */
@Schema(description = "Dados para renovação de token")
public record RefreshTokenRequestDTO(
    @Schema(description = "Refresh token para renovação", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...", required = true)
    String refreshToken
) {}
