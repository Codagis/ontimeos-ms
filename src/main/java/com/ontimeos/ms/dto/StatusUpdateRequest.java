package com.ontimeos.ms.dto;

import com.ontimeos.ms.enumerator.StatusOS;

/**
 * DTO para requisições de atualização de status.
 * Contém o campo necessário para alterar o status de uma entidade.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */
public record StatusUpdateRequest(
    StatusOS status
) {} 