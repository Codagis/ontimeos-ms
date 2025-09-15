package com.ontimeos.ms.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Utilitário para geração e validação de senhas criptografadas.
 * Fornece funcionalidades para criptografia BCrypt de senhas de usuários.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */
public class PasswordGenerator {

    private static final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public static String encryptPassword(String plainPassword) {
        return passwordEncoder.encode(plainPassword);
    }

    public static boolean matches(String plainPassword, String encryptedPassword) {
        return passwordEncoder.matches(plainPassword, encryptedPassword);
    }

    public static void main(String[] args) {
        System.out.println("=== GERADOR DE SENHAS CRIPTOGRAFADAS ===\n");
        
        String[] passwords = {
            "admin123",
            "123456",
            "senha123",
            "password",
            "tecnico123",
            "admin",
            "12345"
        };
        
        System.out.println("Senhas criptografadas prontas para INSERT:\n");
        
        for (String password : passwords) {
            String encrypted = encryptPassword(password);
            System.out.println("Senha: " + password);
            System.out.println("Criptografada: " + encrypted);
            System.out.println("---");
        }
        
        System.out.println("\n=== EXEMPLOS DE INSERT SQL ===\n");
        
        String adminPassword = encryptPassword("admin123");
        String tecnicoPassword = encryptPassword("tec123");
        
        System.out.println("-- Usuário ADMIN");
        System.out.println("INSERT INTO usuario (nome, cracha, email, senha, perfil, foto_perfil) VALUES (");
        System.out.println("    'Administrador',");
        System.out.println("    'ADM001',");
        System.out.println("    'admin@empresa.com',");
        System.out.println("    '" + adminPassword + "',");
        System.out.println("    'ADMIN',");
        System.out.println("    NULL");
        System.out.println(");\n");
        
        System.out.println("-- Usuário TÉCNICO");
        System.out.println("INSERT INTO usuario (nome, cracha, email, senha, perfil, foto_perfil) VALUES (");
        System.out.println("    'Técnico Teste',");
        System.out.println("    'TEC001',");
        System.out.println("    'tecnico@empresa.com',");
        System.out.println("    '" + tecnicoPassword + "',");
        System.out.println("    'TECNICO',");
        System.out.println("    NULL");
        System.out.println(");");
    }
}

