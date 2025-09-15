package com.ontimeos.ms.dto;

/**
 * DTO para requisições de upload de fotos de ordens de serviço.
 * Contém todos os campos necessários para fazer upload de fotos.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */
public record FotoOSUploadRequestDTO(
    String fotoBase64,
    String descricao,
    String nomeArquivoOriginal,
    String tipoConteudo,
    Long tamanhoArquivo
) {}