package com.ontimeos.ms.dto;

import com.ontimeos.ms.enumerator.PrioridadeOS;
import com.ontimeos.ms.enumerator.StatusOS;

import java.time.LocalDateTime;

/**
 * DTO para requisições de criação e atualização de ordens de serviço.
 * Contém todos os campos necessários para cadastrar ou modificar uma ordem de serviço.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */
public record OrdemServicoRequestDTO(
    EntidadeIdDTO cliente,
    EntidadeIdDTO equipamento,
    EntidadeIdDTO tecnicoAtribuido,
    String problemaRelatado,
    LocalDateTime dataAgendamento,
    PrioridadeOS prioridade,
    StatusOS status,
    String analiseFalha,
    String solucaoAplicada
) {}