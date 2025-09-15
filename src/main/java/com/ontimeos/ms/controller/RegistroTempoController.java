package com.ontimeos.ms.controller;

import com.ontimeos.ms.controller.interfaces.IRegistroTempoController;
import com.ontimeos.ms.dto.RegistroTempoRequestDTO;
import com.ontimeos.ms.dto.RegistroTempoResponseDTO;
import com.ontimeos.ms.service.RegistroTempoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller responsável pelo controle de tempo trabalhado pelos técnicos.
 * Fornece endpoints para iniciar, finalizar e gerenciar registros de tempo.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */

@RestController
@RequestMapping("/api/ordens-servico/{osId}/registros-tempo")
public class RegistroTempoController implements IRegistroTempoController {
	
	@Autowired
	private RegistroTempoService registroTempoService;
	
	@Override
	public ResponseEntity<List<RegistroTempoResponseDTO>> getRegistrosTempoByOrdemServico(
			@PathVariable Long osId) {
		List<RegistroTempoResponseDTO> registros = registroTempoService.findRegistrosTempoByOrdemServicoId(osId);
		return ResponseEntity.ok(registros);
	}
	
	@Override
	public ResponseEntity<RegistroTempoResponseDTO> getRegistroTempoById(
			@PathVariable Long osId,
			@PathVariable Long id) {
		RegistroTempoResponseDTO registro = registroTempoService.findRegistroTempoById(id);
		return ResponseEntity.ok(registro);
	}
	
	@Override
	public ResponseEntity<RegistroTempoResponseDTO> iniciarRegistroTempo(
			@PathVariable Long osId,
			@RequestBody RegistroTempoRequestDTO registroTempoRequestDTO) {
		RegistroTempoRequestDTO dtoWithOSId = new RegistroTempoRequestDTO(
				osId,
				registroTempoRequestDTO.tecnicoId(),
				registroTempoRequestDTO.horaInicio(),
				registroTempoRequestDTO.horaTermino()
		);
		RegistroTempoResponseDTO novoRegistro = registroTempoService.iniciarRegistroTempo(dtoWithOSId);
		return ResponseEntity.status(HttpStatus.CREATED).body(novoRegistro);
	}
	
	@Override
	public ResponseEntity<RegistroTempoResponseDTO> finalizarRegistroTempo(
			@PathVariable Long osId,
			@PathVariable Long id) {
		RegistroTempoResponseDTO registroFinalizado = registroTempoService.finalizarRegistroTempo(id);
		return ResponseEntity.ok(registroFinalizado);
	}
	
	@Override
	public ResponseEntity<Void> deleteRegistroTempo(
			@PathVariable Long osId,
			@PathVariable Long id) {
		registroTempoService.deleteRegistroTempo(id);
		return ResponseEntity.noContent().build();
	}
}