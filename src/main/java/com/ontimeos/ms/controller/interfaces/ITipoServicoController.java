package com.ontimeos.ms.controller.interfaces;

import com.ontimeos.ms.dto.TipoServicoRequestDTO;
import com.ontimeos.ms.dto.TipoServicoResponseDTO;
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

@Tag(name = "Tipos de Serviço", description = "Gerenciamento de tipos de serviços disponíveis")
@SecurityRequirement(name = "bearerAuth")
public interface ITipoServicoController {
    
    @Operation(
            summary = "Listar tipos de serviço",
            description = "Retorna uma lista de todos os tipos de serviço disponíveis"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de tipos de serviço retornada com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = TipoServicoResponseDTO.class)
                    )
            )
    })
    @GetMapping
    ResponseEntity<List<TipoServicoResponseDTO>> getAllTiposServico();
    
    @Operation(
            summary = "Buscar tipo de serviço por ID",
            description = "Retorna os dados de um tipo de serviço específico"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Tipo de serviço encontrado com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = TipoServicoResponseDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Tipo de serviço não encontrado"
            )
    })
    @GetMapping("/{id}")
    ResponseEntity<TipoServicoResponseDTO> getTipoServicoById(
            @Parameter(description = "ID único do tipo de serviço")
            @PathVariable Long id);
    
    @Operation(
            summary = "Criar novo tipo de serviço",
            description = "Cadastra um novo tipo de serviço no sistema"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Tipo de serviço criado com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = TipoServicoResponseDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Dados inválidos fornecidos"
            )
    })
    @PostMapping
    ResponseEntity<TipoServicoResponseDTO> createTipoServico(
            @RequestBody TipoServicoRequestDTO tipoServicoRequestDTO);
    
    @Operation(
            summary = "Atualizar tipo de serviço",
            description = "Atualiza os dados de um tipo de serviço existente"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Tipo de serviço atualizado com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = TipoServicoResponseDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Tipo de serviço não encontrado"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Dados inválidos fornecidos"
            )
    })
    @PutMapping("/{id}")
    ResponseEntity<TipoServicoResponseDTO> updateTipoServico(
            @Parameter(description = "ID único do tipo de serviço")
            @PathVariable Long id,
            @RequestBody TipoServicoRequestDTO tipoServicoRequestDTO);
    
    @Operation(
            summary = "Excluir tipo de serviço",
            description = "Remove um tipo de serviço do sistema"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "204",
                    description = "Tipo de serviço excluído com sucesso"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Tipo de serviço não encontrado"
            )
    })
    @DeleteMapping("/{id}")
    ResponseEntity<Void> deleteTipoServico(
            @Parameter(description = "ID único do tipo de serviço")
            @PathVariable Long id);
    
    @Operation(
            summary = "Buscar tipos de serviço por categoria",
            description = "Retorna uma lista de tipos de serviço de uma categoria específica"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de tipos de serviço retornada com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = TipoServicoResponseDTO.class)
                    )
            )
    })
    @GetMapping("/categoria/{categoria}")
    ResponseEntity<List<TipoServicoResponseDTO>> getTiposServicoByCategoria(
            @Parameter(description = "Categoria dos tipos de serviço")
            @PathVariable String categoria);
    
    @Operation(
            summary = "Listar tipos de serviço ativos",
            description = "Retorna uma lista de todos os tipos de serviço ativos"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de tipos de serviço ativos retornada com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = TipoServicoResponseDTO.class)
                    )
            )
    })
    @GetMapping("/ativos")
    ResponseEntity<List<TipoServicoResponseDTO>> getTiposServicoAtivos();
    
    @Operation(
            summary = "Listar tipos de serviço inativos",
            description = "Retorna uma lista de todos os tipos de serviço inativos"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de tipos de serviço inativos retornada com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = TipoServicoResponseDTO.class)
                    )
            )
    })
    @GetMapping("/inativos")
    ResponseEntity<List<TipoServicoResponseDTO>> getTiposServicoInativos();
    
    @Operation(
            summary = "Listar categorias",
            description = "Retorna uma lista de todas as categorias de tipos de serviço"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de categorias retornada com sucesso"
            )
    })
    @GetMapping("/categorias")
    ResponseEntity<List<String>> getAllCategorias();
    
    @Operation(
            summary = "Ativar tipo de serviço",
            description = "Ativa um tipo de serviço específico"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Tipo de serviço ativado com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = TipoServicoResponseDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Tipo de serviço não encontrado"
            )
    })
    @PatchMapping("/{id}/ativar")
    ResponseEntity<TipoServicoResponseDTO> ativarTipoServico(
            @Parameter(description = "ID único do tipo de serviço")
            @PathVariable Long id);
    
    @Operation(
            summary = "Inativar tipo de serviço",
            description = "Inativa um tipo de serviço específico"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Tipo de serviço inativado com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = TipoServicoResponseDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Tipo de serviço não encontrado"
            )
    })
    @PatchMapping("/{id}/inativar")
    ResponseEntity<TipoServicoResponseDTO> inativarTipoServico(
            @Parameter(description = "ID único do tipo de serviço")
            @PathVariable Long id);
}