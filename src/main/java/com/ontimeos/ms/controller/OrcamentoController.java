package com.ontimeos.ms.controller;

import com.ontimeos.ms.controller.interfaces.IOrcamentoController;
import com.ontimeos.ms.dto.OrcamentoRequestDTO;
import com.ontimeos.ms.dto.OrcamentoResponseDTO;
import com.ontimeos.ms.enumerator.StatusOrcamento;
import com.ontimeos.ms.service.OrcamentoService;
import com.ontimeos.ms.service.PdfGenerationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller responsável pelo gerenciamento de orçamentos do sistema.
 * Fornece endpoints para CRUD de orçamentos e geração de relatórios em PDF.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */

@RestController
@RequestMapping("/api/orcamentos")
public class OrcamentoController implements IOrcamentoController {
	
	@Autowired
	private OrcamentoService orçamentoService;
	
	@Autowired
	private OrcamentoService orcamentoService;
	
	@Autowired
	private PdfGenerationService pdfGenerationService;
	
	@Override
	public ResponseEntity<List<OrcamentoResponseDTO>> getAllOrcamentos(
			@RequestParam(required = false) Long clienteId,
			@RequestParam(required = false) StatusOrcamento status,
			@RequestParam(required = false) Long ordemServicoOrigemId,
			@RequestParam(required = false) String searchTerm) {
		
		List<OrcamentoResponseDTO> orçamentos = orçamentoService.findAllOrcamentos(clienteId, status, ordemServicoOrigemId, searchTerm);
		return ResponseEntity.ok(orçamentos);
	}
	
	@Override
	public ResponseEntity<OrcamentoResponseDTO> getOrcamentoById(
			@PathVariable Long id) {
		OrcamentoResponseDTO orçamento = orçamentoService.findOrcamentoById(id);
		return ResponseEntity.ok(orçamento);
	}
	
	@Override
	public ResponseEntity<OrcamentoResponseDTO> createOrcamento(
			@RequestBody OrcamentoRequestDTO orçamentoRequestDTO) {
		OrcamentoResponseDTO savedOrcamento = orçamentoService.createOrcamento(orçamentoRequestDTO);
		return ResponseEntity.status(HttpStatus.CREATED).body(savedOrcamento);
	}
	
	@Override
	public ResponseEntity<OrcamentoResponseDTO> updateOrcamento(
			@PathVariable Long id,
			@RequestBody OrcamentoRequestDTO orçamentoRequestDTO) {
		OrcamentoResponseDTO updatedOrcamento = orçamentoService.updateOrcamento(id, orçamentoRequestDTO);
		return ResponseEntity.ok(updatedOrcamento);
	}
	
	@Override
	public ResponseEntity<Void> deleteOrcamento(
			@PathVariable Long id) {
		orçamentoService.deleteOrcamento(id);
		return ResponseEntity.noContent().build();
	}
	
	@Override
	public ResponseEntity<byte[]> generateOrcamentoPdf(
			@PathVariable Long id) {
		try {
			
			OrcamentoResponseDTO orcamentoData = orcamentoService.findOrcamentoById(id);
			if (orcamentoData == null) {
				return ResponseEntity.notFound().build();
			}
			
			
			byte[] pdfBytes = pdfGenerationService.generateOrcamentoReportPdf(orcamentoData);
			
			
			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_PDF);
			headers.setContentDispositionFormData("filename", "Orçamento_" + orcamentoData.numeroOrcamento() + ".pdf");
			headers.setContentLength(pdfBytes.length);
			
			return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);
			
		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
		}
	}
	
	
}