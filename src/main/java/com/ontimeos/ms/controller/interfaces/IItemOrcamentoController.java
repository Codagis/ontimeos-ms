package com.ontimeos.ms.controller.interfaces;

import com.ontimeos.ms.dto.ItemOrcamentoRequestDTO;
import com.ontimeos.ms.dto.ItemOrcamentoResponseDTO;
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

@Tag(name = "Itens de Orçamento", description = "Gerenciamento de itens específicos de cada orçamento")
@SecurityRequirement(name = "bearerAuth")
public interface IItemOrcamentoController {
    
    @Operation(
            summary = "Listar itens do orçamento",
            description = "Retorna uma lista de todos os itens de um orçamento específico"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de itens do orçamento retornada com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ItemOrcamentoResponseDTO.class),
                            examples = @ExampleObject(
                                    name = "Lista de itens do orçamento",
                                    value = """
                                            [
                                                {
                                                    "id": 1,
                                                    "orcamentoId": 1,
                                                    "pecaMaterialId": 1,
                                                    "pecaMaterialNome": "Parafuso M6x20",
                                                    "quantidade": 10,
                                                    "precoUnitario": 0.50,
                                                    "precoTotal": 5.00,
                                                    "observacoes": "Parafusos para fixação da estrutura"
                                                }
                                            ]
                                            """
                            )
                    )
            )
    })
    @GetMapping
    ResponseEntity<List<ItemOrcamentoResponseDTO>> getItensByOrcamento(
            @Parameter(description = "ID único do orçamento")
            @PathVariable Long orcamentoId);
    
    @Operation(
            summary = "Buscar item do orçamento por ID",
            description = "Retorna os dados de um item específico do orçamento"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Item do orçamento encontrado com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ItemOrcamentoResponseDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Item do orçamento não encontrado"
            )
    })
    @GetMapping("/{id}")
    ResponseEntity<ItemOrcamentoResponseDTO> getItemOrcamentoById(
            @Parameter(description = "ID único do orçamento")
            @PathVariable Long orcamentoId,
            @Parameter(description = "ID único do item do orçamento")
            @PathVariable Long id);
    
    @Operation(
            summary = "Criar novo item do orçamento",
            description = "Adiciona um novo item ao orçamento especificado"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Item do orçamento criado com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ItemOrcamentoResponseDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Dados inválidos fornecidos"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Orçamento não encontrado"
            )
    })
    @PostMapping
    ResponseEntity<ItemOrcamentoResponseDTO> createItemOrcamento(
            @Parameter(description = "ID único do orçamento")
            @PathVariable Long orcamentoId,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Dados do item do orçamento a ser criado",
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ItemOrcamentoRequestDTO.class)
                    )
            )
            @RequestBody ItemOrcamentoRequestDTO itemOrcamentoRequestDTO);
    
    @Operation(
            summary = "Atualizar item do orçamento",
            description = "Atualiza os dados de um item específico do orçamento"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Item do orçamento atualizado com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ItemOrcamentoResponseDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Item do orçamento não encontrado"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Dados inválidos fornecidos"
            )
    })
    @PutMapping("/{id}")
    ResponseEntity<ItemOrcamentoResponseDTO> updateItemOrcamento(
            @Parameter(description = "ID único do orçamento")
            @PathVariable Long orcamentoId,
            @Parameter(description = "ID único do item do orçamento")
            @PathVariable Long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Dados atualizados do item do orçamento",
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ItemOrcamentoRequestDTO.class)
                    )
            )
            @RequestBody ItemOrcamentoRequestDTO itemOrcamentoRequestDTO);
    
    @Operation(
            summary = "Excluir item do orçamento",
            description = "Remove um item específico do orçamento"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "204",
                    description = "Item do orçamento excluído com sucesso"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Item do orçamento não encontrado"
            )
    })
    @DeleteMapping("/{id}")
    ResponseEntity<Void> deleteItemOrcamento(
            @Parameter(description = "ID único do orçamento")
            @PathVariable Long orcamentoId,
            @Parameter(description = "ID único do item do orçamento")
            @PathVariable Long id);
}