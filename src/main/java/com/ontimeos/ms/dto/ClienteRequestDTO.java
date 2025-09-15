package com.ontimeos.ms.dto;

import com.ontimeos.ms.enumerator.TipoCliente;
import com.ontimeos.ms.model.Cliente;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * DTO para requisições de criação e atualização de clientes.
 * Contém todos os campos necessários para cadastrar ou modificar um cliente no sistema.
 * Inclui dados pessoais, de contato e endereço completos.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */
@Schema(description = "Dados para criação ou atualização de cliente")
public record ClienteRequestDTO(
    @NotNull(message = "Tipo de cliente não pode ser nulo")
    @Schema(description = "Tipo do cliente", example = "EMPRESA", required = true)
	TipoCliente tipoCliente,

    @NotNull(message = "ID da empresa não pode ser nulo")
    @Schema(description = "ID da empresa", example = "1", required = true)
    Long empresaId,

    @NotBlank(message = "Nome completo não pode ser vazio")
    @Size(min = 3, max = 255, message = "Nome completo deve ter entre 3 e 255 caracteres")
    @Schema(description = "Nome completo do cliente", example = "Empresa ABC Ltda", required = true)
    String nomeCompleto,

    @NotBlank(message = "CPF/CNPJ não pode ser vazio")
    @Schema(description = "CPF (pessoa física) ou CNPJ (empresa)", example = "12.345.678/0001-90", required = true)
    String cpfCnpj,

    @NotBlank(message = "Email não pode ser vazio")
    @Email(message = "Formato de email inválido")
    @Schema(description = "Email de contato", example = "contato@empresa.com", required = true)
    String email,

    @NotBlank(message = "Telefone principal não pode ser vazio")
    @Schema(description = "Telefone principal de contato", example = "(11) 99999-9999", required = true)
    String telefonePrincipal,

    @Schema(description = "Telefone adicional (opcional)", example = "(11) 3333-3333")
    String telefoneAdicional,

    @NotBlank(message = "CEP não pode ser vazio")
    @Schema(description = "CEP do endereço", example = "01234-567", required = true)
    String cep,

    @NotBlank(message = "Rua não pode ser vazia")
    @Schema(description = "Nome da rua", example = "Rua das Flores", required = true)
    String rua,

    @NotBlank(message = "Número não pode ser vazio")
    @Schema(description = "Número do endereço", example = "123", required = true)
    String numero,

    @Schema(description = "Complemento do endereço (opcional)", example = "Sala 101")
    String complemento,

    @NotBlank(message = "Bairro não pode ser vazio")
    @Schema(description = "Bairro", example = "Centro", required = true)
    String bairro,

    @NotBlank(message = "Cidade não pode ser vazia")
    @Schema(description = "Cidade", example = "São Paulo", required = true)
    String cidade,

    @NotBlank(message = "Estado não pode ser vazio")
    @Size(min = 2, max = 2, message = "Estado deve ter 2 caracteres (ex: CE)")
    @Schema(description = "Estado (UF)", example = "SP", required = true)
    String estado,

    @Schema(description = "Ativo", example = "true", required = true)
    boolean ativo
) {
    
    public Cliente toEntity() {
        Cliente cliente = new Cliente();
        cliente.setTipoCliente(this.tipoCliente());
        cliente.setNomeCompleto(this.nomeCompleto());
        cliente.setCpfCnpj(this.cpfCnpj());
        cliente.setEmail(this.email());
        cliente.setTelefonePrincipal(this.telefonePrincipal());
        cliente.setTelefoneAdicional(this.telefoneAdicional());
        cliente.setCep(this.cep());
        cliente.setRua(this.rua());
        cliente.setNumero(this.numero());
        cliente.setComplemento(this.complemento());
        cliente.setBairro(this.bairro());
        cliente.setCidade(this.cidade());
        cliente.setEstado(this.estado());
        cliente.setAtivo(this.ativo());
        return cliente;
    }
}

