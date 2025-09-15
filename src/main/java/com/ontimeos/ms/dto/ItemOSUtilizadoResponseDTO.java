package com.ontimeos.ms.dto;

import com.ontimeos.ms.model.ItemOSUtilizado;

/**
 * DTO para respostas de itens utilizados em ordens de serviço.
 * Contém todos os dados de um item utilizado para retorno nas APIs.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */
public record ItemOSUtilizadoResponseDTO(
    Long id,
    Long ordemServicoId,
    Long pecaMaterialId,
    String codigoPecaMaterial,
    String descricaoPecaMaterial,
    Double precoUnitarioPecaMaterial,
    Integer quantidadeRequisitada,
    Integer quantidadeUtilizada,
    Integer quantidadeDevolvida
) {
    
    public static ItemOSUtilizadoResponseDTO fromEntity(ItemOSUtilizado itemOSUtilizado) {
        return new ItemOSUtilizadoResponseDTO(
            itemOSUtilizado.getId(),
            itemOSUtilizado.getOrdemServico().getId(),
            itemOSUtilizado.getPecaMaterial().getId(),
            itemOSUtilizado.getPecaMaterial().getCodigo(),
            itemOSUtilizado.getPecaMaterial().getDescricao(),
            itemOSUtilizado.getPecaMaterial().getPreco(),
            itemOSUtilizado.getQuantidadeRequisitada(),
            itemOSUtilizado.getQuantidadeUtilizada(),
            itemOSUtilizado.getQuantidadeDevolvida()
        );
    }
}