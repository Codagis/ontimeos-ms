package com.ontimeos.ms.dto;

import com.ontimeos.ms.model.Equipamento;

/**
 * DTO para respostas de equipamentos.
 * Contém todos os dados de um equipamento para retorno nas APIs.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */
public record EquipamentoResponseDTO(
    Long id,
    String tipo,
    String marcaModelo,
    String numeroSerieChassi,
    Double horimetro,
    Long clienteId,
    Long empresaId,
    String empresaNome
) {
    
    public static EquipamentoResponseDTO fromEntity(Equipamento equipamento) {
        return new EquipamentoResponseDTO(
            equipamento.getId(),
            equipamento.getTipo(),
            equipamento.getMarcaModelo(),
            equipamento.getNumeroSerieChassi(),
            equipamento.getHorimetro(),
            equipamento.getCliente().getId(),
            equipamento.getEmpresa() != null ? equipamento.getEmpresa().getId() : null,
            equipamento.getEmpresa() != null ? equipamento.getEmpresa().getNomeFantasia() : null
        );
    }
}