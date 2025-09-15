package com.ontimeos.ms.dto;

/**
 * DTO para respostas de peças e materiais.
 * Contém todos os dados de uma peça ou material para retorno nas APIs.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */
public record PecaMaterialResponseDTO(
    Long id,
    String codigo,
    String descricao,
    Double preco,
    Integer estoque
) {}