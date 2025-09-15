package com.ontimeos.ms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO para requisições de criação e atualização de permissões.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */

public record PermissaoRequestDTO(
    @NotBlank(message = "Nome é obrigatório")
    @Size(max = 100, message = "Nome deve ter no máximo 100 caracteres")
    String nome,
    
    @NotBlank(message = "Descrição é obrigatória")
    @Size(max = 255, message = "Descrição deve ter no máximo 255 caracteres")
    String descricao,
    
    @NotBlank(message = "Chave é obrigatória")
    @Size(max = 50, message = "Chave deve ter no máximo 50 caracteres")
    String chave,
    
    @Size(max = 100, message = "Categoria deve ter no máximo 100 caracteres")
    String categoria,
    
    Boolean ativo
) {
    public PermissaoRequestDTO {
        if (ativo == null) {
            ativo = true;
        }
    }
}
