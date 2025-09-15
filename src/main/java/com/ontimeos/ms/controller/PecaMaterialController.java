package com.ontimeos.ms.controller;

import com.ontimeos.ms.controller.interfaces.IPecaMaterialController;
import com.ontimeos.ms.dto.PecaMaterialRequestDTO;
import com.ontimeos.ms.dto.PecaMaterialResponseDTO;
import com.ontimeos.ms.model.PecaMaterial;
import com.ontimeos.ms.service.PecaMaterialService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller responsável pelo gerenciamento de peças e materiais do estoque.
 * Fornece endpoints para CRUD de peças com controle de inventário.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */

@RestController
@RequestMapping("/api/pecas-materiais")
public class PecaMaterialController implements IPecaMaterialController {
	
	@Autowired
	private PecaMaterialService pecaMaterialService;
	
	@Override
	public ResponseEntity<List<PecaMaterialResponseDTO>> getAllPecasMateriais() {
		List<PecaMaterialResponseDTO> pecasMateriais = pecaMaterialService.findAllPecasMateriais();
		return ResponseEntity.ok(pecasMateriais);
	}
	
	@Override
	public ResponseEntity<PecaMaterialResponseDTO> getPecaMaterialById(
			@PathVariable Long id) {
		PecaMaterial pecaMaterial = pecaMaterialService.findPecaMaterialById(id);
		return ResponseEntity.ok(pecaMaterialService.convertToDTO(pecaMaterial));
	}
	
	@Override
	public ResponseEntity<PecaMaterialResponseDTO> createPecaMaterial(
			@RequestBody PecaMaterialRequestDTO pecaMaterialRequestDTO) {
		PecaMaterialResponseDTO savedPecaMaterial = pecaMaterialService.createPecaMaterial(pecaMaterialRequestDTO);
		return ResponseEntity.status(HttpStatus.CREATED).body(savedPecaMaterial);
	}
	
	@Override
	public ResponseEntity<PecaMaterialResponseDTO> updatePecaMaterial(
			@PathVariable Long id,
			@RequestBody PecaMaterialRequestDTO pecaMaterialRequestDTO) {
		PecaMaterialResponseDTO updatedPecaMaterial = pecaMaterialService.updatePecaMaterial(id, pecaMaterialRequestDTO);
		return ResponseEntity.ok(updatedPecaMaterial);
	}
	
	@Override
	public ResponseEntity<Void> deletePecaMaterial(
			@PathVariable Long id) {
		pecaMaterialService.deletePecaMaterial(id);
		return ResponseEntity.noContent().build();
	}
}