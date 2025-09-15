package com.ontimeos.ms.dto;

import com.ontimeos.ms.model.AssinaturaOS;
import java.time.LocalDateTime;

/**
 * DTO para respostas de assinaturas de ordens de serviço.
 * Contém todos os dados de uma assinatura para retorno nas APIs.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */
public record AssinaturaOSResponseDTO(
    Long id,
    Long ordemServicoId,
    String assinaturaClienteBase64,
    String nomeClienteResponsavel,
    String documentoClienteResponsavel,
    String assinaturaTecnicoBase64,
    String nomeTecnicoResponsavel,
    LocalDateTime dataHoraColeta
) {
    public static AssinaturaOSResponseDTO fromEntity(AssinaturaOS assinatura) {
        return new AssinaturaOSResponseDTO(
            assinatura.getId(),
            assinatura.getOrdemServico().getId(),
            assinatura.getAssinaturaClienteBase64(),
            assinatura.getNomeClienteResponsavel(),
            assinatura.getDocumentoClienteResponsavel(),
            assinatura.getAssinaturaTecnicoBase64(),
            assinatura.getNomeTecnicoResponsavel(),
            assinatura.getDataHoraColeta()
        );
    }
}