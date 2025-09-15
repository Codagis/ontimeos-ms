package com.ontimeos.ms.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO para respostas de perfis.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */

public record PerfilResponseDTO(
    Long id,
    String nome,
    String descricao,
    Boolean ativo,
    Long empresaId,
    String empresaNome,
    List<PermissaoResponseDTO> permissoes,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}
