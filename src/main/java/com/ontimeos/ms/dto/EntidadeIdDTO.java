package com.ontimeos.ms.dto;

/**
 * DTO utilitário para referenciar entidades por ID.
 * Usado para relacionamentos simples que precisam apenas do identificador.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */
public record EntidadeIdDTO(
    Long id
) {}