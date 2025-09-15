package com.ontimeos.ms.controller;

import com.ontimeos.ms.controller.interfaces.IOrdemServicoController;
import com.ontimeos.ms.dto.*;
import com.ontimeos.ms.enumerator.StatusOS;
import com.ontimeos.ms.service.AssinaturaOSService;
import com.ontimeos.ms.service.FotoOSService;
import com.ontimeos.ms.service.OrdemServicoService;
import com.ontimeos.ms.service.PdfGenerationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/**
 * Controller principal responsável pelo gerenciamento de ordens de serviço.
 * Fornece endpoints para CRUD de OS, controle de status e geração de relatórios.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */

@RestController
@RequestMapping("/api/ordens-servico")
public class OrdemServicoController implements IOrdemServicoController {
	
	@Autowired
	private OrdemServicoService ordemServicoService;
	
	@Autowired
	private PdfGenerationService pdfGenerationService;
	
	@Autowired
	private FotoOSService fotoOSService;
	
	@Autowired
	private AssinaturaOSService assinaturaOSService;
	
	
	@Override
	public ResponseEntity<List<OrdemServicoResponseDTO>> getAllOrdensServico(
			@RequestParam(required = false) Long tecnicoId,
			@RequestParam(required = false) Long clienteId,
			@RequestParam(required = false) StatusOS status,
			@RequestParam(required = false) String searchTerm) {
		
		List<OrdemServicoResponseDTO> ordens = ordemServicoService.findAllOrdensServico(tecnicoId, clienteId, status, searchTerm);
		return ResponseEntity.ok(ordens);
	}
	
	@Override
	public ResponseEntity<OrdemServicoResponseDTO> getOrdemServicoById(
			@PathVariable Long id) {
		OrdemServicoResponseDTO ordem = ordemServicoService.findOrdemServicoById(id);
		return ResponseEntity.ok(ordem);
	}
	
	@Override
	public ResponseEntity<OrdemServicoResponseDTO> createOrdemServico(
			@RequestBody OrdemServicoRequestDTO ordemServicoRequestDTO) {
		
		OrdemServicoResponseDTO savedOrdemServico = ordemServicoService.createOrdemServico(ordemServicoRequestDTO);
		return ResponseEntity.status(HttpStatus.CREATED).body(savedOrdemServico);
	}
	
	
	@Override
	public ResponseEntity<OrdemServicoResponseDTO> updateOrdemServico(
			@PathVariable Long id,
			@RequestBody OrdemServicoRequestDTO ordemServicoRequestDTO) {
		
		OrdemServicoResponseDTO updatedOrdemServico = ordemServicoService.updateOrdemServico(id, ordemServicoRequestDTO);
		return ResponseEntity.ok(updatedOrdemServico);
	}
	
	@Override
	public ResponseEntity<Void> deleteOrdemServico(
			@PathVariable Long id) {
		
		ordemServicoService.deleteOrdemServico(id);
		return ResponseEntity.noContent().build();
	}
	
	@Override
	public ResponseEntity<Void> updateOrdemServicoStatus(
			@PathVariable Long id,
			@RequestBody StatusUpdateRequest statusUpdateRequest) {
		ordemServicoService.updateOrdemServicoStatus(id, statusUpdateRequest.status());
		return ResponseEntity.ok().build();
	}
	
	@Override
	public ResponseEntity<String> getNextOrdemServicoNumber() {
		String nextNumber = ordemServicoService.getNextOsNumber();
		if (nextNumber != null) {
			return ResponseEntity.ok(nextNumber);
		} else {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Não foi possível gerar o próximo número da OS.");
		}
	}
	
	@Override
	public ResponseEntity<byte[]> generateOsPdf(
			@PathVariable Long id) {
		try {
			ordemServicoService.updateDataHoraEmissao(id);
			
		OrdemServicoResponseDTO osData = ordemServicoService.findOrdemServicoById(id);
		if (osData == null) {
			return ResponseEntity.notFound().build();
		}
		
		System.out.println("Data de Emissão para o PDF: " + osData.dataHoraEmissao());
		
		List<FotoOSResponseDTO> fotos = fotoOSService.findFotosByOrdemServicoId(id);
		Optional<AssinaturaOSResponseDTO> assinatura = assinaturaOSService.findAssinaturaByOrdemServicoId(id);
		
		osData = new OrdemServicoResponseDTO(
			osData.id(),
			osData.numeroOS(),
			osData.status(),
			osData.prioridade(),
			osData.dataAbertura(),
			osData.dataAgendamento(),
			osData.dataFechamento(),
			osData.dataHoraEmissao(),
			osData.cliente(),
			osData.equipamento(),
			osData.tecnicoAtribuido(),
			osData.problemaRelatado(),
			osData.analiseFalha(),
			osData.solucaoAplicada(),
			osData.registrosTempo(),
			osData.registrosDeslocamento(),
			osData.itensUtilizados(),
			fotos,
			assinatura.orElse(null)
		);
			
			byte[] pdfBytes = pdfGenerationService.generateOsReportPdf(osData);
			
			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_PDF);
			headers.setContentDispositionFormData("filename", "relatorio_os_" + osData.numeroOS() + ".pdf");
			headers.setContentLength(pdfBytes.length);
			
			return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);
			
		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
		}
	}
}




