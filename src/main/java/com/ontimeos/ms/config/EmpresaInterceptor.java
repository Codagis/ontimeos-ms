package com.ontimeos.ms.config;

import com.ontimeos.ms.util.EmpresaContext;
import com.ontimeos.ms.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Interceptor para extrair automaticamente o empresa_id do token JWT
 * e disponibilizá-lo no contexto da aplicação.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */
@Component
public class EmpresaInterceptor implements HandlerInterceptor {
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String authHeader = request.getHeader("Authorization");
        
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            
            try {
                Long empresaId = jwtUtil.extractEmpresaId(token);
                if (empresaId != null) {
                    EmpresaContext.setEmpresaId(empresaId);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        
        return true;
    }
    
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        EmpresaContext.clear();
    }
}
