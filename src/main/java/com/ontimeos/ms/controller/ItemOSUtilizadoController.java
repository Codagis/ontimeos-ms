package com.ontimeos.ms.controller;

import com.ontimeos.ms.controller.interfaces.IItemOSUtilizadoController;
import com.ontimeos.ms.dto.ItemOSUtilizadoRequestDTO;
import com.ontimeos.ms.dto.ItemOSUtilizadoResponseDTO;
import com.ontimeos.ms.service.ItemOSUtilizadoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller responsável pelo controle de peças e materiais utilizados em ordens de serviço.
 * Fornece endpoints para gerenciar quantidades requisitadas, utilizadas e devolvidas.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */

@RestController
@RequestMapping("/api/ordens-servico/{osId}/itens-utilizados")
public class ItemOSUtilizadoController implements IItemOSUtilizadoController {
	
	@Autowired
	private ItemOSUtilizadoService itemOSUtilizadoService;
	
	@Override
	public ResponseEntity<List<ItemOSUtilizadoResponseDTO>> getItensUtilizadosByOrdemServico(
			@PathVariable Long osId) {
		List<ItemOSUtilizadoResponseDTO> itens = itemOSUtilizadoService.findItensUtilizadosByOrdemServicoId(osId);
		return ResponseEntity.ok(itens);
	}
	
	@Override
	public ResponseEntity<ItemOSUtilizadoResponseDTO> getItemOSUtilizadoById(
			@PathVariable Long osId,
			@PathVariable Long id) {
		ItemOSUtilizadoResponseDTO item = itemOSUtilizadoService.findItemOSUtilizadoById(id);
		return ResponseEntity.ok(item);
	}
	
	@Override
	public ResponseEntity<ItemOSUtilizadoResponseDTO> createItemOSUtilizado(
			@PathVariable Long osId,
			@RequestBody ItemOSUtilizadoRequestDTO itemOSUtilizadoRequestDTO) {
		ItemOSUtilizadoRequestDTO dtoWithOSId = new ItemOSUtilizadoRequestDTO(
				osId,
				itemOSUtilizadoRequestDTO.pecaMaterialId(),
				itemOSUtilizadoRequestDTO.quantidadeRequisitada(),
				itemOSUtilizadoRequestDTO.quantidadeUtilizada(),
				itemOSUtilizadoRequestDTO.quantidadeDevolvida()
		);
		ItemOSUtilizadoResponseDTO novoItem = itemOSUtilizadoService.createItemOSUtilizado(dtoWithOSId);
		return ResponseEntity.status(HttpStatus.CREATED).body(novoItem);
	}
	
	@Override
	public ResponseEntity<ItemOSUtilizadoResponseDTO> updateItemOSUtilizado(
			@PathVariable Long osId,
			@PathVariable Long id,
			@RequestBody ItemOSUtilizadoRequestDTO itemOSUtilizadoRequestDTO) {
		ItemOSUtilizadoResponseDTO updatedItem = itemOSUtilizadoService.updateItemOSUtilizado(id, itemOSUtilizadoRequestDTO);
		return ResponseEntity.ok(updatedItem);
	}
	
	@Override
	public ResponseEntity<Void> deleteItemOSUtilizado(
			@PathVariable Long osId,
			@PathVariable Long id) {
		itemOSUtilizadoService.deleteItemOSUtilizado(id);
		return ResponseEntity.noContent().build();
	}
}