package com.ontimeos.ms.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

/**
 * DTO para respostas de consulta de empresas.
 * Contém todos os dados da empresa incluindo customizações visuais.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */
@Schema(description = "Dados da empresa para resposta")
public record EmpresaResponseDTO(
    @Schema(description = "ID único da empresa", example = "1")
    Long id,
    
    @Schema(description = "Razão social da empresa", example = "Empresa ABC Ltda")
    String razaoSocial,
    
    @Schema(description = "Nome fantasia da empresa", example = "ABC Tech")
    String nomeFantasia,
    
    @Schema(description = "CNPJ da empresa", example = "12.345.678/0001-95")
    String cnpj,
    
    @Schema(description = "Inscrição estadual", example = "123456789")
    String inscricaoEstadual,
    
    @Schema(description = "Inscrição municipal", example = "987654321")
    String inscricaoMunicipal,
    
    @Schema(description = "Email da empresa", example = "contato@empresa.com")
    String email,
    
    @Schema(description = "Telefone principal", example = "(11) 99999-9999")
    String telefonePrincipal,
    
    @Schema(description = "Telefone adicional", example = "(11) 3333-3333")
    String telefoneAdicional,
    
    @Schema(description = "CEP", example = "01234-567")
    String cep,
    
    @Schema(description = "Logradouro", example = "Rua das Flores")
    String logradouro,
    
    @Schema(description = "Número", example = "123")
    String numero,
    
    @Schema(description = "Complemento", example = "Sala 45")
    String complemento,
    
    @Schema(description = "Bairro", example = "Centro")
    String bairro,
    
    @Schema(description = "Cidade", example = "São Paulo")
    String cidade,
    
    @Schema(description = "Estado (UF)", example = "SP")
    String estado,
    
    @Schema(description = "Endereço completo formatado", example = "Rua das Flores, 123, Sala 45 - Centro, São Paulo/SP - 01234-567")
    String enderecoCompleto,
    
    @Schema(description = "Cor primária (hexadecimal)", example = "#1976d2")
    String corPrimaria,
    
    @Schema(description = "Cor secundária (hexadecimal)", example = "#424242")
    String corSecundaria,
    
    @Schema(description = "Cor de destaque (hexadecimal)", example = "#ff5722")
    String corDestaque,
    
    @Schema(description = "Cor de sucesso (hexadecimal)", example = "#4caf50")
    String corSucesso,
    
    @Schema(description = "Cor de aviso (hexadecimal)", example = "#ff9800")
    String corAviso,
    
    @Schema(description = "Cor de erro (hexadecimal)", example = "#f44336")
    String corErro,
    
    @Schema(description = "Logo da empresa em Base64")
    String logo,
    
    @Schema(description = "Favicon da empresa em Base64")
    String logoFavicon,
    
    @Schema(description = "Logo para tela de login em Base64")
    String logoLogin,
    
    @Schema(description = "Título personalizado do sistema", example = "Minha Empresa OS")
    String tituloSistema,
    
    @Schema(description = "Descrição do sistema", example = "Sistema de gestão de ordens de serviço")
    String descricaoSistema,
    
    @Schema(description = "Nome da empresa no rodapé", example = "ABC Tech Ltda")
    String nomeRodape,
    
    @Schema(description = "Texto do rodapé", example = "© 2024 ABC Tech. Todos os direitos reservados.")
    String textoRodape,
    
    @Schema(description = "URL do site da empresa", example = "https://www.empresa.com")
    String urlSite,
    
    @Schema(description = "URL do suporte", example = "https://suporte.empresa.com")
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
    
    @Schema(description = "Indica se a empresa tem customização visual", example = "true")
    Boolean temCustomizacaoVisual,
    
    @Schema(description = "Indica se a empresa tem logo", example = "true")
    Boolean temLogo,
    
    @Schema(description = "Indica se a empresa tem logo para login", example = "true")
    Boolean temLogoLogin,
    
    @Schema(description = "Indica se a empresa tem favicon", example = "false")
    Boolean temFavicon,
    
    @Schema(description = "Observações", example = "Empresa especializada em manutenção")
    String observacoes,
    
    @Schema(description = "Status ativo", example = "true")
    Boolean ativo,
    
    @Schema(description = "Data de criação")
    LocalDateTime createdAt,
    
    @Schema(description = "Data da última atualização")
    LocalDateTime updatedAt
) {}
