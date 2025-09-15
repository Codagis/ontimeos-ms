package com.ontimeos.ms.dto;

import java.time.Instant;

/**
 * DTO para respostas de erros do exception handler.
 * Contém todos os dados principais para informar detalhes do erro.
 *
 * @author Sistema OntimeOS
 * @version 1.0
 */
public record ErrorResponse(
    Instant timestamp,
    Integer status,
    String error,
    String message
) {} 