package com.ontimeos.ms.controller;

import com.ontimeos.ms.controller.interfaces.ITipoServicoController;
import com.ontimeos.ms.dto.TipoServicoRequestDTO;
import com.ontimeos.ms.dto.TipoServicoResponseDTO;
import com.ontimeos.ms.service.TipoServicoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller responsável pelo gerenciamento de tipos de serviços oferecidos.
 * Fornece endpoints para CRUD de categorias e definições de serviços.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */

@RestController
@RequestMapping("/api/tipos-servico")
public class TipoServicoController implements ITipoServicoController {
	
	@Autowired
	private TipoServicoService tipoServicoService;
	
	@Override
	public ResponseEntity<List<TipoServicoResponseDTO>> getAllTiposServico() {
		List<TipoServicoResponseDTO> tiposServico = tipoServicoService.findAllTiposServico();
		return ResponseEntity.ok(tiposServico);
	}
	
	@Override
	public ResponseEntity<TipoServicoResponseDTO> getTipoServicoById(
			@PathVariable Long id) {
		TipoServicoResponseDTO tipoServico = tipoServicoService.findTipoServicoById(id);
		return ResponseEntity.ok(tipoServico);
	}
	
	@Override
	public ResponseEntity<TipoServicoResponseDTO> createTipoServico(
			@RequestBody TipoServicoRequestDTO tipoServicoRequestDTO) {
		TipoServicoResponseDTO savedTipoServico = tipoServicoService.createTipoServico(tipoServicoRequestDTO);
		return ResponseEntity.status(HttpStatus.CREATED).body(savedTipoServico);
	}
	
	@Override
	public ResponseEntity<TipoServicoResponseDTO> updateTipoServico(
			@PathVariable Long id,
			@RequestBody TipoServicoRequestDTO tipoServicoRequestDTO) {
		TipoServicoResponseDTO updatedTipoServico = tipoServicoService.updateTipoServico(id, tipoServicoRequestDTO);
		return ResponseEntity.ok(updatedTipoServico);
	}
	
	@Override
	public ResponseEntity<Void> deleteTipoServico(
			@PathVariable Long id) {
		tipoServicoService.deleteTipoServico(id);
		return ResponseEntity.noContent().build();
	}
	
	@Override
	public ResponseEntity<List<TipoServicoResponseDTO>> getTiposServicoByCategoria(
			@PathVariable String categoria) {
		List<TipoServicoResponseDTO> tiposServico = tipoServicoService.findTiposServicoByCategoria(categoria);
		return ResponseEntity.ok(tiposServico);
	}
	
	@Override
	public ResponseEntity<List<TipoServicoResponseDTO>> getTiposServicoAtivos() {
		List<TipoServicoResponseDTO> tiposServico = tipoServicoService.findTiposServicoAtivos();
		return ResponseEntity.ok(tiposServico);
	}
	
	@Override
	public ResponseEntity<List<TipoServicoResponseDTO>> getTiposServicoInativos() {
		List<TipoServicoResponseDTO> tiposServico = tipoServicoService.findTiposServicoInativos();
		return ResponseEntity.ok(tiposServico);
	}
	
	@Override
	public ResponseEntity<List<String>> getAllCategorias() {
		List<String> categorias = tipoServicoService.findAllCategorias();
		return ResponseEntity.ok(categorias);
	}
	
	@Override
	public ResponseEntity<TipoServicoResponseDTO> ativarTipoServico(
			@PathVariable Long id) {
		TipoServicoResponseDTO tipoServico = tipoServicoService.ativarTipoServico(id);
		return ResponseEntity.ok(tipoServico);
	}
	
	@Override
	public ResponseEntity<TipoServicoResponseDTO> inativarTipoServico(
			@PathVariable Long id) {
		TipoServicoResponseDTO tipoServico = tipoServicoService.inativarTipoServico(id);
		return ResponseEntity.ok(tipoServico);
	}
}