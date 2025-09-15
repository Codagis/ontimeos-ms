package com.ontimeos.ms.controller;

import com.ontimeos.ms.controller.interfaces.IEmpresaController;
import com.ontimeos.ms.dto.EmpresaRequestDTO;
import com.ontimeos.ms.dto.EmpresaResponseDTO;
import com.ontimeos.ms.service.EmpresaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller responsável pelo gerenciamento de empresas no sistema whitelabel.
 * Fornece endpoints para CRUD completo de empresas e suas customizações visuais.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */

@RestController
@RequestMapping("/api/empresas")
public class EmpresaController implements IEmpresaController {
    
    @Autowired
    private EmpresaService empresaService;
    
    @Override
    public ResponseEntity<Page<EmpresaResponseDTO>> listarEmpresas(
            String nomeFantasia, 
            String razaoSocial, 
            String cnpj, 
            String cidade, 
            String estado, 
            Boolean ativo, 
            int page, 
            int size, 
            String sort, 
            String direction) {
        
        Sort.Direction sortDirection = "desc".equalsIgnoreCase(direction) ? 
            Sort.Direction.DESC : Sort.Direction.ASC;
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sort));
        
        Page<EmpresaResponseDTO> empresas = empresaService.listarEmpresas(
            nomeFantasia, razaoSocial, cnpj, cidade, estado, ativo, pageable
        );
        
        return ResponseEntity.ok(empresas);
    }
    
    @Override
    public ResponseEntity<EmpresaResponseDTO> buscarEmpresaPorId(Long id) {
        EmpresaResponseDTO empresa = empresaService.buscarEmpresaPorId(id);
        return ResponseEntity.ok(empresa);
    }
    
    @Override
    public ResponseEntity<EmpresaResponseDTO> criarEmpresa(@RequestBody EmpresaRequestDTO empresaRequestDTO) {
        EmpresaResponseDTO empresa = empresaService.criarEmpresa(empresaRequestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(empresa);
    }
    
    @Override
    public ResponseEntity<EmpresaResponseDTO> atualizarEmpresa(
            @PathVariable Long id, 
            @RequestBody EmpresaRequestDTO empresaRequestDTO) {
        EmpresaResponseDTO empresa = empresaService.atualizarEmpresa(id, empresaRequestDTO);
        return ResponseEntity.ok(empresa);
    }
    
    @Override
    public ResponseEntity<Void> removerEmpresa(@PathVariable Long id) {
        empresaService.removerEmpresa(id);
        return ResponseEntity.noContent().build();
    }
    
    @Override
    public ResponseEntity<EmpresaResponseDTO> buscarEmpresaPorCnpj(@PathVariable String cnpj) {
        return empresaService.buscarEmpresaPorCnpj(cnpj)
            .map(empresa -> ResponseEntity.ok(empresa))
            .orElse(ResponseEntity.notFound().build());
    }
    
    @Override
    public ResponseEntity<EmpresaResponseDTO> buscarEmpresaPorEmail(@PathVariable String email) {
        return empresaService.buscarEmpresaPorEmail(email)
            .map(empresa -> ResponseEntity.ok(empresa))
            .orElse(ResponseEntity.notFound().build());
    }
    
    @Override
    public ResponseEntity<List<EmpresaResponseDTO>> listarEmpresasAtivas() {
        List<EmpresaResponseDTO> empresas = empresaService.listarEmpresasAtivas();
        return ResponseEntity.ok(empresas);
    }
    
    @Override
    public ResponseEntity<EmpresaResponseDTO> ativarEmpresa(@PathVariable Long id) {
        EmpresaResponseDTO empresa = empresaService.alterarStatusEmpresa(id, true);
        return ResponseEntity.ok(empresa);
    }
    
    @Override
    public ResponseEntity<EmpresaResponseDTO> inativarEmpresa(@PathVariable Long id) {
        EmpresaResponseDTO empresa = empresaService.alterarStatusEmpresa(id, false);
        return ResponseEntity.ok(empresa);
    }
    
    @Override
    public ResponseEntity<EmpresaResponseDTO> aplicarTemaPadrao(@PathVariable Long id) {
        EmpresaResponseDTO empresa = empresaService.aplicarTemaPadrao(id);
        return ResponseEntity.ok(empresa);
    }
    
    @Override
    public ResponseEntity<List<EmpresaResponseDTO>> listarEmpresasComCustomizacao() {
        List<EmpresaResponseDTO> empresas = empresaService.listarEmpresasComCustomizacao();
        return ResponseEntity.ok(empresas);
    }
    
    @Override
    public ResponseEntity<EmpresaResponseDTO> restaurarEmpresa(@PathVariable Long id) {
        EmpresaResponseDTO empresa = empresaService.restaurarEmpresa(id);
        return ResponseEntity.ok(empresa);
    }
    
    @GetMapping("/debug")
    public ResponseEntity<?> debugEmpresas() {
        return ResponseEntity.ok(empresaService.debugEmpresas());
    }
}
