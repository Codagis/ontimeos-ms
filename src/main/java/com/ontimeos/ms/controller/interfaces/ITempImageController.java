package com.ontimeos.ms.controller.interfaces;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Imagens Temporárias", description = "Acesso a imagens temporárias do sistema")
public interface ITempImageController {
    
    @Operation(
            summary = "Obter imagem temporária",
            description = "Retorna uma imagem temporária pelo nome do arquivo"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Imagem retornada com sucesso",
                    content = @Content(mediaType = "image/*")
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Imagem não encontrada"
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erro interno do servidor"
            )
    })
    @GetMapping("/{filename:.+}")
    ResponseEntity<InputStreamResource> getTempImage(
            @Parameter(description = "Nome do arquivo da imagem temporária")
            @PathVariable String filename);
}