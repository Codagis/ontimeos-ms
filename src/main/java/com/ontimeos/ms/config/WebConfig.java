package com.ontimeos.ms.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Configuração web da aplicação com alta segurança.
 * Define interceptors de segurança e configurações do Spring MVC.
 * 
 * @author Sistema OntimeOS
 * @version 2.0
 */

@Configuration
@EnableScheduling
public class WebConfig implements WebMvcConfigurer {
    
    @Autowired
    private SecurityHeadersInterceptor securityHeadersInterceptor;
    
    @Autowired
    private EmpresaInterceptor empresaInterceptor;
    
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(securityHeadersInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                    "/swagger-ui/**",
                    "/v3/api-docs/**",
                    "/actuator/**"
                );
        
        registry.addInterceptor(empresaInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns(
                    "/api/auth/login",
                    "/api/auth/refresh",
                    "/swagger-ui/**",
                    "/v3/api-docs/**",
                    "/actuator/**"
                );
    }
}

