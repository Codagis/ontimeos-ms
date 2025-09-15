package com.ontimeos.ms.dto;

import com.ontimeos.ms.model.AssinaturaOS;

/**
 * DTO para requisições de criação e atualização de assinaturas de ordens de serviço.
 * Contém todos os campos necessários para cadastrar ou modificar assinaturas.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */
public record AssinaturaOSRequestDTO(
    String assinaturaClienteBase64,
    String nomeClienteResponsavel,
    String documentoClienteResponsavel,
    String assinaturaTecnicoBase64,
    String nomeTecnicoResponsavel
) {
    
    public void updateEntity(AssinaturaOS assinatura) {
        assinatura.setAssinaturaClienteBase64(this.assinaturaClienteBase64());
        assinatura.setNomeClienteResponsavel(this.nomeClienteResponsavel());
        assinatura.setDocumentoClienteResponsavel(this.documentoClienteResponsavel());
        assinatura.setAssinaturaTecnicoBase64(this.assinaturaTecnicoBase64());
        assinatura.setNomeTecnicoResponsavel(this.nomeTecnicoResponsavel());
    }
}