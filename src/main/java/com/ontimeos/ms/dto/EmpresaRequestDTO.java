package com.ontimeos.ms.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * DTO para requisições de criação e atualização de empresas.
 * Contém todos os campos necessários para gerenciar empresas no sistema whitelabel.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */
@Schema(description = "Dados para criação/atualização de empresa")
public record EmpresaRequestDTO(
    @Schema(description = "Razão social da empresa", example = "Empresa ABC Ltda")
    @NotBlank(message = "Razão social é obrigatória")
    @Size(max = 200, message = "Razão social deve ter no máximo 200 caracteres")
    String razaoSocial,
    
    @Schema(description = "Nome fantasia da empresa", example = "ABC Tech")
    @NotBlank(message = "Nome fantasia é obrigatório")
    @Size(max = 200, message = "Nome fantasia deve ter no máximo 200 caracteres")
    String nomeFantasia,
    
    @Schema(description = "CNPJ da empresa (apenas números)", example = "12345678000195")
    @NotBlank(message = "CNPJ é obrigatório")
    @Pattern(regexp = "\\d{14}", message = "CNPJ deve ter 14 dígitos")
    String cnpj,
    
    @Schema(description = "Inscrição estadual", example = "123456789")
    @NotBlank(message = "Inscrição estadual é obrigatória")
    @Size(max = 20, message = "Inscrição estadual deve ter no máximo 20 caracteres")
    String inscricaoEstadual,
    
    @Schema(description = "Inscrição municipal", example = "987654321")
    @Size(max = 20, message = "Inscrição municipal deve ter no máximo 20 caracteres")
    String inscricaoMunicipal,
    
    @Schema(description = "Email da empresa", example = "contato@empresa.com")
    @NotBlank(message = "Email é obrigatório")
    @Email(message = "Email deve ter formato válido")
    @Size(max = 100, message = "Email deve ter no máximo 100 caracteres")
    String email,
    
    @Schema(description = "Telefone principal", example = "(11) 99999-9999")
    @NotBlank(message = "Telefone principal é obrigatório")
    @Pattern(regexp = "\\(?\\d{2}\\)?\\s?\\d{4,5}-?\\d{4}", message = "Telefone deve ter formato válido")
    String telefonePrincipal,
    
    @Schema(description = "Telefone adicional", example = "(11) 3333-3333")
    @Pattern(regexp = "\\(?\\d{2}\\)?\\s?\\d{4,5}-?\\d{4}", message = "Telefone adicional deve ter formato válido")
    String telefoneAdicional,
    
    @Schema(description = "CEP", example = "01234567")
    @NotBlank(message = "CEP é obrigatório")
    @Pattern(regexp = "\\d{5}-?\\d{3}", message = "CEP deve ter formato válido")
    String cep,
    
    @Schema(description = "Logradouro", example = "Rua das Flores")
    @NotBlank(message = "Logradouro é obrigatório")
    @Size(max = 200, message = "Logradouro deve ter no máximo 200 caracteres")
    String logradouro,
    
    @Schema(description = "Número", example = "123")
    @NotBlank(message = "Número é obrigatório")
    @Size(max = 10, message = "Número deve ter no máximo 10 caracteres")
    String numero,
    
    @Schema(description = "Complemento", example = "Sala 45")
    @Size(max = 100, message = "Complemento deve ter no máximo 100 caracteres")
    String complemento,
    
    @Schema(description = "Bairro", example = "Centro")
    @NotBlank(message = "Bairro é obrigatório")
    @Size(max = 100, message = "Bairro deve ter no máximo 100 caracteres")
    String bairro,
    
    @Schema(description = "Cidade", example = "São Paulo")
    @NotBlank(message = "Cidade é obrigatória")
    @Size(max = 100, message = "Cidade deve ter no máximo 100 caracteres")
    String cidade,
    
    @Schema(description = "Estado (UF)", example = "SP")
    @NotBlank(message = "Estado é obrigatório")
    @Size(min = 2, max = 2, message = "Estado deve ter exatamente 2 caracteres")
    String estado,
    
    // Campos de customização visual
    @Schema(description = "Cor primária (hexadecimal)", example = "#1976d2")
    @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "Cor primária deve ser um código hexadecimal válido")
    String corPrimaria,
    
    @Schema(description = "Cor secundária (hexadecimal)", example = "#424242")
    @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "Cor secundária deve ser um código hexadecimal válido")
    String corSecundaria,
    
    @Schema(description = "Cor de destaque (hexadecimal)", example = "#ff5722")
    @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "Cor de destaque deve ser um código hexadecimal válido")
    String corDestaque,
    
    @Schema(description = "Cor de sucesso (hexadecimal)", example = "#4caf50")
    @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "Cor de sucesso deve ser um código hexadecimal válido")
    String corSucesso,
    
    @Schema(description = "Cor de aviso (hexadecimal)", example = "#ff9800")
    @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "Cor de aviso deve ser um código hexadecimal válido")
    String corAviso,
    
    @Schema(description = "Cor de erro (hexadecimal)", example = "#f44336")
    @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "Cor de erro deve ser um código hexadecimal válido")
    String corErro,
    
    @Schema(description = "Logo da empresa em Base64")
    String logo,
    
    @Schema(description = "Favicon da empresa em Base64")
    String logoFavicon,
    
    @Schema(description = "Logo para tela de login em Base64")
    String logoLogin,
    
    @Schema(description = "Título personalizado do sistema", example = "Minha Empresa OS")
    @Size(max = 100, message = "Título do sistema deve ter no máximo 100 caracteres")
    String tituloSistema,
    
    @Schema(description = "Descrição do sistema", example = "Sistema de gestão de ordens de serviço")
    @Size(max = 255, message = "Descrição do sistema deve ter no máximo 255 caracteres")
    String descricaoSistema,
    
    @Schema(description = "Nome da empresa no rodapé", example = "ABC Tech Ltda")
    @Size(max = 100, message = "Nome da empresa no rodapé deve ter no máximo 100 caracteres")
    String nomeRodape,
    
    @Schema(description = "Texto do rodapé", example = "© 2024 ABC Tech. Todos os direitos reservados.")
    @Size(max = 500, message = "Texto do rodapé deve ter no máximo 500 caracteres")
    String textoRodape,
    
    @Schema(description = "URL do site da empresa", example = "https://www.empresa.com")
    @Size(max = 255, message = "URL do site deve ter no máximo 255 caracteres")
    String urlSite,
    
    @Schema(description = "URL do suporte", example = "https://suporte.empresa.com")
    @Size(max = 255, message = "URL do suporte deve ter no máximo 255 caracteres")
    String urlSuporte,
    
    @Schema(description = "Mostrar logo na navbar", example = "true")
    Boolean mostrarLogoNavbar,
    
    @Schema(description = "Mostrar logo na tela de login", example = "true")
    Boolean mostrarLogoLogin,
    
    @Schema(description = "Mostrar título do sistema", example = "true")
    Boolean mostrarTituloSistema,
    
    @Schema(description = "Mostrar rodapé", example = "true")
    Boolean mostrarRodape,
    
    @Schema(description = "Usar tema escuro", example = "false")
    Boolean temaEscuro,
    
    @Schema(description = "Observações", example = "Empresa especializada em manutenção")
    String observacoes
) {}
