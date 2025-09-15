package com.ontimeos.ms.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * DTO para requisições de login de usuários.
 * Contém as credenciais necessárias para autenticação no sistema.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */
@Schema(description = "Dados de login do usuário")
public record LoginRequestDTO(
    @Schema(description = "Nome de usuário", example = "joao", required = true)
    String username,
    
    @Schema(description = "Senha do usuário", example = "minhasenha123", required = true)
    String password
) {}

