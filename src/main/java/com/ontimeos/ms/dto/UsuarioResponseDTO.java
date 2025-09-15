package com.ontimeos.ms.dto;

/**
 * DTO para respostas de usuários.
 * Contém todos os dados de um usuário para retorno nas APIs.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */
public record UsuarioResponseDTO(
    Long id,
    String nome,
    String username,
    String cracha,
    String email,
    PerfilSimplificadoDTO perfil,
    String fotoPerfil,
    Boolean root
) {}