package com.ontimeos.ms.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * DTO para dados da empresa no login.
 * Contém apenas os dados essenciais da empresa para exibição no frontend após login.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */
@Schema(description = "Dados da empresa para resposta de login")
public record EmpresaLoginDTO(
    @Schema(description = "ID único da empresa", example = "1")
    Long id,
    
    @Schema(description = "Nome fantasia da empresa", example = "ABC Tech")
    String nomeFantasia,
    
    @Schema(description = "Razão social da empresa", example = "Empresa ABC Ltda")
    String razaoSocial,
    
    @Schema(description = "CNPJ da empresa", example = "12.345.678/0001-95")
    String cnpj,
    
    // Campos de customização visual essenciais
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
    Boolean temFavicon
) {}
