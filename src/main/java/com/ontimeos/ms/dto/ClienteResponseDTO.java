package com.ontimeos.ms.dto;

import com.ontimeos.ms.enumerator.TipoCliente;
import com.ontimeos.ms.model.Cliente;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * DTO para respostas de clientes.
 * Contém todos os dados de um cliente para retorno nas APIs.
 * Inclui informações completas do cliente com dados de contato e endereço.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */
@Schema(description = "Dados de resposta de cliente")
public record ClienteResponseDTO(
    @Schema(description = "ID único do cliente", example = "1")
    Long id,
    
    @Schema(description = "Tipo do cliente", example = "EMPRESA")
	TipoCliente tipoCliente,
    
    @Schema(description = "Nome completo do cliente", example = "Empresa ABC Ltda")
    String nomeCompleto,
    
    @Schema(description = "CPF ou CNPJ do cliente", example = "12.345.678/0001-90")
    String cpfCnpj,
    
    @Schema(description = "Email de contato", example = "contato@empresa.com")
    String email,
    
    @Schema(description = "Telefone principal", example = "(11) 99999-9999")
    String telefonePrincipal,
    
    @Schema(description = "Telefone adicional", example = "(11) 3333-3333")
    String telefoneAdicional,
    
    @Schema(description = "CEP do endereço", example = "01234-567")
    String cep,
    
    @Schema(description = "Nome da rua", example = "Rua das Flores")
    String rua,
    
    @Schema(description = "Número do endereço", example = "123")
    String numero,
    
    @Schema(description = "Complemento do endereço", example = "Sala 101")
    String complemento,
    
    @Schema(description = "Bairro", example = "Centro")
    String bairro,
    
    @Schema(description = "Cidade", example = "São Paulo")
    String cidade,
    
    @Schema(description = "Estado (UF)", example = "SP")
    String estado,

    @Schema(description = "Se cliente é ativo", example = "true or false")
    boolean ativo,

    @Schema(description = "ID da empresa", example = "1")
    Long empresaId,

    @Schema(description = "Nome da empresa", example = "Empresa ABC Ltda")
    String empresaNome
) {
    
    public static ClienteResponseDTO fromEntity(Cliente cliente) {
        return new ClienteResponseDTO(
            cliente.getId(),
            cliente.getTipoCliente(),
            cliente.getNomeCompleto(),
            cliente.getCpfCnpj(),
            cliente.getEmail(),
            cliente.getTelefonePrincipal(),
            cliente.getTelefoneAdicional(),
            cliente.getCep(),
            cliente.getRua(),
            cliente.getNumero(),
            cliente.getComplemento(),
            cliente.getBairro(),
            cliente.getCidade(),
            cliente.getEstado(),
            cliente.getAtivo(),
            cliente.getEmpresa() != null ? cliente.getEmpresa().getId() : null,
            cliente.getEmpresa() != null ? cliente.getEmpresa().getNomeFantasia() : null
        );
    }
}

