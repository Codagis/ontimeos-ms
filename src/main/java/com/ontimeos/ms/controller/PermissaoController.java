package com.ontimeos.ms.controller;

import com.ontimeos.ms.dto.PermissaoRequestDTO;
import com.ontimeos.ms.dto.PermissaoResponseDTO;
import com.ontimeos.ms.service.PermissaoService;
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
 * Controller responsável pelo gerenciamento de permissões.
 * Fornece endpoints para CRUD de permissões com controle de acesso.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */

@RestController
@RequestMapping("/api/permissoes")
@Tag(name = "Permissões", description = "Gerenciamento de permissões do sistema")
public class PermissaoController {

    @Autowired
    private PermissaoService permissaoService;

    @GetMapping
    @Operation(summary = "Listar permissões", description = "Retorna todas as permissões ativas da empresa")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Permissões listadas com sucesso"),
        @ApiResponse(responseCode = "401", description = "Não autorizado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado")
    })
    @PreAuthorize("hasAuthority('PERMISSOES_READ')")
    public ResponseEntity<List<PermissaoResponseDTO>> getAllPermissoes() {
        List<PermissaoResponseDTO> permissoes = permissaoService.findAllPermissoes();
        return ResponseEntity.ok(permissoes);
    }

    @GetMapping("/paginated")
    @Operation(summary = "Listar permissões paginadas", description = "Retorna permissões com paginação")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Permissões listadas com sucesso"),
        @ApiResponse(responseCode = "401", description = "Não autorizado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado")
    })
    @PreAuthorize("hasAuthority('PERMISSOES_READ')")
    public ResponseEntity<Page<PermissaoResponseDTO>> getAllPermissoes(
            @Parameter(description = "Parâmetros de paginação") Pageable pageable) {
        Page<PermissaoResponseDTO> permissoes = permissaoService.findAllPermissoes(pageable);
        return ResponseEntity.ok(permissoes);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar permissão por ID", description = "Retorna uma permissão específica")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Permissão encontrada"),
        @ApiResponse(responseCode = "404", description = "Permissão não encontrada"),
        @ApiResponse(responseCode = "401", description = "Não autorizado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado")
    })
    @PreAuthorize("hasAuthority('PERMISSOES_READ')")
    public ResponseEntity<PermissaoResponseDTO> getPermissaoById(
            @Parameter(description = "ID da permissão") @PathVariable Long id) {
        PermissaoResponseDTO permissao = permissaoService.findPermissaoById(id);
        return ResponseEntity.ok(permissao);
    }

    @PostMapping
    @Operation(summary = "Criar permissão", description = "Cria uma nova permissão")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Permissão criada com sucesso"),
        @ApiResponse(responseCode = "400", description = "Dados inválidos"),
        @ApiResponse(responseCode = "401", description = "Não autorizado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "409", description = "Permissão já existe")
    })
    @PreAuthorize("hasAuthority('PERMISSOES_CREATE')")
    public ResponseEntity<PermissaoResponseDTO> createPermissao(
            @Parameter(description = "Dados da permissão") @Valid @RequestBody PermissaoRequestDTO requestDTO) {
        PermissaoResponseDTO savedPermissao = permissaoService.createPermissao(requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedPermissao);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar permissão", description = "Atualiza uma permissão existente")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Permissão atualizada com sucesso"),
        @ApiResponse(responseCode = "400", description = "Dados inválidos"),
        @ApiResponse(responseCode = "401", description = "Não autorizado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "404", description = "Permissão não encontrada"),
        @ApiResponse(responseCode = "409", description = "Permissão já existe")
    })
    @PreAuthorize("hasAuthority('PERMISSOES_UPDATE')")
    public ResponseEntity<PermissaoResponseDTO> updatePermissao(
            @Parameter(description = "ID da permissão") @PathVariable Long id,
            @Parameter(description = "Dados da permissão") @Valid @RequestBody PermissaoRequestDTO requestDTO) {
        PermissaoResponseDTO updatedPermissao = permissaoService.updatePermissao(id, requestDTO);
        return ResponseEntity.ok(updatedPermissao);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir permissão", description = "Exclui uma permissão (soft delete)")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Permissão excluída com sucesso"),
        @ApiResponse(responseCode = "401", description = "Não autorizado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado"),
        @ApiResponse(responseCode = "404", description = "Permissão não encontrada"),
        @ApiResponse(responseCode = "409", description = "Permissão do sistema não pode ser excluída")
    })
    @PreAuthorize("hasAuthority('PERMISSOES_DELETE')")
    public ResponseEntity<Void> deletePermissao(
            @Parameter(description = "ID da permissão") @PathVariable Long id) {
        permissaoService.deletePermissao(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/categoria/{categoria}")
    @Operation(summary = "Buscar permissões por categoria", description = "Retorna permissões de uma categoria específica")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Permissões encontradas"),
        @ApiResponse(responseCode = "401", description = "Não autorizado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado")
    })
    @PreAuthorize("hasAuthority('PERMISSOES_READ')")
    public ResponseEntity<List<PermissaoResponseDTO>> getPermissoesByCategoria(
            @Parameter(description = "Categoria das permissões") @PathVariable String categoria) {
        List<PermissaoResponseDTO> permissoes = permissaoService.findPermissoesByCategoria(categoria);
        return ResponseEntity.ok(permissoes);
    }

    @GetMapping("/search")
    @Operation(summary = "Buscar permissões", description = "Busca permissões por nome ou descrição")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Permissões encontradas"),
        @ApiResponse(responseCode = "401", description = "Não autorizado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado")
    })
    @PreAuthorize("hasAuthority('PERMISSOES_READ')")
    public ResponseEntity<List<PermissaoResponseDTO>> searchPermissoes(
            @Parameter(description = "Termo de busca") @RequestParam String nome) {
        List<PermissaoResponseDTO> permissoes = permissaoService.searchPermissoes(nome);
        return ResponseEntity.ok(permissoes);
    }
}
