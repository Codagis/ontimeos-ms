package com.ontimeos.ms.controller.interfaces;

import com.ontimeos.ms.dto.ClienteRequestDTO;
import com.ontimeos.ms.dto.ClienteResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Clientes", description = "Gerenciamento de clientes do sistema")
@SecurityRequirement(name = "bearerAuth")
public interface IClienteController {
    
    @Operation(
            summary = "Download de planilha de clientes",
            description = "Gera e faz download de uma planilha Excel com todos os clientes cadastrados"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Planilha gerada com sucesso",
                    content = @Content(mediaType = "application/vnd.ms-excel")
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erro interno do servidor"
            )
    })
    @GetMapping("/download")
    ResponseEntity<Resource> getFile();
    
    @Operation(
            summary = "Listar clientes",
            description = "Retorna uma lista de clientes com opções de filtro por termo de busca e tipo de cliente"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de clientes retornada com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ClienteResponseDTO.class),
                            examples = @ExampleObject(
                                    name = "Lista de clientes",
                                    value = """
                                            [
                                                {
                                                    "id": 1,
                                                    "nome": "Empresa ABC Ltda",
                                                    "email": "contato@empresaabc.com",
                                                    "telefone": "(11) 99999-9999",
                                                    "endereco": "Rua das Flores, 123",
                                                    "cidade": "São Paulo",
                                                    "estado": "SP",
                                                    "cep": "01234-567",
                                                    "tipoCliente": "EMPRESA",
                                                    "cnpj": "12.345.678/0001-90",
                                                    "dataCadastro": "2024-01-15T10:30:00"
                                                }
                                            ]
                                            """
                            )
                    )
            )
    })
    @GetMapping
    ResponseEntity<List<ClienteResponseDTO>> getAllClientes(
            @Parameter(description = "Termo de busca para filtrar clientes por nome, email ou telefone")
            @RequestParam(required = false) String searchTerm,
            @Parameter(description = "Tipo de cliente para filtrar (PESSOA_FISICA, EMPRESA)")
            @RequestParam(required = false) String tipoCliente);
    
    @Operation(
            summary = "Buscar cliente por ID",
            description = "Retorna os dados de um cliente específico pelo seu ID"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Cliente encontrado com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ClienteResponseDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Cliente não encontrado"
            )
    })
    @GetMapping("/{id}")
    ResponseEntity<ClienteResponseDTO> getClienteById(
            @Parameter(description = "ID único do cliente")
            @PathVariable Long id);
    
    @Operation(
            summary = "Criar novo cliente",
            description = "Cadastra um novo cliente no sistema"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Cliente criado com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ClienteResponseDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Dados inválidos fornecidos"
            )
    })
    @PostMapping
    ResponseEntity<ClienteResponseDTO> createCliente(
            @RequestBody ClienteRequestDTO clienteRequestDTO);
    
    @Operation(
            summary = "Atualizar cliente",
            description = "Atualiza os dados de um cliente existente"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Cliente atualizado com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ClienteResponseDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Cliente não encontrado"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Dados inválidos fornecidos"
            )
    })
    @PutMapping("/{id}")
    ResponseEntity<ClienteResponseDTO> updateCliente(
            @Parameter(description = "ID único do cliente")
            @PathVariable Long id,
            @RequestBody ClienteRequestDTO clienteRequestDTO);
    
    @Operation(
            summary = "Excluir cliente",
            description = "Remove um cliente do sistema"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "204",
                    description = "Cliente excluído com sucesso"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Cliente não encontrado"
            )
    })
    @DeleteMapping("/{id}")
    ResponseEntity<Void> deleteCliente(
            @Parameter(description = "ID único do cliente")
            @PathVariable Long id);
    
    @Operation(
            summary = "Buscar cliente por CPF/CNPJ",
            description = "Retorna um cliente específico pelo seu CPF ou CNPJ"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Cliente encontrado com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ClienteResponseDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Cliente não encontrado"
            )
    })
    @GetMapping("/cpf-cnpj/{cpfCnpj}")
    ResponseEntity<ClienteResponseDTO> getClienteByCpfCnpj(
            @Parameter(description = "CPF ou CNPJ do cliente")
            @PathVariable String cpfCnpj);
    
    @Operation(
            summary = "Buscar cliente por email",
            description = "Retorna um cliente específico pelo seu email"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Cliente encontrado com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ClienteResponseDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Cliente não encontrado"
            )
    })
    @GetMapping("/email/{email}")
    ResponseEntity<ClienteResponseDTO> getClienteByEmail(
            @Parameter(description = "Email do cliente")
            @PathVariable String email);
    
    @Operation(
            summary = "Buscar clientes por tipo",
            description = "Retorna uma lista de clientes de um tipo específico"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de clientes retornada com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ClienteResponseDTO.class)
                    )
            )
    })
    @GetMapping("/tipo/{tipoCliente}")
    ResponseEntity<List<ClienteResponseDTO>> getClientesByTipo(
            @Parameter(description = "Tipo do cliente")
            @PathVariable String tipoCliente);
    
    @Operation(
            summary = "Listar clientes ativos",
            description = "Retorna uma lista de todos os clientes ativos"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de clientes ativos retornada com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ClienteResponseDTO.class)
                    )
            )
    })
    @GetMapping("/ativos")
    ResponseEntity<List<ClienteResponseDTO>> getClientesAtivos();
    
    @Operation(
            summary = "Listar clientes inativos",
            description = "Retorna uma lista de todos os clientes inativos"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de clientes inativos retornada com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ClienteResponseDTO.class)
                    )
            )
    })
    @GetMapping("/inativos")
    ResponseEntity<List<ClienteResponseDTO>> getClientesInativos();
    
    @Operation(
            summary = "Ativar cliente",
            description = "Ativa um cliente específico"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Cliente ativado com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ClienteResponseDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Cliente não encontrado"
            )
    })
    @PatchMapping("/{id}/ativar")
    ResponseEntity<ClienteResponseDTO> ativarCliente(
            @Parameter(description = "ID único do cliente")
            @PathVariable Long id);
    
    @Operation(
            summary = "Inativar cliente",
            description = "Inativa um cliente específico"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Cliente inativado com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ClienteResponseDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Cliente não encontrado"
            )
    })
    @PatchMapping("/{id}/inativar")
    ResponseEntity<ClienteResponseDTO> inativarCliente(
            @Parameter(description = "ID único do cliente")
            @PathVariable Long id);
    
    @Operation(
            summary = "Contar clientes por tipo",
            description = "Retorna a quantidade de clientes de um tipo específico"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Contagem retornada com sucesso"
            )
    })
    @GetMapping("/tipo/{tipoCliente}/count")
    ResponseEntity<Long> getClientesCountByTipo(
            @Parameter(description = "Tipo do cliente")
            @PathVariable String tipoCliente);
}