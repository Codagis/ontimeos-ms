package com.ontimeos.ms.dto;

/**
 * DTO para requisições de atualização de senha de usuários.
 * Contém o campo necessário para alterar a senha de um usuário.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */
public record SenhaUpdateRequestDTO(
    String novaSenha
) {} 