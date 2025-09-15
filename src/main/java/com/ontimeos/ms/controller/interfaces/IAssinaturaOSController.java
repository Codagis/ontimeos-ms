package com.ontimeos.ms.controller.interfaces;

import com.ontimeos.ms.dto.AssinaturaOSRequestDTO;
import com.ontimeos.ms.dto.AssinaturaOSResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Assinatura da OS", description = "Gerenciamento de assinaturas digitais das ordens de serviço")
@SecurityRequirement(name = "bearerAuth")
public interface IAssinaturaOSController {
    
    @Operation(
            summary = "Buscar assinatura da OS",
            description = "Retorna a assinatura digital associada à ordem de serviço especificada"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Assinatura encontrada com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = AssinaturaOSResponseDTO.class),
                            examples = @ExampleObject(
                                    name = "Assinatura da OS",
                                    value = """
                                            {
                                                "id": 1,
                                                "ordemServicoId": 1,
                                                "assinaturaBase64": "iVBORw0KGgoAAAANSUhEUgAA...",
                                                "nomeAssinante": "João Silva",
                                                "cargoAssinante": "Técnico Responsável",
                                                "dataAssinatura": "2024-01-15T16:30:00",
                                                "ipAssinatura": "192.168.1.100"
                                            }
                                            """
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Assinatura não encontrada para esta ordem de serviço"
            )
    })
    @GetMapping
    ResponseEntity<AssinaturaOSResponseDTO> getAssinaturaByOrdemServico(
            @Parameter(description = "ID único da ordem de serviço")
            @PathVariable Long osId);
    
    @Operation(
            summary = "Salvar ou atualizar assinatura da OS",
            description = "Salva uma nova assinatura digital ou atualiza a existente para a ordem de serviço"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Assinatura salva/atualizada com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = AssinaturaOSResponseDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Dados inválidos fornecidos"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Ordem de serviço não encontrada"
            )
    })
    @PutMapping
    ResponseEntity<AssinaturaOSResponseDTO> saveOrUpdateAssinatura(
            @Parameter(description = "ID único da ordem de serviço")
            @PathVariable Long osId,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Dados da assinatura digital",
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = AssinaturaOSRequestDTO.class)
                    )
            )
            @RequestBody AssinaturaOSRequestDTO requestDTO);
    
    @Operation(
            summary = "Excluir assinatura da OS",
            description = "Remove a assinatura digital da ordem de serviço especificada"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "204",
                    description = "Assinatura excluída com sucesso"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Assinatura não encontrada"
            )
    })
    @DeleteMapping
    ResponseEntity<Void> deleteAssinatura(
            @Parameter(description = "ID único da ordem de serviço")
            @PathVariable Long osId);
}