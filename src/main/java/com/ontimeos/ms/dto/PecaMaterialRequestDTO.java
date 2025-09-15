package com.ontimeos.ms.dto;

/**
 * DTO para requisições de criação e atualização de peças e materiais.
 * Contém todos os campos necessários para cadastrar ou modificar peças e materiais.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */
public record PecaMaterialRequestDTO(
    String codigo,
    String descricao,
    Double preco,
    Integer estoque
) {}