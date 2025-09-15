package com.ontimeos.ms.controller.interfaces;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;

@Tag(name = "Sistema", description = "Endpoints de saúde e status do sistema")
public interface IHealthController {
    
    @Operation(
            summary = "Verificar saúde da API",
            description = "Endpoint para verificar se a API está funcionando corretamente"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "API funcionando normalmente"
            )
    })
    @GetMapping("/health")
    String health();
    
    @Operation(
            summary = "Página inicial da API",
            description = "Endpoint raiz que retorna informações básicas da API"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Informações da API retornadas com sucesso"
            )
    })
    @GetMapping("/")
    String home();
}