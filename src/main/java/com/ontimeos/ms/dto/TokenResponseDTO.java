package com.ontimeos.ms.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * DTO para respostas de tokens de autenticação.
 * Contém o access token e refresh token para autenticação segura.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */
@Schema(description = "Resposta com tokens de autenticação")
public record TokenResponseDTO(
    @Schema(description = "Access token JWT para autenticação", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
    String accessToken,
    
    @Schema(description = "Refresh token para renovação", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
    String refreshToken,
    
    @Schema(description = "Tipo do token", example = "Bearer")
    String tokenType,
    
    @Schema(description = "Tempo de expiração em segundos", example = "86400")
    Long expiresIn
) {}
