package com.ontimeos.ms.dto;

import com.ontimeos.ms.model.FotoOS;
import java.time.LocalDateTime;

/**
 * DTO para respostas de fotos de ordens de serviço.
 * Contém todos os dados de uma foto para retorno nas APIs.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */
public record FotoOSResponseDTO(
    Long id,
    Long ordemServicoId,
    String fotoBase64,
    String descricao,
    String nomeArquivoOriginal,
    String tipoConteudo,
    Long tamanhoArquivo,
    LocalDateTime dataUpload,
    String caminhoTemporario
) {
    
    public static FotoOSResponseDTO fromEntity(FotoOS fotoOS) {
        return new FotoOSResponseDTO(
            fotoOS.getId(),
            fotoOS.getOrdemServico().getId(),
            fotoOS.getFotoBase64(),
            fotoOS.getDescricao(),
            fotoOS.getNomeArquivoOriginal(),
            fotoOS.getTipoConteudo(),
            fotoOS.getTamanhoArquivo(),
            fotoOS.getDataUpload(),
            fotoOS.getCaminhoTemporario()
        );
    }
}