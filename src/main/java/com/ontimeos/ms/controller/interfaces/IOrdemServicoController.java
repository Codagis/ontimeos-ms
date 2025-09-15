package com.ontimeos.ms.controller.interfaces;

import com.ontimeos.ms.dto.*;
import com.ontimeos.ms.enumerator.StatusOS;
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

import java.util.List;

@Tag(name = "Ordens de Serviço", description = "Gerenciamento completo de ordens de serviço")
@SecurityRequirement(name = "bearerAuth")
public interface IOrdemServicoController {
    
    @Operation(
            summary = "Listar ordens de serviço",
            description = "Retorna uma lista de ordens de serviço com opções de filtro por técnico, cliente, status e termo de busca"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de ordens de serviço retornada com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = OrdemServicoResponseDTO.class)
                    )
            )
    })
    @GetMapping
    ResponseEntity<List<OrdemServicoResponseDTO>> getAllOrdensServico(
            @Parameter(description = "ID do técnico para filtrar ordens")
            @RequestParam(required = false) Long tecnicoId,
            @Parameter(description = "ID do cliente para filtrar ordens")
            @RequestParam(required = false) Long clienteId,
            @Parameter(description = "Status da ordem de serviço para filtrar")
            @RequestParam(required = false) StatusOS status,
            @Parameter(description = "Termo de busca para filtrar por número da OS ou descrição")
            @RequestParam(required = false) String searchTerm);
    
    @Operation(
            summary = "Buscar ordem de serviço por ID",
            description = "Retorna os dados completos de uma ordem de serviço específica"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Ordem de serviço encontrada com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = OrdemServicoResponseDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Ordem de serviço não encontrada"
            )
    })
    @GetMapping("/{id}")
    ResponseEntity<OrdemServicoResponseDTO> getOrdemServicoById(
            @Parameter(description = "ID único da ordem de serviço")
            @PathVariable Long id);
    
    @Operation(
            summary = "Criar nova ordem de serviço",
            description = "Cadastra uma nova ordem de serviço no sistema"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Ordem de serviço criada com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = OrdemServicoResponseDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Dados inválidos fornecidos"
            )
    })
    @PostMapping
    ResponseEntity<OrdemServicoResponseDTO> createOrdemServico(
            @RequestBody OrdemServicoRequestDTO ordemServicoRequestDTO);
    
    @Operation(
            summary = "Atualizar ordem de serviço",
            description = "Atualiza os dados de uma ordem de serviço existente"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Ordem de serviço atualizada com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = OrdemServicoResponseDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Ordem de serviço não encontrada"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Dados inválidos fornecidos"
            )
    })
    @PutMapping("/{id}")
    ResponseEntity<OrdemServicoResponseDTO> updateOrdemServico(
            @Parameter(description = "ID único da ordem de serviço")
            @PathVariable Long id,
            @RequestBody OrdemServicoRequestDTO ordemServicoRequestDTO);
    
    @Operation(
            summary = "Excluir ordem de serviço",
            description = "Remove uma ordem de serviço do sistema"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "204",
                    description = "Ordem de serviço excluída com sucesso"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Ordem de serviço não encontrada"
            )
    })
    @DeleteMapping("/{id}")
    ResponseEntity<Void> deleteOrdemServico(
            @Parameter(description = "ID único da ordem de serviço")
            @PathVariable Long id);
    
    @Operation(
            summary = "Atualizar status da ordem de serviço",
            description = "Atualiza apenas o status de uma ordem de serviço"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Status atualizado com sucesso"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Ordem de serviço não encontrada"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Status inválido fornecido"
            )
    })
    @PatchMapping("/{id}/status")
    ResponseEntity<Void> updateOrdemServicoStatus(
            @Parameter(description = "ID único da ordem de serviço")
            @PathVariable Long id,
            @RequestBody StatusUpdateRequest statusUpdateRequest);
    
    @Operation(
            summary = "Obter próximo número da OS",
            description = "Retorna o próximo número sequencial disponível para uma nova ordem de serviço"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Próximo número da OS retornado com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "Próximo número",
                                    value = "OS-2024-001"
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erro interno do servidor"
            )
    })
    @GetMapping("/next-number")
    ResponseEntity<String> getNextOrdemServicoNumber();
    
    @Operation(
            summary = "Gerar PDF da ordem de serviço",
            description = "Gera e retorna um relatório em PDF da ordem de serviço com todas as informações, fotos e assinatura"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "PDF gerado com sucesso",
                    content = @Content(mediaType = "application/pdf")
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Ordem de serviço não encontrada"
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erro interno do servidor"
            )
    })
    @GetMapping("/{id}/pdf")
    ResponseEntity<byte[]> generateOsPdf(
            @Parameter(description = "ID único da ordem de serviço")
            @PathVariable Long id);
}