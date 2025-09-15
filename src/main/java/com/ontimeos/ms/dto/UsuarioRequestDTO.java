package com.ontimeos.ms.dto;

/**
 * DTO para requisições de criação e atualização de usuários.
 * Contém todos os campos necessários para cadastrar ou modificar um usuário do sistema.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */
public record UsuarioRequestDTO(
    String nome,
    String username,
    String cracha,
    String email,
    String senha,
    Long perfilId,
    String fotoPerfil,
    Boolean root
) {
    public UsuarioRequestDTO {
        if (root == null) {
            root = false;
        }
    }
}