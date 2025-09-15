package com.ontimeos.ms.dto;

/**
 * DTO simplificado para perfis (usado em listagens e seleções).
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */

public record PerfilSimplificadoDTO(
    Long id,
    String nome,
    String descricao,
    Boolean ativo
) {}
