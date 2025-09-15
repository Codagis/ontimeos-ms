package com.ontimeos.ms.dto;

import com.ontimeos.ms.model.RegistroTempo;
import java.time.LocalDateTime;

/**
 * DTO para respostas de registros de tempo.
 * Contém todos os dados de um registro de tempo para retorno nas APIs.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */
public record RegistroTempoResponseDTO(
    Long id,
    Long ordemServicoId,
    Long tecnicoId,
    String nomeTecnico,
    LocalDateTime horaInicio,
    LocalDateTime horaTermino,
    Double horasTrabalhadas,
    String tempoFormatado
) {
    
    public static RegistroTempoResponseDTO fromEntity(RegistroTempo registroTempo) {
        return new RegistroTempoResponseDTO(
            registroTempo.getId(),
            registroTempo.getOrdemServico().getId(),
            registroTempo.getTecnico().getId(),
            registroTempo.getTecnico().getNome(),
            registroTempo.getHoraInicio(),
            registroTempo.getHoraTermino(),
            registroTempo.getHorasTrabalhadas(),
            null // tempoFormatado não está na entidade
        );
    }
}