package com.ontimeos.ms.dto;

import com.ontimeos.ms.enumerator.StatusOrcamento;

import java.time.LocalDate;

/**
 * DTO para respostas de orçamentos.
 * Contém todos os dados de um orçamento para retorno nas APIs.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */
public record OrcamentoResponseDTO(
    Long id,
    String numeroOrcamento,
    LocalDate dataCriacao,
    LocalDate dataValidade,
    StatusOrcamento status,
    Long clienteId,
    String nomeCliente,
    Long ordemServicoOrigemId,
    String observacoesCondicoes,
    Double valorTotal
) {}