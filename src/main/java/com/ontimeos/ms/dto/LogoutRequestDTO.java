package com.ontimeos.ms.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * DTO para requisições de logout.
 * Contém o refresh token para invalidar durante o logout.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */
@Schema(description = "Dados para logout do usuário")
public record LogoutRequestDTO(
    @Schema(description = "Refresh token para invalidar", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...", required = true)
    String refreshToken
) {}
