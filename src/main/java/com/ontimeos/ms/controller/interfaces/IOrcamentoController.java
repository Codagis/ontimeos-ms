package com.ontimeos.ms.controller.interfaces;

import com.ontimeos.ms.dto.OrcamentoRequestDTO;
import com.ontimeos.ms.dto.OrcamentoResponseDTO;
import com.ontimeos.ms.enumerator.StatusOrcamento;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Orçamentos", description = "Gerenciamento de orçamentos e cotações")
@SecurityRequirement(name = "bearerAuth")
public interface IOrcamentoController {
    
    @Operation(
            summary = "Listar orçamentos",
            description = "Retorna uma lista de orçamentos com opções de filtro por cliente, status, ordem de serviço e termo de busca"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de orçamentos retornada com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = OrcamentoResponseDTO.class)
                    )
            )
    })
    @GetMapping
    ResponseEntity<List<OrcamentoResponseDTO>> getAllOrcamentos(
            @Parameter(description = "ID do cliente para filtrar orçamentos")
            @RequestParam(required = false) Long clienteId,
            @Parameter(description = "Status do orçamento para filtrar")
            @RequestParam(required = false) StatusOrcamento status,
            @Parameter(description = "ID da ordem de serviço origem para filtrar")
            @RequestParam(required = false) Long ordemServicoOrigemId,
            @Parameter(description = "Termo de busca para filtrar orçamentos")
            @RequestParam(required = false) String searchTerm);
    
    @Operation(
            summary = "Buscar orçamento por ID",
            description = "Retorna os dados de um orçamento específico"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Orçamento encontrado com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = OrcamentoResponseDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Orçamento não encontrado"
            )
    })
    @GetMapping("/{id}")
    ResponseEntity<OrcamentoResponseDTO> getOrcamentoById(
            @Parameter(description = "ID único do orçamento")
            @PathVariable Long id);
    
    @Operation(
            summary = "Criar novo orçamento",
            description = "Cadastra um novo orçamento no sistema"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Orçamento criado com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = OrcamentoResponseDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Dados inválidos fornecidos"
            )
    })
    @PostMapping
    ResponseEntity<OrcamentoResponseDTO> createOrcamento(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Dados do orçamento a ser criado",
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = OrcamentoRequestDTO.class)
                    )
            )
            @RequestBody OrcamentoRequestDTO orcamentoRequestDTO);
    
    @Operation(
            summary = "Atualizar orçamento",
            description = "Atualiza os dados de um orçamento existente"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Orçamento atualizado com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = OrcamentoResponseDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Orçamento não encontrado"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Dados inválidos fornecidos"
            )
    })
    @PutMapping("/{id}")
    ResponseEntity<OrcamentoResponseDTO> updateOrcamento(
            @Parameter(description = "ID único do orçamento")
            @PathVariable Long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Dados atualizados do orçamento",
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = OrcamentoRequestDTO.class)
                    )
            )
            @RequestBody OrcamentoRequestDTO orcamentoRequestDTO);
    
    @Operation(
            summary = "Excluir orçamento",
            description = "Remove um orçamento do sistema"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "204",
                    description = "Orçamento excluído com sucesso"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Orçamento não encontrado"
            )
    })
    @DeleteMapping("/{id}")
    ResponseEntity<Void> deleteOrcamento(
            @Parameter(description = "ID único do orçamento")
            @PathVariable Long id);
    
    @Operation(
            summary = "Gerar PDF do orçamento",
            description = "Gera e retorna um relatório em PDF do orçamento"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "PDF gerado com sucesso",
                    content = @Content(mediaType = "application/pdf")
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Orçamento não encontrado"
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erro interno do servidor"
            )
    })
    @GetMapping("/{id}/pdf")
    ResponseEntity<byte[]> generateOrcamentoPdf(
            @Parameter(description = "ID único do orçamento")
            @PathVariable Long id);
}