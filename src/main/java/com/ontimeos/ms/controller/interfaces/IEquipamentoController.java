package com.ontimeos.ms.controller.interfaces;

import com.ontimeos.ms.dto.EquipamentoRequestDTO;
import com.ontimeos.ms.dto.EquipamentoResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Equipamentos", description = "Gerenciamento de equipamentos dos clientes")
@SecurityRequirement(name = "bearerAuth")
public interface IEquipamentoController {
    
    @Operation(
            summary = "Listar equipamentos",
            description = "Retorna uma lista de equipamentos com opções de filtro por cliente e termo de busca"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de equipamentos retornada com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = EquipamentoResponseDTO.class)
                    )
            )
    })
    @GetMapping
    ResponseEntity<List<EquipamentoResponseDTO>> getAllEquipamentos(
            @Parameter(description = "ID do cliente para filtrar equipamentos")
            @RequestParam(required = false) Long clienteId,
            @Parameter(description = "Termo de busca para filtrar equipamentos")
            @RequestParam(required = false) String searchTerm);
    
    @Operation(
            summary = "Buscar equipamento por ID",
            description = "Retorna os dados de um equipamento específico"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Equipamento encontrado com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = EquipamentoResponseDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Equipamento não encontrado"
            )
    })
    @GetMapping("/{id}")
    ResponseEntity<EquipamentoResponseDTO> getEquipamentoById(
            @Parameter(description = "ID único do equipamento")
            @PathVariable Long id);
    
    @Operation(
            summary = "Criar novo equipamento",
            description = "Cadastra um novo equipamento no sistema"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Equipamento criado com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = EquipamentoResponseDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Dados inválidos fornecidos"
            )
    })
    @PostMapping
    ResponseEntity<EquipamentoResponseDTO> createEquipamento(
            @RequestBody EquipamentoRequestDTO equipamentoRequestDTO,
            Authentication authentication);
    
    @Operation(
            summary = "Atualizar equipamento",
            description = "Atualiza os dados de um equipamento existente"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Equipamento atualizado com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = EquipamentoResponseDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Equipamento não encontrado"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Dados inválidos fornecidos"
            )
    })
    @PutMapping("/{id}")
    ResponseEntity<EquipamentoResponseDTO> updateEquipamento(
            @Parameter(description = "ID único do equipamento")
            @PathVariable Long id,
            @RequestBody EquipamentoRequestDTO equipamentoRequestDTO,
            Authentication authentication);
    
    @Operation(
            summary = "Excluir equipamento",
            description = "Remove um equipamento do sistema"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "204",
                    description = "Equipamento excluído com sucesso"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Equipamento não encontrado"
            )
    })
    @DeleteMapping("/{id}")
    ResponseEntity<Void> deleteEquipamento(
            @Parameter(description = "ID único do equipamento")
            @PathVariable Long id);
    
    @Operation(
            summary = "Buscar equipamentos por tipo",
            description = "Retorna uma lista de equipamentos de um tipo específico"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de equipamentos retornada com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = EquipamentoResponseDTO.class)
                    )
            )
    })
    @GetMapping("/tipo/{tipo}")
    ResponseEntity<List<EquipamentoResponseDTO>> getEquipamentosByTipo(
            @Parameter(description = "Tipo dos equipamentos")
            @PathVariable String tipo);
    
    @Operation(
            summary = "Listar tipos de equipamentos",
            description = "Retorna uma lista de todos os tipos de equipamentos cadastrados"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de tipos retornada com sucesso"
            )
    })
    @GetMapping("/tipos")
    ResponseEntity<List<String>> getAllTipos();
    
    @Operation(
            summary = "Contar equipamentos por cliente",
            description = "Retorna a quantidade de equipamentos de um cliente específico"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Contagem retornada com sucesso"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Cliente não encontrado"
            )
    })
    @GetMapping("/cliente/{clienteId}/count")
    ResponseEntity<Long> getEquipamentosCountByClienteId(
            @Parameter(description = "ID do cliente")
            @PathVariable Long clienteId);
    
    @Operation(
            summary = "Buscar equipamento por número de série/chassi",
            description = "Retorna um equipamento específico pelo seu número de série ou chassi"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Equipamento encontrado com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = EquipamentoResponseDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Equipamento não encontrado"
            )
    })
    @GetMapping("/numero-serie/{numeroSerieChassi}")
    ResponseEntity<EquipamentoResponseDTO> getEquipamentoByNumeroSerieChassi(
            @Parameter(description = "Número de série ou chassi do equipamento")
            @PathVariable String numeroSerieChassi);
}