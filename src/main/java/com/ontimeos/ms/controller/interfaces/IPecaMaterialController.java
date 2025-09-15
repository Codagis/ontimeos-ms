package com.ontimeos.ms.controller.interfaces;

import com.ontimeos.ms.dto.PecaMaterialRequestDTO;
import com.ontimeos.ms.dto.PecaMaterialResponseDTO;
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

@Tag(name = "Peças e Materiais", description = "Gerenciamento de peças e materiais utilizados nos serviços")
@SecurityRequirement(name = "bearerAuth")
public interface IPecaMaterialController {
    
    @Operation(
            summary = "Listar peças e materiais",
            description = "Retorna uma lista de todas as peças e materiais cadastrados no sistema"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de peças e materiais retornada com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = PecaMaterialResponseDTO.class),
                            examples = @ExampleObject(
                                    name = "Lista de peças e materiais",
                                    value = """
                                            [
                                                {
                                                    "id": 1,
                                                    "nome": "Parafuso M6x20",
                                                    "descricao": "Parafuso metálico com rosca métrica",
                                                    "categoria": "FIXACAO",
                                                    "precoUnitario": 0.50,
                                                    "unidade": "UNIDADE",
                                                    "estoqueAtual": 100,
                                                    "estoqueMinimo": 10,
                                                    "fornecedor": "Fornecedor ABC",
                                                    "codigoFornecedor": "PAR-M6-20",
                                                    "dataCadastro": "2024-01-15T10:30:00"
                                                }
                                            ]
                                            """
                            )
                    )
            )
    })
    @GetMapping
    ResponseEntity<List<PecaMaterialResponseDTO>> getAllPecasMateriais();
    
    @Operation(
            summary = "Buscar peça/material por ID",
            description = "Retorna os dados de uma peça ou material específico"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Peça/material encontrado com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = PecaMaterialResponseDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Peça/material não encontrado"
            )
    })
    @GetMapping("/{id}")
    ResponseEntity<PecaMaterialResponseDTO> getPecaMaterialById(
            @Parameter(description = "ID único da peça/material")
            @PathVariable Long id);
    
    @Operation(
            summary = "Criar nova peça/material",
            description = "Cadastra uma nova peça ou material no sistema"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Peça/material criado com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = PecaMaterialResponseDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Dados inválidos fornecidos"
            )
    })
    @PostMapping
    ResponseEntity<PecaMaterialResponseDTO> createPecaMaterial(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Dados da peça/material a ser criado",
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = PecaMaterialRequestDTO.class)
                    )
            )
            @RequestBody PecaMaterialRequestDTO pecaMaterialRequestDTO);
    
    @Operation(
            summary = "Atualizar peça/material",
            description = "Atualiza os dados de uma peça ou material existente"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Peça/material atualizada com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = PecaMaterialResponseDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Peça/material não encontrado"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Dados inválidos fornecidos"
            )
    })
    @PutMapping("/{id}")
    ResponseEntity<PecaMaterialResponseDTO> updatePecaMaterial(
            @Parameter(description = "ID único da peça/material")
            @PathVariable Long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Dados atualizados da peça/material",
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = PecaMaterialRequestDTO.class)
                    )
            )
            @RequestBody PecaMaterialRequestDTO pecaMaterialRequestDTO);
    
    @Operation(
            summary = "Excluir peça/material",
            description = "Remove uma peça ou material do sistema"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "204",
                    description = "Peça/material excluído com sucesso"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Peça/material não encontrado"
            )
    })
    @DeleteMapping("/{id}")
    ResponseEntity<Void> deletePecaMaterial(
            @Parameter(description = "ID único da peça/material")
            @PathVariable Long id);
}