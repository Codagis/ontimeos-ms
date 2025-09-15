package com.ontimeos.ms.service;

import com.ontimeos.ms.dto.ClienteRequestDTO;
import com.ontimeos.ms.dto.ClienteResponseDTO;
import com.ontimeos.ms.exception.BusinessException;
import com.ontimeos.ms.exception.ResourceNotFoundException;
import com.ontimeos.ms.model.Cliente;
import com.ontimeos.ms.model.Empresa;
import com.ontimeos.ms.repository.ClienteRepository;
import com.ontimeos.ms.util.ExcelHelper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayInputStream;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service responsável pelo gerenciamento de clientes do sistema.
 * Fornece operações CRUD, validações e geração de relatórios Excel.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ClienteService {
	
	private final ClienteRepository clienteRepository;
	private final EmpresaService empresaService;
	
	public ByteArrayInputStream generateExcelReport() {
		log.info("Gerando relatório Excel de clientes");
		
		List<Cliente> clientes = clienteRepository.findAll();
		log.debug("Total de clientes encontrados: {}", clientes.size());
		
		return ExcelHelper.clientesToExcel(clientes);
	}
	
	public ByteArrayInputStream load() {
		return generateExcelReport();
	}
	
	public List<ClienteResponseDTO> findAllClientes(String searchTerm, String tipoCliente) {
		log.debug("Buscando clientes com filtros - termo: {}, tipo: {}", searchTerm, tipoCliente);
		
		List<Cliente> clientes = clienteRepository.findAllWithFilters(searchTerm, tipoCliente);
		log.debug("Encontrados {} clientes", clientes.size());
		
		return clientes.stream()
				.map(ClienteResponseDTO::fromEntity)
				.collect(Collectors.toList());
	}
	
	public ClienteResponseDTO findClienteById(Long id) {
		log.debug("Buscando cliente por ID: {}", id);
		
		validateClienteId(id);
		
		Cliente cliente = findClienteEntityById(id);
		
		log.debug("Cliente encontrado: {}", cliente.getNomeCompleto());
		return ClienteResponseDTO.fromEntity(cliente);
	}
	
	@Transactional
	public ClienteResponseDTO createCliente(ClienteRequestDTO clienteRequestDTO) {
		log.info("Criando novo cliente: {}", clienteRequestDTO.nomeCompleto());
		
		validateCreateClienteRequest(clienteRequestDTO);
		
		Cliente cliente = clienteRequestDTO.toEntity();
		Empresa empresa = empresaService.buscarEmpresaPorIdEntidade(clienteRequestDTO.empresaId());
		cliente.setEmpresa(empresa);
		
		Cliente savedCliente = clienteRepository.save(cliente);
		
		log.info("Cliente criado com sucesso - ID: {}, Nome: {}", savedCliente.getId(), savedCliente.getNomeCompleto());
		return ClienteResponseDTO.fromEntity(savedCliente);
	}

	@Transactional
	public ClienteResponseDTO updateCliente(Long id, ClienteRequestDTO clienteRequestDTO) {
		log.info("Atualizando cliente ID: {}", id);
		
		validateClienteId(id);
		validateUpdateClienteRequest(clienteRequestDTO);
		
		Cliente existingCliente = findClienteEntityById(id);
		validateUniqueFieldsForUpdate(id, clienteRequestDTO);
		
		updateClienteFields(existingCliente, clienteRequestDTO);
		Empresa empresa = empresaService.buscarEmpresaPorIdEntidade(clienteRequestDTO.empresaId());
		existingCliente.setEmpresa(empresa);
		
		Cliente updatedCliente = clienteRepository.save(existingCliente);
		log.info("Cliente atualizado com sucesso - ID: {}", id);
		
		return ClienteResponseDTO.fromEntity(updatedCliente);
	}

	@Transactional
	public void deleteCliente(Long id) {
		log.info("Removendo cliente ID: {}", id);
		
		validateClienteId(id);
		
		Cliente cliente = findClienteEntityById(id);
		
		try {
			clienteRepository.delete(cliente);
			clienteRepository.flush();
			log.info("Cliente removido com sucesso - ID: {}", id);
		} catch (DataIntegrityViolationException e) {
			log.error("Erro ao remover cliente ID: {} - {}", id, e.getMessage());
			throw new BusinessException("Não é possível excluir o cliente, pois ele possui orçamentos ou ordens de serviço associados.");
		}
	}
	
	private void validateClienteId(Long id) {
		if (id == null || id <= 0) {
			throw new IllegalArgumentException("ID do cliente deve ser um número positivo");
		}
	}

	private void validateCreateClienteRequest(ClienteRequestDTO clienteRequestDTO) {
		if (clienteRequestDTO == null) {
			throw new IllegalArgumentException("Dados do cliente não podem ser nulos");
		}
		
		if (clienteRequestDTO.empresaId() == null) {
			throw new IllegalArgumentException("ID da empresa é obrigatório");
		}
		
		validateUniqueFieldsForCreate(clienteRequestDTO);
	}

	private void validateUpdateClienteRequest(ClienteRequestDTO clienteRequestDTO) {
		if (clienteRequestDTO == null) {
			throw new IllegalArgumentException("Dados do cliente não podem ser nulos");
		}
		
		if (clienteRequestDTO.empresaId() == null) {
			throw new IllegalArgumentException("ID da empresa é obrigatório");
		}
	}

	private void validateUniqueFieldsForCreate(ClienteRequestDTO clienteRequestDTO) {
		if (clienteRepository.findByCpfCnpj(clienteRequestDTO.cpfCnpj()).isPresent()) {
			throw new BusinessException("O CPF/CNPJ informado já está cadastrado.");
		}
		
		if (clienteRepository.findByEmail(clienteRequestDTO.email()).isPresent()) {
			throw new BusinessException("O e-mail informado já está cadastrado.");
		}
	}

	private void validateUniqueFieldsForUpdate(Long id, ClienteRequestDTO clienteRequestDTO) {
		clienteRepository.findByCpfCnpj(clienteRequestDTO.cpfCnpj())
				.ifPresent(cliente -> {
					if (!cliente.getId().equals(id)) {
						throw new BusinessException("O CPF/CNPJ informado já está cadastrado em outro cliente.");
					}
				});
		
		clienteRepository.findByEmail(clienteRequestDTO.email())
				.ifPresent(cliente -> {
					if (!cliente.getId().equals(id)) {
						throw new BusinessException("O e-mail informado já está cadastrado em outro cliente.");
					}
				});
	}
	
	private Cliente findClienteEntityById(Long id) {
		return clienteRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Cliente não encontrado com ID: " + id));
	}

	private void updateClienteFields(Cliente cliente, ClienteRequestDTO requestDTO) {
		cliente.setTipoCliente(requestDTO.tipoCliente());
		cliente.setNomeCompleto(requestDTO.nomeCompleto());
		cliente.setCpfCnpj(requestDTO.cpfCnpj());
		cliente.setEmail(requestDTO.email());
		cliente.setTelefonePrincipal(requestDTO.telefonePrincipal());
		cliente.setTelefoneAdicional(requestDTO.telefoneAdicional());
		cliente.setCep(requestDTO.cep());
		cliente.setRua(requestDTO.rua());
		cliente.setNumero(requestDTO.numero());
		cliente.setComplemento(requestDTO.complemento());
		cliente.setBairro(requestDTO.bairro());
		cliente.setCidade(requestDTO.cidade());
		cliente.setEstado(requestDTO.estado());
		cliente.setAtivo(requestDTO.ativo());
	}
	
	// Métodos adicionais para funcionalidades extras
	
	public ClienteResponseDTO findClienteByCpfCnpj(String cpfCnpj) {
		log.debug("Buscando cliente por CPF/CNPJ: {}", cpfCnpj);
		
		if (cpfCnpj == null || cpfCnpj.trim().isEmpty()) {
			throw new IllegalArgumentException("CPF/CNPJ não pode ser nulo ou vazio");
		}
		
		Cliente cliente = clienteRepository.findByCpfCnpj(cpfCnpj)
				.orElseThrow(() -> new ResourceNotFoundException("Cliente não encontrado com CPF/CNPJ: " + cpfCnpj));
		
		log.debug("Cliente encontrado: {}", cliente.getNomeCompleto());
		return ClienteResponseDTO.fromEntity(cliente);
	}
	
	public ClienteResponseDTO findClienteByEmail(String email) {
		log.debug("Buscando cliente por email: {}", email);
		
		if (email == null || email.trim().isEmpty()) {
			throw new IllegalArgumentException("Email não pode ser nulo ou vazio");
		}
		
		Cliente cliente = clienteRepository.findByEmail(email)
				.orElseThrow(() -> new ResourceNotFoundException("Cliente não encontrado com email: " + email));
		
		log.debug("Cliente encontrado: {}", cliente.getNomeCompleto());
		return ClienteResponseDTO.fromEntity(cliente);
	}
	
	public List<ClienteResponseDTO> findClientesByTipo(String tipoCliente) {
		log.debug("Buscando clientes por tipo: {}", tipoCliente);
		
		if (tipoCliente == null || tipoCliente.trim().isEmpty()) {
			throw new IllegalArgumentException("Tipo de cliente não pode ser nulo ou vazio");
		}
		
		List<Cliente> clientes = clienteRepository.findAllWithFilters(null, tipoCliente);
		log.debug("Encontrados {} clientes do tipo: {}", clientes.size(), tipoCliente);
		
		return clientes.stream()
				.map(ClienteResponseDTO::fromEntity)
				.collect(Collectors.toList());
	}
	
	public List<ClienteResponseDTO> findClientesAtivos() {
		log.debug("Buscando clientes ativos");
		
		List<Cliente> clientes = clienteRepository.findByAtivoTrue();
		log.debug("Encontrados {} clientes ativos", clientes.size());
		
		return clientes.stream()
				.map(ClienteResponseDTO::fromEntity)
				.collect(Collectors.toList());
	}
	
	public List<ClienteResponseDTO> findClientesInativos() {
		log.debug("Buscando clientes inativos");
		
		List<Cliente> clientes = clienteRepository.findByAtivoFalse();
		log.debug("Encontrados {} clientes inativos", clientes.size());
		
		return clientes.stream()
				.map(ClienteResponseDTO::fromEntity)
				.collect(Collectors.toList());
	}
	
	@Transactional
	public ClienteResponseDTO ativarCliente(Long id) {
		log.info("Ativando cliente ID: {}", id);
		
		validateClienteId(id);
		Cliente cliente = findClienteEntityById(id);
		cliente.setAtivo(true);
		
		Cliente updatedCliente = clienteRepository.save(cliente);
		log.info("Cliente ativado com sucesso - ID: {}", id);
		
		return ClienteResponseDTO.fromEntity(updatedCliente);
	}
	
	@Transactional
	public ClienteResponseDTO inativarCliente(Long id) {
		log.info("Inativando cliente ID: {}", id);
		
		validateClienteId(id);
		Cliente cliente = findClienteEntityById(id);
		cliente.setAtivo(false);
		
		Cliente updatedCliente = clienteRepository.save(cliente);
		log.info("Cliente inativado com sucesso - ID: {}", id);
		
		return ClienteResponseDTO.fromEntity(updatedCliente);
	}
	
	public Long countClientesByTipo(String tipoCliente) {
		log.debug("Contando clientes por tipo: {}", tipoCliente);
		
		if (tipoCliente == null || tipoCliente.trim().isEmpty()) {
			throw new IllegalArgumentException("Tipo de cliente não pode ser nulo ou vazio");
		}
		
		Long count = clienteRepository.countByTipoCliente(tipoCliente);
		log.debug("Encontrados {} clientes do tipo: {}", count, tipoCliente);
		
		return count;
	}
}

