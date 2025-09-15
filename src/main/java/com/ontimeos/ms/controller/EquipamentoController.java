package com.ontimeos.ms.controller;

import com.ontimeos.ms.controller.interfaces.IEquipamentoController;
import com.ontimeos.ms.dto.EquipamentoRequestDTO;
import com.ontimeos.ms.dto.EquipamentoResponseDTO;
import com.ontimeos.ms.service.EquipamentoService;
import com.ontimeos.ms.util.EmpresaContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller responsável pelo gerenciamento de equipamentos dos clientes.
 * Fornece endpoints para CRUD de equipamentos com filtros por cliente.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */

@RestController
@RequestMapping("/api/equipamentos")
public class EquipamentoController implements IEquipamentoController {

    @Autowired
    private EquipamentoService equipamentoService;

    @Override
    public ResponseEntity<List<EquipamentoResponseDTO>> getAllEquipamentos(
            @RequestParam(required = false) Long clienteId,
            @RequestParam(required = false) String searchTerm) {
        List<EquipamentoResponseDTO> equipamentos = equipamentoService.findAllEquipamentos(clienteId, searchTerm);
        return ResponseEntity.ok(equipamentos);
    }

    @Override
    public ResponseEntity<EquipamentoResponseDTO> getEquipamentoById(
            @PathVariable Long id) {
        EquipamentoResponseDTO equipamento = equipamentoService.findEquipamentoById(id);
        return ResponseEntity.ok(equipamento);
    }

    @Override
    public ResponseEntity<EquipamentoResponseDTO> createEquipamento(
            @RequestBody EquipamentoRequestDTO equipamentoRequestDTO,
            Authentication authentication) {
        Long empresaId = EmpresaContext.getEmpresaId();
        EquipamentoResponseDTO savedEquipamento = equipamentoService.createEquipamento(equipamentoRequestDTO, empresaId);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedEquipamento);
    }

    @Override
    public ResponseEntity<EquipamentoResponseDTO> updateEquipamento(
            @PathVariable Long id, 
            @RequestBody EquipamentoRequestDTO equipamentoRequestDTO,
            Authentication authentication) {
        Long empresaId = EmpresaContext.getEmpresaId();
        EquipamentoResponseDTO updatedEquipamento = equipamentoService.updateEquipamento(id, equipamentoRequestDTO, empresaId);
        return ResponseEntity.ok(updatedEquipamento);
    }

    @Override
    public ResponseEntity<Void> deleteEquipamento(
            @PathVariable Long id) {
        equipamentoService.deleteEquipamento(id);
        return ResponseEntity.noContent().build();
    }
    
    @Override
    public ResponseEntity<List<EquipamentoResponseDTO>> getEquipamentosByTipo(
            @PathVariable String tipo) {
        List<EquipamentoResponseDTO> equipamentos = equipamentoService.findEquipamentosByTipo(tipo);
        return ResponseEntity.ok(equipamentos);
    }
    
    @Override
    public ResponseEntity<List<String>> getAllTipos() {
        List<String> tipos = equipamentoService.findAllTipos();
        return ResponseEntity.ok(tipos);
    }
    
    @Override
    public ResponseEntity<Long> getEquipamentosCountByClienteId(
            @PathVariable Long clienteId) {
        Long count = equipamentoService.countEquipamentosByClienteId(clienteId);
        return ResponseEntity.ok(count);
    }
    
    @Override
    public ResponseEntity<EquipamentoResponseDTO> getEquipamentoByNumeroSerieChassi(
            @PathVariable String numeroSerieChassi) {
        EquipamentoResponseDTO equipamento = equipamentoService.findEquipamentoByNumeroSerieChassi(numeroSerieChassi);
        return ResponseEntity.ok(equipamento);
    }
}