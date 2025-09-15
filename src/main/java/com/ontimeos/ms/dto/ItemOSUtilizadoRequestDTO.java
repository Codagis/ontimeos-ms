package com.ontimeos.ms.dto;

import com.ontimeos.ms.model.ItemOSUtilizado;

/**
 * DTO para requisições de criação e atualização de itens utilizados em ordens de serviço.
 * Contém todos os campos necessários para cadastrar ou modificar itens utilizados.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */
public record ItemOSUtilizadoRequestDTO(
    Long ordemServicoId,
    Long pecaMaterialId,
    Integer quantidadeRequisitada,
    Integer quantidadeUtilizada,
    Integer quantidadeDevolvida
) {
    
    public ItemOSUtilizado toEntity() {
        ItemOSUtilizado item = new ItemOSUtilizado();
        item.setQuantidadeRequisitada(this.quantidadeRequisitada());
        item.setQuantidadeUtilizada(this.quantidadeUtilizada());
        item.setQuantidadeDevolvida(this.quantidadeDevolvida());
        return item;
    }
}