package com.ontimeos.ms.controller.interfaces;

import com.ontimeos.ms.dto.DesempenhoTecnicoDTO;
import com.ontimeos.ms.dto.SenhaUpdateRequestDTO;
import com.ontimeos.ms.dto.UsuarioRequestDTO;
import com.ontimeos.ms.dto.UsuarioResponseDTO;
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

@Tag(name = "Usuários", description = "Gerenciamento de usuários e técnicos do sistema")
@SecurityRequirement(name = "bearerAuth")
public interface IUsuarioController {
    
    @Operation(
            summary = "Listar usuários",
            description = "Retorna uma lista de todos os usuários cadastrados no sistema"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de usuários retornada com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = UsuarioResponseDTO.class)
                    )
            )
    })
    @GetMapping
    ResponseEntity<List<UsuarioResponseDTO>> getAllUsuarios();
    
    @Operation(
            summary = "Buscar usuário por ID",
            description = "Retorna os dados de um usuário específico pelo seu ID"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Usuário encontrado com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = UsuarioResponseDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Usuário não encontrado"
            )
    })
    @GetMapping("/{id}")
    ResponseEntity<UsuarioResponseDTO> getUsuarioById(
            @Parameter(description = "ID único do usuário")
            @PathVariable Long id);
    
    @Operation(
            summary = "Criar novo usuário",
            description = "Cadastra um novo usuário no sistema"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Usuário criado com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = UsuarioResponseDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Dados inválidos fornecidos"
            )
    })
    @PostMapping
    ResponseEntity<UsuarioResponseDTO> createUsuario(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Dados do usuário a ser criado",
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = UsuarioRequestDTO.class)
                    )
            )
            @RequestBody UsuarioRequestDTO usuarioRequestDTO);
    
    @Operation(
            summary = "Atualizar usuário",
            description = "Atualiza os dados de um usuário existente"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Usuário atualizado com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = UsuarioResponseDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Usuário não encontrado"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Dados inválidos fornecidos"
            )
    })
    @PutMapping("/{id}")
    ResponseEntity<UsuarioResponseDTO> updateUsuario(
            @Parameter(description = "ID único do usuário")
            @PathVariable Long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Dados atualizados do usuário",
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = UsuarioRequestDTO.class)
                    )
            )
            @RequestBody UsuarioRequestDTO usuarioRequestDTO);
    
    @Operation(
            summary = "Atualizar senha do usuário",
            description = "Atualiza a senha de um usuário específico"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Senha atualizada com sucesso"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Usuário não encontrado"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Dados inválidos fornecidos"
            )
    })
    @PatchMapping("/{id}/senha")
    ResponseEntity<Void> updatePassword(
            @Parameter(description = "ID único do usuário")
            @PathVariable Long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Nova senha do usuário",
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = SenhaUpdateRequestDTO.class)
                    )
            )
            @RequestBody SenhaUpdateRequestDTO request);
    
    @Operation(
            summary = "Excluir usuário",
            description = "Remove um usuário do sistema"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "204",
                    description = "Usuário excluído com sucesso"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Usuário não encontrado"
            )
    })
    @DeleteMapping("/{id}")
    ResponseEntity<Void> deleteUsuario(
            @Parameter(description = "ID único do usuário")
            @PathVariable Long id);
    
    @Operation(
            summary = "Obter desempenho dos técnicos",
            description = "Retorna estatísticas de desempenho de todos os técnicos do sistema"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Dados de desempenho retornados com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = DesempenhoTecnicoDTO.class)
                    )
            )
    })
    @GetMapping("/desempenho")
    ResponseEntity<List<DesempenhoTecnicoDTO>> getDesempenhoDosTecnicos();
}