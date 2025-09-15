package com.ontimeos.ms.dto;

import com.ontimeos.ms.enumerator.StatusOrcamento;

import java.time.LocalDate;

/**
 * DTO para requisições de criação e atualização de orçamentos.
 * Contém todos os campos necessários para cadastrar ou modificar um orçamento.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */
public record OrcamentoRequestDTO(
    Long clienteId,
    Long ordemServicoOrigemId,
    LocalDate dataValidade,
    String observacoesCondicoes,
    StatusOrcamento status
) {}