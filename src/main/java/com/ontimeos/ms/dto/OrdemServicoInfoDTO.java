package com.ontimeos.ms.dto;

/**
 * DTO para informações básicas de ordens de serviço.
 * Contém dados essenciais para identificação de ordens de serviço.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */
public record OrdemServicoInfoDTO(
    Long id,
    String numeroOS
) {} 