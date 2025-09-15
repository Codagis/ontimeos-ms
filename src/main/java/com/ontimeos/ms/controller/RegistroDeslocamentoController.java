package com.ontimeos.ms.controller;

import com.ontimeos.ms.controller.interfaces.IRegistroDeslocamentoController;
import com.ontimeos.ms.dto.RegistroDeslocamentoRequestDTO;
import com.ontimeos.ms.dto.RegistroDeslocamentoResponseDTO;
import com.ontimeos.ms.service.RegistroDeslocamentoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller responsável pelo controle de deslocamentos dos técnicos.
 * Fornece endpoints para registrar quilometragem e custos de viagem.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */

@RestController
@RequestMapping("/api/ordens-servico/{osId}/registros-deslocamento")
public class RegistroDeslocamentoController implements IRegistroDeslocamentoController {
	
	@Autowired
	private RegistroDeslocamentoService registroDeslocamentoService;
	
	@Override
	public ResponseEntity<List<RegistroDeslocamentoResponseDTO>> getRegistrosDeslocamentoByOrdemServico(
			@PathVariable Long osId) {
		List<RegistroDeslocamentoResponseDTO> registros = registroDeslocamentoService.findRegistrosDeslocamentoByOrdemServicoId(osId);
		return ResponseEntity.ok(registros);
	}
	
	@Override
	public ResponseEntity<RegistroDeslocamentoResponseDTO> getRegistroDeslocamentoById(
			@PathVariable Long osId,
			@PathVariable Long id) {
		RegistroDeslocamentoResponseDTO registro = registroDeslocamentoService.findRegistroDeslocamentoById(id);
		return ResponseEntity.ok(registro);
	}
	
	@Override
	public ResponseEntity<RegistroDeslocamentoResponseDTO> createRegistroDeslocamento(
			@PathVariable Long osId,
			@RequestBody RegistroDeslocamentoRequestDTO registroDeslocamentoRequestDTO) {
		RegistroDeslocamentoRequestDTO dtoWithOSId = new RegistroDeslocamentoRequestDTO(
				osId,
				registroDeslocamentoRequestDTO.tecnicoId(),
				registroDeslocamentoRequestDTO.data(),
				registroDeslocamentoRequestDTO.placaVeiculo(),
				registroDeslocamentoRequestDTO.kmInicial(),
				registroDeslocamentoRequestDTO.kmFinal(),
				registroDeslocamentoRequestDTO.saidaDe(),
				registroDeslocamentoRequestDTO.chegadaEm()
		);
		RegistroDeslocamentoResponseDTO novoRegistro = registroDeslocamentoService.createRegistroDeslocamento(dtoWithOSId);
		return ResponseEntity.status(HttpStatus.CREATED).body(novoRegistro);
	}
	
	@Override
	public ResponseEntity<RegistroDeslocamentoResponseDTO> updateRegistroDeslocamento(
			@PathVariable Long osId,
			@PathVariable Long id,
			@RequestBody RegistroDeslocamentoRequestDTO registroDeslocamentoRequestDTO) {
		RegistroDeslocamentoResponseDTO updatedRegistro = registroDeslocamentoService.updateRegistroDeslocamento(id, registroDeslocamentoRequestDTO);
		return ResponseEntity.ok(updatedRegistro);
	}
	
	@Override
	public ResponseEntity<Void> deleteRegistroDeslocamento(
			@PathVariable Long osId,
			@PathVariable Long id) {
		registroDeslocamentoService.deleteRegistroDeslocamento(id);
		return ResponseEntity.noContent().build();
	}
}