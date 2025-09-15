package com.ontimeos.ms.dto;

import com.ontimeos.ms.model.RegistroDeslocamento;
import java.time.LocalDate;

/**
 * DTO para respostas de registros de deslocamento.
 * Contém todos os dados de um registro de deslocamento para retorno nas APIs.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */
public record RegistroDeslocamentoResponseDTO(
    Long id,
    Long ordemServicoId,
    Long tecnicoId,
    String nomeTecnico,
    LocalDate data,
    String placaVeiculo,
    Double kmInicial,
    Double kmFinal,
    Double totalKm,
    String saidaDe,
    String chegadaEm
) {
    
    public static RegistroDeslocamentoResponseDTO fromEntity(RegistroDeslocamento registroDeslocamento) {
        return new RegistroDeslocamentoResponseDTO(
            registroDeslocamento.getId(),
            registroDeslocamento.getOrdemServico().getId(),
            registroDeslocamento.getTecnico().getId(),
            registroDeslocamento.getTecnico().getNome(),
            registroDeslocamento.getData(),
            registroDeslocamento.getPlacaVeiculo(),
            registroDeslocamento.getKmInicial(),
            registroDeslocamento.getKmFinal(),
            registroDeslocamento.getTotalKm(),
            registroDeslocamento.getSaidaDe(),
            registroDeslocamento.getChegadaEm()
        );
    }
}