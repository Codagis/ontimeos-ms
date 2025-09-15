package com.ontimeos.ms.controller.interfaces;

import com.ontimeos.ms.dto.EmpresaRequestDTO;
import com.ontimeos.ms.dto.EmpresaResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Empresas", description = "Gerenciamento de empresas do sistema whitelabel")
@SecurityRequirement(name = "bearerAuth")
public interface IEmpresaController {
	
	@Operation(
			summary = "Listar empresas",
			description = "Retorna uma lista paginada de empresas com opções de filtro"
	)
	@ApiResponses(value = {
			@ApiResponse(
					responseCode = "200",
					description = "Lista de empresas retornada com sucesso",
					content = @Content(
							mediaType = "application/json",
							schema = @Schema(implementation = EmpresaResponseDTO.class),
							examples = @ExampleObject(
									name = "Lista de empresas",
									value = """
											{
											    "content": [
											        {
											            "id": 1,
											            "razaoSocial": "Empresa ABC Ltda",
											            "nomeFantasia": "ABC Tech",
											            "cnpj": "12.345.678/0001-95",
											            "email": "contato@abctech.com",
											            "telefonePrincipal": "(11) 99999-9999",
											            "cidade": "São Paulo",
											            "estado": "SP",
											            "corPrimaria": "#1976d2",
											            "tituloSistema": "ABC Tech OS",
											            "ativo": true
											        }
											    ],
											    "totalElements": 1,
											    "totalPages": 1
											}
											"""
							)
					)
			)
	})
	@GetMapping
	ResponseEntity<Page<EmpresaResponseDTO>> listarEmpresas(
			@Parameter(description = "Filtrar por nome fantasia")
			@RequestParam(required = false) String nomeFantasia,
			@Parameter(description = "Filtrar por razão social")
			@RequestParam(required = false) String razaoSocial,
			@Parameter(description = "Filtrar por CNPJ")
			@RequestParam(required = false) String cnpj,
			@Parameter(description = "Filtrar por cidade")
			@RequestParam(required = false) String cidade,
			@Parameter(description = "Filtrar por estado")
			@RequestParam(required = false) String estado,
			@Parameter(description = "Filtrar por status ativo")
			@RequestParam(required = false) Boolean ativo,
			@Parameter(description = "Número da página (0-based)")
			@RequestParam(defaultValue = "0") int page,
			@Parameter(description = "Tamanho da página")
			@RequestParam(defaultValue = "10") int size,
			@Parameter(description = "Campo para ordenação")
			@RequestParam(defaultValue = "nomeFantasia") String sort,
			@Parameter(description = "Direção da ordenação (asc/desc)")
			@RequestParam(defaultValue = "asc") String direction);
	
	@Operation(
			summary = "Buscar empresa por ID",
			description = "Retorna os dados de uma empresa específica pelo seu ID"
	)
	@ApiResponses(value = {
			@ApiResponse(
					responseCode = "200",
					description = "Empresa encontrada com sucesso",
					content = @Content(
							mediaType = "application/json",
							schema = @Schema(implementation = EmpresaResponseDTO.class)
					)
			),
			@ApiResponse(
					responseCode = "404",
					description = "Empresa não encontrada"
			)
	})
	@GetMapping("/{id}")
	ResponseEntity<EmpresaResponseDTO> buscarEmpresaPorId(
			@Parameter(description = "ID único da empresa")
			@PathVariable Long id);
	
	@Operation(
			summary = "Criar nova empresa",
			description = "Cadastra uma nova empresa no sistema whitelabel"
	)
	@ApiResponses(value = {
			@ApiResponse(
					responseCode = "201",
					description = "Empresa criada com sucesso",
					content = @Content(
							mediaType = "application/json",
							schema = @Schema(implementation = EmpresaResponseDTO.class)
					)
			),
			@ApiResponse(
					responseCode = "400",
					description = "Dados inválidos fornecidos"
			)
	})
	@PostMapping
	ResponseEntity<EmpresaResponseDTO> criarEmpresa(
			@RequestBody EmpresaRequestDTO empresaRequestDTO);
	
	@Operation(
			summary = "Atualizar empresa",
			description = "Atualiza os dados de uma empresa existente"
	)
	@ApiResponses(value = {
			@ApiResponse(
					responseCode = "200",
					description = "Empresa atualizada com sucesso",
					content = @Content(
							mediaType = "application/json",
							schema = @Schema(implementation = EmpresaResponseDTO.class)
					)
			),
			@ApiResponse(
					responseCode = "404",
					description = "Empresa não encontrada"
			),
			@ApiResponse(
					responseCode = "400",
					description = "Dados inválidos fornecidos"
			)
	})
	@PutMapping("/{id}")
	ResponseEntity<EmpresaResponseDTO> atualizarEmpresa(
			@Parameter(description = "ID único da empresa")
			@PathVariable Long id,
			@RequestBody EmpresaRequestDTO empresaRequestDTO);
	
	@Operation(
			summary = "Excluir empresa",
			description = "Remove uma empresa do sistema (soft delete)"
	)
	@ApiResponses(value = {
			@ApiResponse(
					responseCode = "204",
					description = "Empresa excluída com sucesso"
			),
			@ApiResponse(
					responseCode = "404",
					description = "Empresa não encontrada"
			),
			@ApiResponse(
					responseCode = "400",
					description = "Empresa possui usuários vinculados"
			)
	})
	@DeleteMapping("/{id}")
	ResponseEntity<Void> removerEmpresa(
			@Parameter(description = "ID único da empresa")
			@PathVariable Long id);
	
