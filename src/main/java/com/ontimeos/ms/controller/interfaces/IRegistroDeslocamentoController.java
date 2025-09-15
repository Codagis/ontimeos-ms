package com.ontimeos.ms.controller.interfaces;

import com.ontimeos.ms.dto.RegistroDeslocamentoRequestDTO;
import com.ontimeos.ms.dto.RegistroDeslocamentoResponseDTO;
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

@Tag(name = "Registros de Deslocamento", description = "Gerenciamento de registros de deslocamento dos técnicos")
@SecurityRequirement(name = "bearerAuth")
public interface IRegistroDeslocamentoController {
	
	@Operation(
			summary = "Listar registros de deslocamento da OS",
			description = "Retorna uma lista de todos os registros de deslocamento de uma ordem de serviço específica"
	)
	@ApiResponses(value = {
			@ApiResponse(
					responseCode = "200",
					description = "Lista de registros de deslocamento retornada com sucesso",
					content = @Content(
							mediaType = "application/json",
							schema = @Schema(implementation = RegistroDeslocamentoResponseDTO.class),
							examples = @ExampleObject(
									name = "Lista de registros de deslocamento",
									value = """
											[
											    {
											        "id": 1,
											        "ordemServicoId": 1,
											        "tecnicoId": 1,
											        "tecnicoNome": "João Silva",
											        "dataHoraInicio": "2024-01-15T08:00:00",
											        "dataHoraFim": "2024-01-15T09:30:00",
											        "localOrigem": "Escritório Central",
											        "localDestino": "Cliente ABC - Rua das Flores, 123",
											        "distanciaKm": 15.5,
											        "observacoes": "Deslocamento para atendimento de emergência"
											    }
											]
											"""
							)
					)
			)
	})
	@GetMapping
	ResponseEntity<List<RegistroDeslocamentoResponseDTO>> getRegistrosDeslocamentoByOrdemServico(
			@Parameter(description = "ID único da ordem de serviço")
			@PathVariable Long osId);
	
	@Operation(
			summary = "Buscar registro de deslocamento por ID",
			description = "Retorna os dados de um registro de deslocamento específico"
	)
	@ApiResponses(value = {
			@ApiResponse(
					responseCode = "200",
					description = "Registro de deslocamento encontrado com sucesso",
					content = @Content(
							mediaType = "application/json",
							schema = @Schema(implementation = RegistroDeslocamentoResponseDTO.class)
					)
			),
			@ApiResponse(
					responseCode = "404",
					description = "Registro de deslocamento não encontrado"
			)
	})
	@GetMapping("/{id}")
	ResponseEntity<RegistroDeslocamentoResponseDTO> getRegistroDeslocamentoById(
			@Parameter(description = "ID único da ordem de serviço")
			@PathVariable Long osId,
			@Parameter(description = "ID único do registro de deslocamento")
			@PathVariable Long id);
	
	@Operation(
			summary = "Criar novo registro de deslocamento",
			description = "Adiciona um novo registro de deslocamento à ordem de serviço especificada"
	)
	@ApiResponses(value = {
			@ApiResponse(
					responseCode = "201",
					description = "Registro de deslocamento criado com sucesso",
					content = @Content(
							mediaType = "application/json",
							schema = @Schema(implementation = RegistroDeslocamentoResponseDTO.class)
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
	ResponseEntity<RegistroDeslocamentoResponseDTO> createRegistroDeslocamento(
			@Parameter(description = "ID único da ordem de serviço")
			@PathVariable Long osId,
		@RequestBody RegistroDeslocamentoRequestDTO registroDeslocamentoRequestDTO);
	
	@Operation(
			summary = "Atualizar registro de deslocamento",
			description = "Atualiza os dados de um registro de deslocamento específico"
	)
	@ApiResponses(value = {
			@ApiResponse(
					responseCode = "200",
					description = "Registro de deslocamento atualizado com sucesso",
					content = @Content(
							mediaType = "application/json",
							schema = @Schema(implementation = RegistroDeslocamentoResponseDTO.class)
					)
			),
			@ApiResponse(
					responseCode = "404",
					description = "Registro de deslocamento não encontrado"
			),
			@ApiResponse(
					responseCode = "400",
					description = "Dados inválidos fornecidos"
			)
	})
	@PutMapping("/{id}")
	ResponseEntity<RegistroDeslocamentoResponseDTO> updateRegistroDeslocamento(
			@Parameter(description = "ID único da ordem de serviço")
			@PathVariable Long osId,
			@Parameter(description = "ID único do registro de deslocamento")
			@PathVariable Long id,
		@RequestBody RegistroDeslocamentoRequestDTO registroDeslocamentoRequestDTO);
	
	@Operation(
			summary = "Excluir registro de deslocamento",
			description = "Remove um registro de deslocamento específico"
	)
	@ApiResponses(value = {
			@ApiResponse(
					responseCode = "204",
					description = "Registro de deslocamento excluído com sucesso"
			),
			@ApiResponse(
					responseCode = "404",
					description = "Registro de deslocamento não encontrado"
			)
	})
	@DeleteMapping("/{id}")
	ResponseEntity<Void> deleteRegistroDeslocamento(
			@Parameter(description = "ID único da ordem de serviço")
			@PathVariable Long osId,
			@Parameter(description = "ID único do registro de deslocamento")
			@PathVariable Long id);
}