package com.ontimeos.ms.dto;

import java.time.LocalDateTime;

/**
 * DTO para respostas de permissões.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */

public record PermissaoResponseDTO(
    Long id,
    String nome,
    String descricao,
    String chave,
    String categoria,
    Boolean ativo,
    Long empresaId,
    String empresaNome,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}
