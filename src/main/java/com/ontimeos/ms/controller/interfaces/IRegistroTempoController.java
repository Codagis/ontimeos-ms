package com.ontimeos.ms.controller.interfaces;

import com.ontimeos.ms.dto.RegistroTempoRequestDTO;
import com.ontimeos.ms.dto.RegistroTempoResponseDTO;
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

@Tag(name = "Registros de Tempo", description = "Gerenciamento de registros de tempo trabalhado em ordens de serviço")
@SecurityRequirement(name = "bearerAuth")
public interface IRegistroTempoController {
    
    @Operation(
            summary = "Listar registros de tempo da OS",
            description = "Retorna uma lista de todos os registros de tempo de uma ordem de serviço específica"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de registros de tempo retornada com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = RegistroTempoResponseDTO.class),
                            examples = @ExampleObject(
                                    name = "Lista de registros de tempo",
                                    value = """
                                            [
                                                {
                                                    "id": 1,
                                                    "ordemServicoId": 1,
                                                    "tecnicoId": 1,
                                                    "tecnicoNome": "João Silva",
                                                    "dataInicio": "2024-01-15T08:00:00",
                                                    "dataFim": "2024-01-15T12:00:00",
                                                    "tempoTrabalhado": 4.0,
                                                    "observacoes": "Manutenção preventiva realizada"
                                                }
                                            ]
                                            """
                            )
                    )
            )
    })
    @GetMapping
    ResponseEntity<List<RegistroTempoResponseDTO>> getRegistrosTempoByOrdemServico(
            @Parameter(description = "ID único da ordem de serviço")
            @PathVariable Long osId);
    
    @Operation(
            summary = "Buscar registro de tempo por ID",
            description = "Retorna os dados de um registro de tempo específico"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Registro de tempo encontrado com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = RegistroTempoResponseDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Registro de tempo não encontrado"
            )
    })
    @GetMapping("/{id}")
    ResponseEntity<RegistroTempoResponseDTO> getRegistroTempoById(
            @Parameter(description = "ID único da ordem de serviço")
            @PathVariable Long osId,
            @Parameter(description = "ID único do registro de tempo")
            @PathVariable Long id);
    
    @Operation(
            summary = "Iniciar registro de tempo",
            description = "Inicia um novo registro de tempo para a ordem de serviço especificada"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Registro de tempo iniciado com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = RegistroTempoResponseDTO.class)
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
    @PostMapping("/iniciar")
    ResponseEntity<RegistroTempoResponseDTO> iniciarRegistroTempo(
            @Parameter(description = "ID único da ordem de serviço")
            @PathVariable Long osId,
            @RequestBody RegistroTempoRequestDTO registroTempoRequestDTO);
    
    @Operation(
            summary = "Finalizar registro de tempo",
            description = "Finaliza um registro de tempo em andamento"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Registro de tempo finalizado com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = RegistroTempoResponseDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Registro de tempo não encontrado"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Registro de tempo já finalizado"
            )
    })
    @PutMapping("/{id}/finalizar")
    ResponseEntity<RegistroTempoResponseDTO> finalizarRegistroTempo(
            @Parameter(description = "ID único da ordem de serviço")
            @PathVariable Long osId,
            @Parameter(description = "ID único do registro de tempo")
            @PathVariable Long id);
    
    @Operation(
            summary = "Excluir registro de tempo",
            description = "Remove um registro de tempo específico"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "204",
                    description = "Registro de tempo excluído com sucesso"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Registro de tempo não encontrado"
            )
    })
    @DeleteMapping("/{id}")
    ResponseEntity<Void> deleteRegistroTempo(
            @Parameter(description = "ID único da ordem de serviço")
            @PathVariable Long osId,
            @Parameter(description = "ID único do registro de tempo")
            @PathVariable Long id);
}