	@Operation(
			summary = "Buscar empresa por CNPJ",
			description = "Retorna uma empresa específica pelo seu CNPJ"
	)
	@ApiResponses(value = {
			@ApiResponse(
					responseCode = "200",
					description = "Empresa encontrada com sucesso",
					content = @Content(
							mediaType = "application/json",
							schema = @Schema(implementation = EmpresaResponseDTO.class)
					)
			),
			@ApiResponse(
					responseCode = "404",
					description = "Empresa não encontrada"
			)
	})
	@GetMapping("/cnpj/{cnpj}")
	ResponseEntity<EmpresaResponseDTO> buscarEmpresaPorCnpj(
			@Parameter(description = "CNPJ da empresa (apenas números)")
			@PathVariable String cnpj);
	
	@Operation(
			summary = "Buscar empresa por email",
			description = "Retorna uma empresa específica pelo seu email"
	)
	@ApiResponses(value = {
			@ApiResponse(
					responseCode = "200",
					description = "Empresa encontrada com sucesso",
					content = @Content(
							mediaType = "application/json",
							schema = @Schema(implementation = EmpresaResponseDTO.class)
					)
			),
			@ApiResponse(
					responseCode = "404",
					description = "Empresa não encontrada"
			)
	})
	@GetMapping("/email/{email}")
	ResponseEntity<EmpresaResponseDTO> buscarEmpresaPorEmail(
			@Parameter(description = "Email da empresa")
			@PathVariable String email);
	
	@Operation(
			summary = "Listar empresas ativas",
			description = "Retorna uma lista de todas as empresas ativas"
	)
	@ApiResponses(value = {
			@ApiResponse(
					responseCode = "200",
					description = "Lista de empresas ativas retornada com sucesso",
					content = @Content(
							mediaType = "application/json",
							schema = @Schema(implementation = EmpresaResponseDTO.class)
					)
			)
	})
	@GetMapping("/ativas")
	ResponseEntity<List<EmpresaResponseDTO>> listarEmpresasAtivas();
	
	@Operation(
			summary = "Ativar empresa",
			description = "Ativa uma empresa específica"
	)
	@ApiResponses(value = {
			@ApiResponse(
					responseCode = "200",
					description = "Empresa ativada com sucesso",
					content = @Content(
							mediaType = "application/json",
							schema = @Schema(implementation = EmpresaResponseDTO.class)
					)
			),
			@ApiResponse(
					responseCode = "404",
					description = "Empresa não encontrada"
			)
	})
	@PatchMapping("/{id}/ativar")
	ResponseEntity<EmpresaResponseDTO> ativarEmpresa(
			@Parameter(description = "ID único da empresa")
			@PathVariable Long id);
	
	@Operation(
			summary = "Inativar empresa",
			description = "Inativa uma empresa específica"
	)
	@ApiResponses(value = {
			@ApiResponse(
					responseCode = "200",
					description = "Empresa inativada com sucesso",
					content = @Content(
							mediaType = "application/json",
							schema = @Schema(implementation = EmpresaResponseDTO.class)
					)
			),
			@ApiResponse(
					responseCode = "404",
					description = "Empresa não encontrada"
			)
	})
	@PatchMapping("/{id}/inativar")
	ResponseEntity<EmpresaResponseDTO> inativarEmpresa(
			@Parameter(description = "ID único da empresa")
			@PathVariable Long id);
	
	@Operation(
			summary = "Aplicar tema padrão",
			description = "Aplica o tema padrão do sistema na empresa"
	)
	@ApiResponses(value = {
			@ApiResponse(
					responseCode = "200",
					description = "Tema padrão aplicado com sucesso",
					content = @Content(
							mediaType = "application/json",
							schema = @Schema(implementation = EmpresaResponseDTO.class)
					)
			),
			@ApiResponse(
					responseCode = "404",
					description = "Empresa não encontrada"
			)
	})
	@PatchMapping("/{id}/tema-padrao")
	ResponseEntity<EmpresaResponseDTO> aplicarTemaPadrao(
			@Parameter(description = "ID único da empresa")
			@PathVariable Long id);
	
	@Operation(
			summary = "Listar empresas com customização",
			description = "Retorna uma lista de empresas que possuem customização visual"
	)
	@ApiResponses(value = {
			@ApiResponse(
					responseCode = "200",
					description = "Lista de empresas com customização retornada com sucesso",
					content = @Content(
							mediaType = "application/json",
							schema = @Schema(implementation = EmpresaResponseDTO.class)
					)
			)
	})
	@GetMapping("/customizadas")
	ResponseEntity<List<EmpresaResponseDTO>> listarEmpresasComCustomizacao();
	
	@Operation(
			summary = "Restaurar empresa",
			description = "Restaura uma empresa que foi removida (soft delete)"
	)
	@ApiResponses(value = {
			@ApiResponse(
					responseCode = "200",
					description = "Empresa restaurada com sucesso",
					content = @Content(
							mediaType = "application/json",
							schema = @Schema(implementation = EmpresaResponseDTO.class)
					)
			),
			@ApiResponse(
					responseCode = "404",
					description = "Empresa não encontrada"
			),
			@ApiResponse(
					responseCode = "400",
					description = "Empresa não está removida"
			)
	})
	@PatchMapping("/{id}/restaurar")
	ResponseEntity<EmpresaResponseDTO> restaurarEmpresa(
			@Parameter(description = "ID único da empresa")
			@PathVariable Long id);
}
