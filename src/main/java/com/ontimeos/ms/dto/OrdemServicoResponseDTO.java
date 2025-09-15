package com.ontimeos.ms.dto;

import com.ontimeos.ms.enumerator.PrioridadeOS;
import com.ontimeos.ms.enumerator.StatusOS;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO para respostas de ordens de serviço.
 * Contém todos os dados de uma ordem de serviço para retorno nas APIs.
 * Inclui informações completas com relacionamentos e listas de registros.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */
public record OrdemServicoResponseDTO(
    Long id,
    String numeroOS,
    StatusOS status,
    PrioridadeOS prioridade,
    LocalDateTime dataAbertura,
    LocalDateTime dataAgendamento,
    LocalDateTime dataFechamento,
    LocalDateTime dataHoraEmissao,
    ClienteResponseDTO cliente,
    EquipamentoResponseDTO equipamento,
    UsuarioResponseDTO tecnicoAtribuido,
    String problemaRelatado,
    String analiseFalha,
    String solucaoAplicada,
    List<RegistroTempoResponseDTO> registrosTempo,
    List<RegistroDeslocamentoResponseDTO> registrosDeslocamento,
    List<ItemOSUtilizadoResponseDTO> itensUtilizados,
    List<FotoOSResponseDTO> fotos,
    AssinaturaOSResponseDTO assinatura
) {}