package com.ontimeos.ms.service;

import com.ontimeos.ms.dto.RegistroDeslocamentoRequestDTO;
import com.ontimeos.ms.dto.RegistroDeslocamentoResponseDTO;
import com.ontimeos.ms.exception.BusinessException;
import com.ontimeos.ms.exception.ResourceNotFoundException;
import com.ontimeos.ms.model.OrdemServico;
import com.ontimeos.ms.model.RegistroDeslocamento;
import com.ontimeos.ms.model.Usuario;
import com.ontimeos.ms.repository.OrdemServicoRepository;
import com.ontimeos.ms.repository.RegistroDeslocamentoRepository;
import com.ontimeos.ms.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service responsável pelo controle de deslocamentos dos técnicos.
 * Gerencia registros de quilometragem, custos de viagem e informações de deslocamento.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RegistroDeslocamentoService {

    private final RegistroDeslocamentoRepository registroDeslocamentoRepository;
    private final OrdemServicoRepository ordemServicoRepository;
    private final UsuarioRepository usuarioRepository;
	
    public List<RegistroDeslocamentoResponseDTO> findRegistrosDeslocamentoByOrdemServicoId(Long ordemServicoId) {
        log.debug("Buscando registros de deslocamento para OS ID: {}", ordemServicoId);
        
        validateOrdemServicoId(ordemServicoId);
        
        List<RegistroDeslocamento> registros = registroDeslocamentoRepository.findByOrdemServicoId(ordemServicoId);
        log.debug("Encontrados {} registros de deslocamento para OS ID: {}", registros.size(), ordemServicoId);
        
        return registros.stream()
                .map(RegistroDeslocamentoResponseDTO::fromEntity)
                .collect(Collectors.toList());
    }
	
    public RegistroDeslocamentoResponseDTO findRegistroDeslocamentoById(Long id) {
        log.debug("Buscando registro de deslocamento por ID: {}", id);
        
        validateRegistroId(id);
        
        RegistroDeslocamento registro = registroDeslocamentoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Registro de Deslocamento não encontrado com ID: " + id));
        
        log.debug("Registro de deslocamento encontrado: ID {}", id);
        return RegistroDeslocamentoResponseDTO.fromEntity(registro);
    }
	
    @Transactional
    public RegistroDeslocamentoResponseDTO createRegistroDeslocamento(RegistroDeslocamentoRequestDTO registroDeslocamentoRequestDTO) {
        log.info("Criando novo registro de deslocamento para OS ID: {}", registroDeslocamentoRequestDTO.ordemServicoId());
        
        validateCreateRegistroRequest(registroDeslocamentoRequestDTO);
        
        OrdemServico ordemServico = findOrdemServicoById(registroDeslocamentoRequestDTO.ordemServicoId());
        Usuario tecnico = findTecnicoById(registroDeslocamentoRequestDTO.tecnicoId());
        
        RegistroDeslocamento novoRegistro = createRegistroFromRequest(registroDeslocamentoRequestDTO, ordemServico, tecnico);
        RegistroDeslocamento savedRegistro = registroDeslocamentoRepository.save(novoRegistro);
        
        log.info("Registro de deslocamento criado com sucesso - ID: {}, OS ID: {}", savedRegistro.getId(), ordemServico.getId());
        return RegistroDeslocamentoResponseDTO.fromEntity(savedRegistro);
    }
	
    @Transactional
    public RegistroDeslocamentoResponseDTO updateRegistroDeslocamento(Long id, RegistroDeslocamentoRequestDTO registroDeslocamentoRequestDTO) {
        log.info("Atualizando registro de deslocamento ID: {}", id);
        
        validateRegistroId(id);
        validateUpdateRegistroRequest(registroDeslocamentoRequestDTO);
        
        RegistroDeslocamento existingRegistro = findRegistroById(id);
        OrdemServico ordemServico = findOrdemServicoById(registroDeslocamentoRequestDTO.ordemServicoId());
        Usuario tecnico = findTecnicoById(registroDeslocamentoRequestDTO.tecnicoId());
        
        updateRegistroFields(existingRegistro, registroDeslocamentoRequestDTO, ordemServico, tecnico);
        
        RegistroDeslocamento updatedRegistro = registroDeslocamentoRepository.save(existingRegistro);
        log.info("Registro de deslocamento atualizado com sucesso - ID: {}", id);
        
        return RegistroDeslocamentoResponseDTO.fromEntity(updatedRegistro);
    }
	
    @Transactional
    public void deleteRegistroDeslocamento(Long id) {
        log.info("Removendo registro de deslocamento ID: {}", id);
        
        validateRegistroId(id);
        
        if (!registroDeslocamentoRepository.existsById(id)) {
            throw new ResourceNotFoundException("Registro de Deslocamento não encontrado com ID: " + id);
        }
        
        registroDeslocamentoRepository.deleteById(id);
        log.info("Registro de deslocamento removido com sucesso - ID: {}", id);
    }
	
    private Double calculateTotalKm(Double kmInicial, Double kmFinal) {
        if (kmInicial == null || kmFinal == null) {
            return null;
        }
        
        if (kmFinal < kmInicial) {
            log.warn("Quilometragem final ({}) é menor que a inicial ({}), retornando 0", kmFinal, kmInicial);
            return 0.0;
        }
        
        return kmFinal - kmInicial;
    }
	
    private void validateOrdemServicoId(Long ordemServicoId) {
        if (ordemServicoId == null || ordemServicoId <= 0) {
            throw new IllegalArgumentException("ID da Ordem de Serviço deve ser um número positivo");
        }
    }
	
    private void validateRegistroId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID do registro deve ser um número positivo");
        }
    }
	
    private void validateTecnicoId(Long tecnicoId) {
        if (tecnicoId == null || tecnicoId <= 0) {
            throw new IllegalArgumentException("ID do técnico deve ser um número positivo");
        }
    }
	
    private void validateCreateRegistroRequest(RegistroDeslocamentoRequestDTO requestDTO) {
        if (requestDTO == null) {
            throw new IllegalArgumentException("Dados do registro não podem ser nulos");
        }
        
        if (requestDTO.ordemServicoId() == null || requestDTO.ordemServicoId() <= 0) {
            throw new IllegalArgumentException("ID da Ordem de Serviço é obrigatório e deve ser positivo");
        }
        
        if (requestDTO.tecnicoId() == null || requestDTO.tecnicoId() <= 0) {
            throw new IllegalArgumentException("ID do técnico é obrigatório e deve ser positivo");
        }
        
        if (requestDTO.data() == null) {
            throw new BusinessException("A data do deslocamento é obrigatória.");
        }
        
        if (requestDTO.placaVeiculo() == null || requestDTO.placaVeiculo().trim().isEmpty()) {
            throw new BusinessException("A placa do veículo é obrigatória.");
        }
    }
	
    private void validateUpdateRegistroRequest(RegistroDeslocamentoRequestDTO requestDTO) {
        if (requestDTO == null) {
            throw new IllegalArgumentException("Dados do registro não podem ser nulos");
        }
        
        if (requestDTO.ordemServicoId() == null || requestDTO.ordemServicoId() <= 0) {
            throw new IllegalArgumentException("ID da Ordem de Serviço é obrigatório e deve ser positivo");
        }
        
        if (requestDTO.tecnicoId() == null || requestDTO.tecnicoId() <= 0) {
            throw new IllegalArgumentException("ID do técnico é obrigatório e deve ser positivo");
        }
        
        if (requestDTO.data() == null) {
            throw new BusinessException("A data do deslocamento é obrigatória.");
        }
        
        if (requestDTO.placaVeiculo() == null || requestDTO.placaVeiculo().trim().isEmpty()) {
            throw new BusinessException("A placa do veículo é obrigatória.");
        }
    }
	
    private OrdemServico findOrdemServicoById(Long ordemServicoId) {
        return ordemServicoRepository.findById(ordemServicoId)
                .orElseThrow(() -> new ResourceNotFoundException("Ordem de Serviço não encontrada com ID: " + ordemServicoId));
    }
	
    private Usuario findTecnicoById(Long tecnicoId) {
        return usuarioRepository.findById(tecnicoId)
                .orElseThrow(() -> new ResourceNotFoundException("Técnico não encontrado com ID: " + tecnicoId));
    }
	
    private RegistroDeslocamento findRegistroById(Long id) {
        return registroDeslocamentoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Registro de Deslocamento não encontrado com ID: " + id));
    }
	
    private RegistroDeslocamento createRegistroFromRequest(RegistroDeslocamentoRequestDTO requestDTO, 
                                                          OrdemServico ordemServico, Usuario tecnico) {
        RegistroDeslocamento registro = requestDTO.toEntity();
        registro.setOrdemServico(ordemServico);
        registro.setTecnico(tecnico);
        registro.setTotalKm(calculateTotalKm(requestDTO.kmInicial(), requestDTO.kmFinal()));
        return registro;
    }

    private void updateRegistroFields(RegistroDeslocamento registro, RegistroDeslocamentoRequestDTO requestDTO,
                                     OrdemServico ordemServico, Usuario tecnico) {
        registro.setOrdemServico(ordemServico);
        registro.setTecnico(tecnico);
        registro.setData(requestDTO.data());
        registro.setPlacaVeiculo(requestDTO.placaVeiculo());
        registro.setKmInicial(requestDTO.kmInicial());
        registro.setKmFinal(requestDTO.kmFinal());
        registro.setSaidaDe(requestDTO.saidaDe());
        registro.setChegadaEm(requestDTO.chegadaEm());
        registro.setTotalKm(calculateTotalKm(requestDTO.kmInicial(), requestDTO.kmFinal()));
    }
}