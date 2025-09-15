package com.ontimeos.ms.controller;

import com.ontimeos.ms.controller.interfaces.IItemOrcamentoController;
import com.ontimeos.ms.dto.ItemOrcamentoRequestDTO;
import com.ontimeos.ms.dto.ItemOrcamentoResponseDTO;
import com.ontimeos.ms.service.ItemOrcamentoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller responsável pelo gerenciamento de itens de orçamento.
 * Fornece endpoints para CRUD de peças, materiais e serviços em orçamentos.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */

@RestController
@RequestMapping("/api/orcamentos/{orcamentoId}/itens")
public class ItemOrcamentoController implements IItemOrcamentoController {
	
	@Autowired
	private ItemOrcamentoService itemOrcamentoService;
	
	@Override
	public ResponseEntity<List<ItemOrcamentoResponseDTO>> getItensByOrcamento(
			@PathVariable Long orcamentoId) {
		List<ItemOrcamentoResponseDTO> itens = itemOrcamentoService.findItensByOrcamentoId(orcamentoId);
		return ResponseEntity.ok(itens);
	}
	
	@Override
	public ResponseEntity<ItemOrcamentoResponseDTO> getItemOrcamentoById(
			@PathVariable Long orcamentoId,
			@PathVariable Long id) {
		ItemOrcamentoResponseDTO item = itemOrcamentoService.findItemOrcamentoById(id);
		return ResponseEntity.ok(item);
	}
	
	@Override
	public ResponseEntity<ItemOrcamentoResponseDTO> createItemOrcamento(
			@PathVariable Long orcamentoId,
			@RequestBody ItemOrcamentoRequestDTO itemOrcamentoRequestDTO) {
		ItemOrcamentoRequestDTO dtoWithOrcamentoId = new ItemOrcamentoRequestDTO(
				orcamentoId,
				itemOrcamentoRequestDTO.pecaMaterialId(),
				itemOrcamentoRequestDTO.tipoServicoId(),
				itemOrcamentoRequestDTO.descricao(),
				itemOrcamentoRequestDTO.quantidade(),
				itemOrcamentoRequestDTO.valorUnitario()
		);
		ItemOrcamentoResponseDTO novoItem = itemOrcamentoService.createItemOrcamento(dtoWithOrcamentoId);
		return ResponseEntity.status(HttpStatus.CREATED).body(novoItem);
	}
	
	@Override
	public ResponseEntity<ItemOrcamentoResponseDTO> updateItemOrcamento(
			@PathVariable Long orcamentoId,
			@PathVariable Long id,
			@RequestBody ItemOrcamentoRequestDTO itemOrcamentoRequestDTO) {
		ItemOrcamentoRequestDTO dtoWithOrcamentoId = new ItemOrcamentoRequestDTO(
				orcamentoId,
				itemOrcamentoRequestDTO.pecaMaterialId(),
				itemOrcamentoRequestDTO.tipoServicoId(),
				itemOrcamentoRequestDTO.descricao(),
				itemOrcamentoRequestDTO.quantidade(),
				itemOrcamentoRequestDTO.valorUnitario()
		);
		ItemOrcamentoResponseDTO updatedItem = itemOrcamentoService.updateItemOrcamento(id, dtoWithOrcamentoId);
		return ResponseEntity.ok(updatedItem);
	}
	
	@Override
	public ResponseEntity<Void> deleteItemOrcamento(
			@PathVariable Long orcamentoId,
			@PathVariable Long id) {
		itemOrcamentoService.deleteItemOrcamento(id);
		return ResponseEntity.noContent().build();
	}
}