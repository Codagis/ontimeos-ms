package com.ontimeos.ms.dto;

import com.ontimeos.ms.model.ItemOrcamento;

/**
 * DTO para requisições de criação e atualização de itens de orçamento.
 * Contém todos os campos necessários para cadastrar ou modificar um item de orçamento.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */
public record ItemOrcamentoRequestDTO(
    Long orcamentoId,
    Long pecaMaterialId,
    Long tipoServicoId,
    String descricao,
    Double quantidade,
    Double valorUnitario
) {
    
    public ItemOrcamento toEntity() {
        ItemOrcamento item = new ItemOrcamento();
        item.setDescricao(this.descricao());
        item.setQuantidade(this.quantidade());
        item.setValorUnitario(this.valorUnitario());
        return item;
    }
}