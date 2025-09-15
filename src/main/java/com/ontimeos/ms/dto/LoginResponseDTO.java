package com.ontimeos.ms.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

/**
 * DTO para respostas de login de usuários.
 * Contém os dados do usuário autenticado, empresa vinculada, perfil, permissões e tokens JWT para acesso às APIs.
 * 
 * @author Sistema OntimeOS
 * @version 2.0
 */
@Schema(description = "Resposta de login com dados do usuário, empresa, perfil, permissões e tokens JWT")
public record LoginResponseDTO(
    @Schema(description = "ID único do usuário", example = "1")
    Long id,
    
    @Schema(description = "Nome completo do usuário", example = "João Silva")
    String nome,
    
    @Schema(description = "Crachá do usuário", example = "TEC001")
    String cracha,
    
    @Schema(description = "Email do usuário", example = "joao@empresa.com")
    String email,
    
    @Schema(description = "Perfil do usuário no sistema")
    PerfilSimplificadoDTO perfil,
    
    @Schema(description = "Se o usuário é root (acesso total)", example = "false")
    Boolean root,
    
    @Schema(description = "Lista de permissões do usuário")
    List<PermissaoResponseDTO> permissoes,
    
    @Schema(description = "Dados da empresa vinculada ao usuário")
    EmpresaLoginDTO empresa,
    
    @Schema(description = "Access token JWT para autenticação", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
    String accessToken,
    
    @Schema(description = "Refresh token para renovação", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
    String refreshToken,
    
    @Schema(description = "Tipo do token", example = "Bearer")
    String tokenType,
    
    @Schema(description = "Tempo de expiração em segundos", example = "86400")
    Long expiresIn,
    
    @Schema(description = "Foto de perfil em base64", example = "data:image/jpeg;base64,/9j/4AAQSkZJRgABAQAAAQ...")
    String fotoPerfil
) {}