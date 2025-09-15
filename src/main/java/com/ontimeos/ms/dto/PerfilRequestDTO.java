package com.ontimeos.ms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * DTO para requisições de criação e atualização de perfis.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */

public record PerfilRequestDTO(
    @NotBlank(message = "Nome é obrigatório")
    @Size(max = 100, message = "Nome deve ter no máximo 100 caracteres")
    String nome,
    
    @Size(max = 255, message = "Descrição deve ter no máximo 255 caracteres")
    String descricao,
    
    Boolean ativo,
    
    List<Long> permissaoIds
) {
    public PerfilRequestDTO {
        if (ativo == null) {
            ativo = true;
        }
        if (permissaoIds == null) {
            permissaoIds = List.of();
        }
    }
}
