package com.ontimeos.ms.service;

import com.ontimeos.ms.dto.EquipamentoRequestDTO;
import com.ontimeos.ms.dto.EquipamentoResponseDTO;
import com.ontimeos.ms.exception.BusinessException;
import com.ontimeos.ms.exception.ResourceNotFoundException;
import com.ontimeos.ms.model.Cliente;
import com.ontimeos.ms.model.Empresa;
import com.ontimeos.ms.model.Equipamento;
import com.ontimeos.ms.repository.ClienteRepository;
import com.ontimeos.ms.repository.EmpresaRepository;
import com.ontimeos.ms.repository.EquipamentoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service responsável pelo gerenciamento de equipamentos dos clientes.
 * Fornece operações CRUD e validações para máquinas e veículos.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EquipamentoService {

	private final EquipamentoRepository equipamentoRepository;
	private final ClienteRepository clienteRepository;
	private final EmpresaRepository empresaRepository;
	
	public List<EquipamentoResponseDTO> findAllEquipamentos(Long clienteId, String searchTerm) {
		log.debug("Buscando equipamentos com filtros - clienteId: {}, termo: {}", clienteId, searchTerm);
		
		List<Equipamento> equipamentos = equipamentoRepository.findAllWithFilters(clienteId, searchTerm);
		log.debug("Encontrados {} equipamentos", equipamentos.size());
		
		return equipamentos.stream()
				.map(EquipamentoResponseDTO::fromEntity)
				.collect(Collectors.toList());
	}
	
	public List<EquipamentoResponseDTO> findEquipamentosByClienteId(Long clienteId) {
		log.debug("Buscando equipamentos do cliente ID: {}", clienteId);
		
		validateClienteId(clienteId);
		
		if (!clienteRepository.existsById(clienteId)) {
			throw new ResourceNotFoundException("Cliente não encontrado com ID: " + clienteId);
		}
		
		List<Equipamento> equipamentos = equipamentoRepository.findByClienteId(clienteId);
		log.debug("Encontrados {} equipamentos para o cliente ID: {}", equipamentos.size(), clienteId);
		
		return equipamentos.stream()
				.map(EquipamentoResponseDTO::fromEntity)
				.collect(Collectors.toList());
	}
	
	public EquipamentoResponseDTO findEquipamentoById(Long id) {
		log.debug("Buscando equipamento por ID: {}", id);
		
		validateEquipamentoId(id);
		
		Equipamento equipamento = findEquipamentoEntityById(id);
		
		log.debug("Equipamento encontrado: {} - {}", equipamento.getTipo(), equipamento.getMarcaModelo());
		return EquipamentoResponseDTO.fromEntity(equipamento);
	}
	
	@Transactional
	public EquipamentoResponseDTO createEquipamento(EquipamentoRequestDTO equipamentoRequestDTO, Long empresaId) {
		log.info("Criando novo equipamento: {} - {} para empresa ID: {}", equipamentoRequestDTO.tipo(), equipamentoRequestDTO.marcaModelo(), empresaId);
		
		validateCreateEquipamentoRequest(equipamentoRequestDTO, empresaId);
		
		if (equipamentoRequestDTO.numeroSerieChassi() != null && !equipamentoRequestDTO.numeroSerieChassi().trim().isEmpty()) {
			if (equipamentoRepository.findByNumeroSerieChassi(equipamentoRequestDTO.numeroSerieChassi()).isPresent()) {
				throw new BusinessException("Já existe um equipamento com o número de série/chassi: " + equipamentoRequestDTO.numeroSerieChassi());
			}
		}
		
		Cliente cliente = findClienteById(equipamentoRequestDTO.clienteId());
		Empresa empresa = findEmpresaById(empresaId);
		
		Equipamento equipamento = equipamentoRequestDTO.toEntity();
		equipamento.setCliente(cliente);
		equipamento.setEmpresa(empresa);
		
		Equipamento savedEquipamento = equipamentoRepository.save(equipamento);
		log.info("Equipamento criado com sucesso - ID: {}, Tipo: {}, Empresa: {}", savedEquipamento.getId(), savedEquipamento.getTipo(), empresa.getNomeFantasia());
		
		return EquipamentoResponseDTO.fromEntity(savedEquipamento);
	}
	
	@Transactional
	public EquipamentoResponseDTO updateEquipamento(Long id, EquipamentoRequestDTO equipamentoRequestDTO, Long empresaId) {
		log.info("Atualizando equipamento ID: {} para empresa ID: {}", id, empresaId);
		
		validateEquipamentoId(id);
		validateUpdateEquipamentoRequest(equipamentoRequestDTO, empresaId);
		
		Equipamento existingEquipamento = findEquipamentoEntityById(id);
		Cliente cliente = findClienteById(equipamentoRequestDTO.clienteId());
		Empresa empresa = findEmpresaById(empresaId);
		
		if (equipamentoRequestDTO.numeroSerieChassi() != null && !equipamentoRequestDTO.numeroSerieChassi().trim().isEmpty()) {
			if (!existingEquipamento.getNumeroSerieChassi().equals(equipamentoRequestDTO.numeroSerieChassi())) {
				if (equipamentoRepository.findByNumeroSerieChassi(equipamentoRequestDTO.numeroSerieChassi()).isPresent()) {
					throw new BusinessException("Já existe um equipamento com o número de série/chassi: " + equipamentoRequestDTO.numeroSerieChassi());
				}
			}
		}
		
		updateEquipamentoFields(existingEquipamento, equipamentoRequestDTO, cliente, empresa);
		
		Equipamento updatedEquipamento = equipamentoRepository.save(existingEquipamento);
		log.info("Equipamento atualizado com sucesso - ID: {}, Empresa: {}", id, empresa.getNomeFantasia());
		
		return EquipamentoResponseDTO.fromEntity(updatedEquipamento);
	}

	@Transactional
	public void deleteEquipamento(Long id) {
		log.info("Removendo equipamento ID: {}", id);
		
		validateEquipamentoId(id);
		
		Equipamento equipamento = findEquipamentoEntityById(id);
		
		try {
			equipamentoRepository.delete(equipamento);
			equipamentoRepository.flush();
			log.info("Equipamento removido com sucesso - ID: {}", id);
		} catch (DataIntegrityViolationException e) {
			log.error("Erro ao remover equipamento ID: {} - {}", id, e.getMessage());
			throw new BusinessException("Não é possível excluir este Equipamento, pois ele está vinculado a uma Ordem de Serviço existente.");
		}
	}
	
	private void validateEquipamentoId(Long id) {
		if (id == null || id <= 0) {
			throw new IllegalArgumentException("ID do equipamento deve ser um número positivo");
		}
	}

	private void validateClienteId(Long clienteId) {
		if (clienteId == null || clienteId <= 0) {
			throw new IllegalArgumentException("ID do cliente deve ser um número positivo");
		}
	}

	private void validateCreateEquipamentoRequest(EquipamentoRequestDTO requestDTO, Long empresaId) {
		if (requestDTO == null) {
			throw new IllegalArgumentException("Dados do equipamento não podem ser nulos");
		}
		
		if (empresaId == null || empresaId <= 0) {
			throw new IllegalArgumentException("ID da empresa é obrigatório e deve ser positivo");
		}
		
		if (requestDTO.clienteId() == null || requestDTO.clienteId() <= 0) {
			throw new IllegalArgumentException("ID do cliente é obrigatório e deve ser positivo");
		}
		
		if (requestDTO.tipo() == null || requestDTO.tipo().trim().isEmpty()) {
			throw new BusinessException("Tipo do equipamento é obrigatório.");
		}
		
		if (requestDTO.tipo().length() > 100) {
			throw new BusinessException("Tipo deve ter no máximo 100 caracteres.");
		}
		
		if (requestDTO.marcaModelo() == null || requestDTO.marcaModelo().trim().isEmpty()) {
			throw new BusinessException("Marca/Modelo do equipamento é obrigatório.");
		}
		
		if (requestDTO.marcaModelo().length() > 200) {
			throw new BusinessException("Marca/Modelo deve ter no máximo 200 caracteres.");
		}
		
		if (requestDTO.numeroSerieChassi() != null && requestDTO.numeroSerieChassi().length() > 100) {
			throw new BusinessException("Número de série/chassi deve ter no máximo 100 caracteres.");
		}
		
		if (requestDTO.horimetro() != null && requestDTO.horimetro() < 0) {
			throw new BusinessException("Horímetro deve ser positivo ou zero.");
		}
	}

	private void validateUpdateEquipamentoRequest(EquipamentoRequestDTO requestDTO, Long empresaId) {
		if (requestDTO == null) {
			throw new IllegalArgumentException("Dados do equipamento não podem ser nulos");
		}
		
		if (empresaId == null || empresaId <= 0) {
			throw new IllegalArgumentException("ID da empresa é obrigatório e deve ser positivo");
		}
		
		if (requestDTO.clienteId() == null || requestDTO.clienteId() <= 0) {
			throw new IllegalArgumentException("ID do cliente é obrigatório e deve ser positivo");
		}
		
		if (requestDTO.tipo() == null || requestDTO.tipo().trim().isEmpty()) {
			throw new BusinessException("Tipo do equipamento é obrigatório.");
		}
		
		if (requestDTO.tipo().length() > 100) {
			throw new BusinessException("Tipo deve ter no máximo 100 caracteres.");
		}
		
		if (requestDTO.marcaModelo() == null || requestDTO.marcaModelo().trim().isEmpty()) {
			throw new BusinessException("Marca/Modelo do equipamento é obrigatório.");
		}
		
		if (requestDTO.marcaModelo().length() > 200) {
			throw new BusinessException("Marca/Modelo deve ter no máximo 200 caracteres.");
		}
		
		if (requestDTO.numeroSerieChassi() != null && requestDTO.numeroSerieChassi().length() > 100) {
			throw new BusinessException("Número de série/chassi deve ter no máximo 100 caracteres.");
		}
		
		if (requestDTO.horimetro() != null && requestDTO.horimetro() < 0) {
			throw new BusinessException("Horímetro deve ser positivo ou zero.");
		}
	}

	private Cliente findClienteById(Long clienteId) {
		return clienteRepository.findById(clienteId)
				.orElseThrow(() -> new ResourceNotFoundException("Cliente não encontrado com ID: " + clienteId));
	}
	
	private Empresa findEmpresaById(Long empresaId) {
		return empresaRepository.findById(empresaId)
				.orElseThrow(() -> new ResourceNotFoundException("Empresa não encontrada com ID: " + empresaId));
	}

	private Equipamento findEquipamentoEntityById(Long id) {
		return equipamentoRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Equipamento não encontrado com ID: " + id));
	}
	
	private void updateEquipamentoFields(Equipamento equipamento, EquipamentoRequestDTO requestDTO, Cliente cliente, Empresa empresa) {
		equipamento.setTipo(requestDTO.tipo());
		equipamento.setMarcaModelo(requestDTO.marcaModelo());
		equipamento.setNumeroSerieChassi(requestDTO.numeroSerieChassi());
		equipamento.setHorimetro(requestDTO.horimetro());
		equipamento.setCliente(cliente);
		equipamento.setEmpresa(empresa);
	}
	
	public List<EquipamentoResponseDTO> findEquipamentosByTipo(String tipo) {
		log.debug("Buscando equipamentos por tipo: {}", tipo);
		
		if (tipo == null || tipo.trim().isEmpty()) {
			throw new IllegalArgumentException("Tipo não pode ser nulo ou vazio");
		}
		
		List<Equipamento> equipamentos = equipamentoRepository.findByTipo(tipo);
		log.debug("Encontrados {} equipamentos do tipo: {}", equipamentos.size(), tipo);
		
		return equipamentos.stream()
				.map(EquipamentoResponseDTO::fromEntity)
				.collect(Collectors.toList());
	}
	
	public List<String> findAllTipos() {
		log.debug("Buscando todos os tipos de equipamentos");
		
		List<String> tipos = equipamentoRepository.findDistinctTipos();
		log.debug("Encontrados {} tipos de equipamentos", tipos.size());
		
		return tipos;
	}
	
	public Long countEquipamentosByClienteId(Long clienteId) {
		log.debug("Contando equipamentos do cliente ID: {}", clienteId);
		
		validateClienteId(clienteId);
		
		if (!clienteRepository.existsById(clienteId)) {
			throw new ResourceNotFoundException("Cliente não encontrado com ID: " + clienteId);
		}
		
		Long count = equipamentoRepository.countByClienteId(clienteId);
		log.debug("Cliente ID: {} possui {} equipamentos", clienteId, count);
		
		return count;
	}
	
	public EquipamentoResponseDTO findEquipamentoByNumeroSerieChassi(String numeroSerieChassi) {
		log.debug("Buscando equipamento por número de série/chassi: {}", numeroSerieChassi);
		
		if (numeroSerieChassi == null || numeroSerieChassi.trim().isEmpty()) {
			throw new IllegalArgumentException("Número de série/chassi não pode ser nulo ou vazio");
		}
		
		Equipamento equipamento = equipamentoRepository.findByNumeroSerieChassi(numeroSerieChassi)
				.orElseThrow(() -> new ResourceNotFoundException("Equipamento não encontrado com número de série/chassi: " + numeroSerieChassi));
		
		log.debug("Equipamento encontrado: {} - {}", equipamento.getTipo(), equipamento.getMarcaModelo());
		return EquipamentoResponseDTO.fromEntity(equipamento);
	}
}