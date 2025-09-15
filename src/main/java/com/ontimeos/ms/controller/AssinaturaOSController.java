package com.ontimeos.ms.controller;

import com.ontimeos.ms.controller.interfaces.IAssinaturaOSController;
import com.ontimeos.ms.dto.AssinaturaOSRequestDTO;
import com.ontimeos.ms.dto.AssinaturaOSResponseDTO;
import com.ontimeos.ms.service.AssinaturaOSService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

/**
 * Controller responsável pelo gerenciamento de assinaturas digitais de ordens de serviço.
 * Fornece endpoints para criar, consultar e excluir assinaturas de clientes e técnicos.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */

@RestController
@RequestMapping("/api/ordens-servico/{osId}/assinatura")
public class AssinaturaOSController implements IAssinaturaOSController {
	
	@Autowired
	private AssinaturaOSService assinaturaOSService;
	
	@Override
	public ResponseEntity<AssinaturaOSResponseDTO> getAssinaturaByOrdemServico(
			@PathVariable Long osId) {
		Optional<AssinaturaOSResponseDTO> assinatura = assinaturaOSService.findAssinaturaByOrdemServicoId(osId);
		return assinatura.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
	}
	
	@Override
	public ResponseEntity<AssinaturaOSResponseDTO> saveOrUpdateAssinatura(
			@PathVariable Long osId,
			@RequestBody AssinaturaOSRequestDTO requestDTO) {
		AssinaturaOSResponseDTO savedAssinatura = assinaturaOSService.saveOrUpdateAssinatura(osId, requestDTO);
		return ResponseEntity.ok(savedAssinatura);
	}
	
	@Override
	public ResponseEntity<Void> deleteAssinatura(
			@PathVariable Long osId) {
		assinaturaOSService.deleteAssinatura(osId);
		return ResponseEntity.noContent().build();
	}
}