package com.ontimeos.ms.controller;

import com.ontimeos.ms.controller.interfaces.IFotoOSController;
import com.ontimeos.ms.dto.FotoOSResponseDTO;
import com.ontimeos.ms.dto.FotoOSUploadRequestDTO;
import com.ontimeos.ms.service.FotoOSService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller responsável pelo gerenciamento de fotos das ordens de serviço.
 * Fornece endpoints para upload, consulta e exclusão de imagens.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */

@RestController
@RequestMapping("/api/ordens-servico/{osId}/fotos")
public class FotoOSController implements IFotoOSController {
	
	@Autowired
	private FotoOSService fotoOSService;
	
	@Override
	public ResponseEntity<List<FotoOSResponseDTO>> getFotosByOrdemServico(
			@PathVariable Long osId) {
		List<FotoOSResponseDTO> fotos = fotoOSService.findFotosByOrdemServicoId(osId);
		return ResponseEntity.ok(fotos);
	}
	
	@Override
	public ResponseEntity<FotoOSResponseDTO> uploadFoto(
			@PathVariable Long osId,
			@RequestBody FotoOSUploadRequestDTO requestDTO) {
		FotoOSResponseDTO savedFoto = fotoOSService.saveFoto(osId, requestDTO);
		return ResponseEntity.status(HttpStatus.CREATED).body(savedFoto);
	}
	
	@Override
	public ResponseEntity<Void> deleteFoto(
			@PathVariable Long osId,
			@PathVariable Long fotoId) {
		fotoOSService.deleteFoto(fotoId);
		return ResponseEntity.noContent().build();
	}
}