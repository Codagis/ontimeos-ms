package com.ontimeos.ms.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

/**
 * Serviço para limpeza automática de tokens expirados e revogados.
 * Executa limpeza periódica para manter o banco de dados otimizado.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */
@Slf4j
@Service
public class TokenCleanupService {
    
    @Autowired
    private AuthService authService;
	
    @Scheduled(fixedRate = 6 * 60 * 60 * 1000) // 6 horas
    public void cleanupExpiredTokens() {
        try {
            authService.cleanupExpiredTokens();
            log.info("### -> Limpeza de tokens expirados executada com sucesso <- ###");
        } catch (Exception e) {
			log.error("Erro ao executar limpeza de tokens: " + e.getMessage());
        }
    }
}
