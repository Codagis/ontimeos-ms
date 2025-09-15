package com.ontimeos.ms.controller;

import com.ontimeos.ms.controller.interfaces.IClienteController;
import com.ontimeos.ms.dto.ClienteRequestDTO;
import com.ontimeos.ms.dto.ClienteResponseDTO;
import com.ontimeos.ms.service.ClienteService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller responsável pelo gerenciamento de clientes do sistema.
 * Fornece endpoints para CRUD de clientes e exportação de dados.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */

@RestController
@RequestMapping("/api/clientes")
public class ClienteController implements IClienteController {
	
	@Autowired
	private ClienteService clienteService;
	
	@Override
	public ResponseEntity<Resource> getFile() {
		String filename = "clientes.xls";
		InputStreamResource file = new InputStreamResource(clienteService.load());
		
		return ResponseEntity.ok()
				.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
				.contentType(MediaType.parseMediaType("application/vnd.ms-excel"))
				.body(file);
	}
	
	@Override
	public ResponseEntity<List<ClienteResponseDTO>> getAllClientes(
			@RequestParam(required = false) String searchTerm,
			@RequestParam(required = false) String tipoCliente) {
		List<ClienteResponseDTO> clientes = clienteService.findAllClientes(searchTerm, tipoCliente);
		return ResponseEntity.ok(clientes);
	}
	
	@Override
	public ResponseEntity<ClienteResponseDTO> getClienteById(
			@PathVariable Long id) {
		ClienteResponseDTO cliente = clienteService.findClienteById(id);
		return ResponseEntity.ok(cliente);
	}
	
	@Override
	public ResponseEntity<ClienteResponseDTO> createCliente(
			@Valid @RequestBody ClienteRequestDTO clienteRequestDTO) {
		ClienteResponseDTO savedCliente = clienteService.createCliente(clienteRequestDTO);
		return ResponseEntity.status(HttpStatus.CREATED).body(savedCliente);
	}
	
	@Override
	public ResponseEntity<ClienteResponseDTO> updateCliente(
			@PathVariable Long id,
			@Valid @RequestBody ClienteRequestDTO clienteRequestDTO) {
		ClienteResponseDTO updatedCliente = clienteService.updateCliente(id, clienteRequestDTO);
		return ResponseEntity.ok(updatedCliente);
	}
	
	@Override
	public ResponseEntity<Void> deleteCliente(
			@PathVariable Long id) {
		clienteService.deleteCliente(id);
		return ResponseEntity.noContent().build();
	}
	
	@Override
	public ResponseEntity<ClienteResponseDTO> getClienteByCpfCnpj(
			@PathVariable String cpfCnpj) {
		ClienteResponseDTO cliente = clienteService.findClienteByCpfCnpj(cpfCnpj);
		return ResponseEntity.ok(cliente);
	}
	
	@Override
	public ResponseEntity<ClienteResponseDTO> getClienteByEmail(
			@PathVariable String email) {
		ClienteResponseDTO cliente = clienteService.findClienteByEmail(email);
		return ResponseEntity.ok(cliente);
	}
	
	@Override
	public ResponseEntity<List<ClienteResponseDTO>> getClientesByTipo(
			@PathVariable String tipoCliente) {
		List<ClienteResponseDTO> clientes = clienteService.findClientesByTipo(tipoCliente);
		return ResponseEntity.ok(clientes);
	}
	
	@Override
	public ResponseEntity<List<ClienteResponseDTO>> getClientesAtivos() {
		List<ClienteResponseDTO> clientes = clienteService.findClientesAtivos();
		return ResponseEntity.ok(clientes);
	}
	
	@Override
	public ResponseEntity<List<ClienteResponseDTO>> getClientesInativos() {
		List<ClienteResponseDTO> clientes = clienteService.findClientesInativos();
		return ResponseEntity.ok(clientes);
	}
	
	@Override
	public ResponseEntity<ClienteResponseDTO> ativarCliente(
			@PathVariable Long id) {
		ClienteResponseDTO cliente = clienteService.ativarCliente(id);
		return ResponseEntity.ok(cliente);
	}
	
	@Override
	public ResponseEntity<ClienteResponseDTO> inativarCliente(
			@PathVariable Long id) {
		ClienteResponseDTO cliente = clienteService.inativarCliente(id);
		return ResponseEntity.ok(cliente);
	}
	
	@Override
	public ResponseEntity<Long> getClientesCountByTipo(
			@PathVariable String tipoCliente) {
		Long count = clienteService.countClientesByTipo(tipoCliente);
		return ResponseEntity.ok(count);
	}
}