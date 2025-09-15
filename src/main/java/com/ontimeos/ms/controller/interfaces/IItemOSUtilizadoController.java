package com.ontimeos.ms.controller.interfaces;

import com.ontimeos.ms.dto.ItemOSUtilizadoRequestDTO;
import com.ontimeos.ms.dto.ItemOSUtilizadoResponseDTO;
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

@Tag(name = "Itens Utilizados na OS", description = "Gerenciamento de peças e materiais utilizados em ordens de serviço")
@SecurityRequirement(name = "bearerAuth")
public interface IItemOSUtilizadoController {
    
    @Operation(
            summary = "Listar itens utilizados na OS",
            description = "Retorna uma lista de todos os itens utilizados em uma ordem de serviço específica"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de itens utilizados retornada com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ItemOSUtilizadoResponseDTO.class),
                            examples = @ExampleObject(
                                    name = "Lista de itens utilizados",
                                    value = """
                                            [
                                                {
                                                    "id": 1,
                                                    "ordemServicoId": 1,
                                                    "pecaMaterialId": 1,
                                                    "pecaMaterialNome": "Parafuso M6x20",
                                                    "quantidadeUtilizada": 5,
                                                    "precoUnitario": 0.50,
                                                    "precoTotal": 2.50,
                                                    "observacoes": "Utilizado para fixação da estrutura principal"
                                                }
                                            ]
                                            """
                            )
                    )
            )
    })
    @GetMapping
    ResponseEntity<List<ItemOSUtilizadoResponseDTO>> getItensUtilizadosByOrdemServico(
            @Parameter(description = "ID único da ordem de serviço")
            @PathVariable Long osId);
    
    @Operation(
            summary = "Buscar item utilizado por ID",
            description = "Retorna os dados de um item específico utilizado na ordem de serviço"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Item utilizado encontrado com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ItemOSUtilizadoResponseDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Item utilizado não encontrado"
            )
    })
    @GetMapping("/{id}")
    ResponseEntity<ItemOSUtilizadoResponseDTO> getItemOSUtilizadoById(
            @Parameter(description = "ID único da ordem de serviço")
            @PathVariable Long osId,
            @Parameter(description = "ID único do item utilizado")
            @PathVariable Long id);
    
    @Operation(
            summary = "Criar novo item utilizado",
            description = "Adiciona um novo item utilizado à ordem de serviço especificada"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Item utilizado criado com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ItemOSUtilizadoResponseDTO.class)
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
    @PostMapping
    ResponseEntity<ItemOSUtilizadoResponseDTO> createItemOSUtilizado(
            @Parameter(description = "ID único da ordem de serviço")
            @PathVariable Long osId,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Dados do item utilizado a ser criado",
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ItemOSUtilizadoRequestDTO.class)
                    )
            )
            @RequestBody ItemOSUtilizadoRequestDTO itemOSUtilizadoRequestDTO);
    
    @Operation(
            summary = "Atualizar item utilizado",
            description = "Atualiza os dados de um item específico utilizado na ordem de serviço"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Item utilizado atualizado com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ItemOSUtilizadoResponseDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Item utilizado não encontrado"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Dados inválidos fornecidos"
            )
    })
    @PutMapping("/{id}")
    ResponseEntity<ItemOSUtilizadoResponseDTO> updateItemOSUtilizado(
            @Parameter(description = "ID único da ordem de serviço")
            @PathVariable Long osId,
            @Parameter(description = "ID único do item utilizado")
            @PathVariable Long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Dados atualizados do item utilizado",
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ItemOSUtilizadoRequestDTO.class)
                    )
            )
            @RequestBody ItemOSUtilizadoRequestDTO itemOSUtilizadoRequestDTO);
    
    @Operation(
            summary = "Excluir item utilizado",
            description = "Remove um item específico utilizado da ordem de serviço"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "204",
                    description = "Item utilizado excluído com sucesso"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Item utilizado não encontrado"
            )
    })
    @DeleteMapping("/{id}")
    ResponseEntity<Void> deleteItemOSUtilizado(
            @Parameter(description = "ID único da ordem de serviço")
            @PathVariable Long osId,
            @Parameter(description = "ID único do item utilizado")
            @PathVariable Long id);
}