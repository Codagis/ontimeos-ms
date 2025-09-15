package com.ontimeos.ms.dto;

import java.time.LocalDateTime;

/**
 * DTO para requisições de criação e atualização de registros de tempo.
 * Contém todos os campos necessários para cadastrar ou modificar um registro de tempo de trabalho.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */
public record RegistroTempoRequestDTO(
    Long ordemServicoId,
    Long tecnicoId,
    LocalDateTime horaInicio,
    LocalDateTime horaTermino
) {}