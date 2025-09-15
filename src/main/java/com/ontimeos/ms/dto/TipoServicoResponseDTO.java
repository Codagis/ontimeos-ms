package com.ontimeos.ms.dto;

/**
 * DTO para respostas de tipos de serviço.
 * Contém todos os dados de um tipo de serviço para retorno nas APIs.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */
public record TipoServicoResponseDTO(
    Long id,
    String descricao,
    String categoria,
    Double tempoMedioHoras,
    Double valorBase,
    Boolean ativo,
    String observacoes
) {}