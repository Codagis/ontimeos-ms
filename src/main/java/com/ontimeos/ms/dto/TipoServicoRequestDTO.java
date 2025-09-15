package com.ontimeos.ms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/**
 * DTO para requisições de criação e atualização de tipos de serviço.
 * Contém todos os campos necessários para cadastrar ou modificar um tipo de serviço.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */
public record TipoServicoRequestDTO(
    @NotBlank(message = "Descrição é obrigatória")
    @Size(max = 200, message = "Descrição deve ter no máximo 200 caracteres")
    String descricao,
    
    @Size(max = 100, message = "Categoria deve ter no máximo 100 caracteres")
    String categoria,
    
    @PositiveOrZero(message = "Tempo médio deve ser positivo ou zero")
    Double tempoMedioHoras,
    
    @PositiveOrZero(message = "Valor base deve ser positivo ou zero")
    Double valorBase,
    
    Boolean ativo,
    
    String observacoes
) {}