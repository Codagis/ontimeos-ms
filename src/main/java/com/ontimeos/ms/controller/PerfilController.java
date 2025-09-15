package com.ontimeos.ms.controller;

import com.ontimeos.ms.dto.PerfilRequestDTO;
import com.ontimeos.ms.dto.PerfilResponseDTO;
import com.ontimeos.ms.dto.PerfilSimplificadoDTO;
import com.ontimeos.ms.service.PerfilService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller responsável pelo gerenciamento de perfis.
 * Fornece endpoints para CRUD de perfis com controle de acesso.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */

@RestController
@RequestMapping("/api/perfis")
@Tag(name = "Perfis", description = "Gerenciamento de perfis do sistema")
public class PerfilController {

    @Autowired
    private PerfilService perfilService;

    @GetMapping
    @Operation(summary = "Listar perfis", description = "Retorna todos os perfis ativos da empresa")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Perfis listados com sucesso"),
        @ApiResponse(responseCode = "401", description = "Não autorizado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado")
    })
    @PreAuthorize("hasAuthority('PERFIS_READ')")
    public ResponseEntity<List<PerfilSimplificadoDTO>> getAllPerfis() {
        List<PerfilSimplificadoDTO> perfis = perfilService.findAllPerfis();
        return ResponseEntity.ok(perfis);
    }

    @GetMapping("/paginated")
    @Operation(summary = "Listar perfis paginados", description = "Retorna perfis com paginação")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Perfis listados com sucesso"),
        @ApiResponse(responseCode = "401", description = "Não autorizado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado")
    })
    @PreAuthorize("hasAuthority('PERFIS_READ')")
    public ResponseEntity<Page<PerfilResponseDTO>> getAllPerfis(
            @Parameter(description = "Parâmetros de paginação") Pageable pageable) {
        Page<PerfilResponseDTO> perfis = perfilService.findAllPerfis(pageable);
        return ResponseEntity.ok(perfis);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar perfil por ID", description = "Retorna um perfil específico com suas permissões")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Perfil encontrado"),
        @ApiResponse(responseCode = "404", description = "Perfil não encontrado"),
        @ApiResponse(responseCode = "401", description = "Não autorizado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado")
    })
    @PreAuthorize("hasAuthority('PERFIS_READ')")
    public ResponseEntity<PerfilResponseDTO> getPerfilById(
            @Parameter(description = "ID do perfil") @PathVariable Long id) {
        PerfilResponseDTO perfil = perfilService.findPerfilById(id);
        return ResponseEntity.ok(perfil);
    }

    @PostMapping
    @Operation(summary = "Criar perfil", description = "Cria um novo perfil com permissões")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Perfil criado com sucesso"),
        @ApiResponse(responseCode = "400", description = "Dados inválidos"),
        @ApiResponse(responseCode = "401", description = "Não autorizado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "409", description = "Perfil já existe")
    })
    @PreAuthorize("hasAuthority('PERFIS_CREATE')")
    public ResponseEntity<PerfilResponseDTO> createPerfil(
            @Parameter(description = "Dados do perfil") @Valid @RequestBody PerfilRequestDTO requestDTO) {
        PerfilResponseDTO savedPerfil = perfilService.createPerfil(requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedPerfil);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar perfil", description = "Atualiza um perfil existente e suas permissões")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Perfil atualizado com sucesso"),
        @ApiResponse(responseCode = "400", description = "Dados inválidos"),
        @ApiResponse(responseCode = "401", description = "Não autorizado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "404", description = "Perfil não encontrado"),
        @ApiResponse(responseCode = "409", description = "Perfil já existe")
    })
    @PreAuthorize("hasAuthority('PERFIS_UPDATE')")
    public ResponseEntity<PerfilResponseDTO> updatePerfil(
            @Parameter(description = "ID do perfil") @PathVariable Long id,
            @Parameter(description = "Dados do perfil") @Valid @RequestBody PerfilRequestDTO requestDTO) {
        PerfilResponseDTO updatedPerfil = perfilService.updatePerfil(id, requestDTO);
        return ResponseEntity.ok(updatedPerfil);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir perfil", description = "Exclui um perfil (soft delete)")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Perfil excluído com sucesso"),
        @ApiResponse(responseCode = "401", description = "Não autorizado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "404", description = "Perfil não encontrado"),
        @ApiResponse(responseCode = "409", description = "Perfil do sistema não pode ser excluído ou está em uso")
    })
    @PreAuthorize("hasAuthority('PERFIS_DELETE')")
    public ResponseEntity<Void> deletePerfil(
            @Parameter(description = "ID do perfil") @PathVariable Long id) {
        perfilService.deletePerfil(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    @Operation(summary = "Buscar perfis", description = "Busca perfis por nome ou descrição")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Perfis encontrados"),
        @ApiResponse(responseCode = "401", description = "Não autorizado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado")
    })
    @PreAuthorize("hasAuthority('PERFIS_READ')")
    public ResponseEntity<List<PerfilSimplificadoDTO>> searchPerfis(
            @Parameter(description = "Termo de busca") @RequestParam String nome) {
        List<PerfilSimplificadoDTO> perfis = perfilService.searchPerfis(nome);
        return ResponseEntity.ok(perfis);
    }
}
