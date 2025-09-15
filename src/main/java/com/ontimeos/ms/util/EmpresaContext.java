package com.ontimeos.ms.util;

import org.springframework.stereotype.Component;

/**
 * Contexto para armazenar temporariamente o ID da empresa do usuário autenticado.
 * Permite acesso ao empresa_id em qualquer lugar do código durante o processamento de uma requisição.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */
@Component
public class EmpresaContext {
    
    private static final ThreadLocal<Long> EMPRESA_ID = new ThreadLocal<>();
	
    public static void setEmpresaId(Long empresaId) {
        EMPRESA_ID.set(empresaId);
    }
	
    public static Long getEmpresaId() {
        return EMPRESA_ID.get();
    }
	
    public static void clear() {
        EMPRESA_ID.remove();
    }
	
    public static boolean hasEmpresaId() {
        return EMPRESA_ID.get() != null;
    }
}
