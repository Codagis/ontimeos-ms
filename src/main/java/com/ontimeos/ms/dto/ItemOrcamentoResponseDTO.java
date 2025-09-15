package com.ontimeos.ms.dto;

import com.ontimeos.ms.model.ItemOrcamento;

/**
 * DTO para respostas de itens de orçamento.
 * Contém todos os dados de um item de orçamento para retorno nas APIs.
 * Inclui informações detalhadas de peças/materiais e tipos de serviço.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */
public record ItemOrcamentoResponseDTO(
    Long id,
    Long orcamentoId,
    Long pecaMaterialId,
    String codigoPecaMaterial,
    String descricaoPecaMaterial,
    Long tipoServicoId,
    String descricaoTipoServico,
    String descricao,
    Double quantidade,
    Double valorUnitario,
    Double subtotal
) {
    
    public static ItemOrcamentoResponseDTO fromEntity(ItemOrcamento itemOrcamento) {
        return new ItemOrcamentoResponseDTO(
            itemOrcamento.getId(),
            itemOrcamento.getOrcamento().getId(),
            itemOrcamento.getPecaMaterial() != null ? itemOrcamento.getPecaMaterial().getId() : null,
            itemOrcamento.getPecaMaterial() != null ? itemOrcamento.getPecaMaterial().getCodigo() : null,
            itemOrcamento.getPecaMaterial() != null ? itemOrcamento.getPecaMaterial().getDescricao() : null,
            itemOrcamento.getTipoServico() != null ? itemOrcamento.getTipoServico().getId() : null,
            itemOrcamento.getTipoServico() != null ? itemOrcamento.getTipoServico().getDescricao() : null,
            itemOrcamento.getDescricao(),
            itemOrcamento.getQuantidade(),
            itemOrcamento.getValorUnitario(),
            itemOrcamento.getSubtotal()
        );
    }
}