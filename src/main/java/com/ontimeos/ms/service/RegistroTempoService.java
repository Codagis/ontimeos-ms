package com.ontimeos.ms.service;

import com.ontimeos.ms.dto.RegistroTempoRequestDTO;
import com.ontimeos.ms.dto.RegistroTempoResponseDTO;
import com.ontimeos.ms.exception.BusinessException;
import com.ontimeos.ms.exception.ResourceNotFoundException;
import com.ontimeos.ms.model.OrdemServico;
import com.ontimeos.ms.model.RegistroTempo;
import com.ontimeos.ms.model.Usuario;
import com.ontimeos.ms.repository.OrdemServicoRepository;
import com.ontimeos.ms.repository.RegistroTempoRepository;
import com.ontimeos.ms.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service responsável pelo controle de tempo trabalhado pelos técnicos.
 * Gerencia registros de início, término e cálculo de horas trabalhadas.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RegistroTempoService {

    private final RegistroTempoRepository registroTempoRepository;
    private final OrdemServicoRepository ordemServicoRepository;
    private final UsuarioRepository usuarioRepository;
	
    public List<RegistroTempoResponseDTO> findRegistrosTempoByOrdemServicoId(Long ordemServicoId) {
        log.debug("Buscando registros de tempo para OS ID: {}", ordemServicoId);
        
        validateOrdemServicoId(ordemServicoId);
        
        List<RegistroTempo> registros = registroTempoRepository.findByOrdemServicoId(ordemServicoId);
        log.debug("Encontrados {} registros de tempo para OS ID: {}", registros.size(), ordemServicoId);
        
        return registros.stream()
                .map(RegistroTempoResponseDTO::fromEntity)
                .collect(Collectors.toList());
    }
	
    public RegistroTempoResponseDTO findRegistroTempoById(Long id) {
        log.debug("Buscando registro de tempo por ID: {}", id);
        
        validateRegistroId(id);
        
        RegistroTempo registro = registroTempoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Registro de Tempo não encontrado com ID: " + id));
        
        log.debug("Registro de tempo encontrado: ID {}", id);
        return RegistroTempoResponseDTO.fromEntity(registro);
    }
	
    @Transactional
    public RegistroTempoResponseDTO iniciarRegistroTempo(RegistroTempoRequestDTO registroTempoRequestDTO) {
        log.info("Iniciando registro de tempo para OS ID: {}, Técnico ID: {}", 
                registroTempoRequestDTO.ordemServicoId(), registroTempoRequestDTO.tecnicoId());
        
        validateIniciarRegistroRequest(registroTempoRequestDTO);
        
        validateNoActiveRegistroExists(registroTempoRequestDTO.ordemServicoId(), registroTempoRequestDTO.tecnicoId());
        
        OrdemServico ordemServico = findOrdemServicoById(registroTempoRequestDTO.ordemServicoId());
        Usuario tecnico = findTecnicoById(registroTempoRequestDTO.tecnicoId());
        
        RegistroTempo novoRegistro = createRegistroTempo(ordemServico, tecnico);
        RegistroTempo savedRegistro = registroTempoRepository.save(novoRegistro);
        
        log.info("Registro de tempo iniciado com sucesso - ID: {}, OS ID: {}, Técnico: {}", 
                savedRegistro.getId(), ordemServico.getId(), tecnico.getNome());
        
        return RegistroTempoResponseDTO.fromEntity(savedRegistro);
    }
	
    @Transactional
    public RegistroTempoResponseDTO finalizarRegistroTempo(Long id) {
        log.info("Finalizando registro de tempo ID: {}", id);
        
        validateRegistroId(id);
        
        RegistroTempo registro = findRegistroById(id);
        validateRegistroNotFinished(registro);
        
        LocalDateTime horaTermino = LocalDateTime.now();
        registro.setHoraTermino(horaTermino);
        registro.setHorasTrabalhadas(calculateHours(registro.getHoraInicio(), horaTermino));
        
        RegistroTempo updatedRegistro = registroTempoRepository.save(registro);
        
        log.info("Registro de tempo finalizado com sucesso - ID: {}, Horas trabalhadas: {}", 
                id, updatedRegistro.getHorasTrabalhadas());
        
        return RegistroTempoResponseDTO.fromEntity(updatedRegistro);
    }
	
    @Transactional
    public void deleteRegistroTempo(Long id) {
        log.info("Removendo registro de tempo ID: {}", id);
        
        validateRegistroId(id);
        
        if (!registroTempoRepository.existsById(id)) {
            throw new ResourceNotFoundException("Registro de Tempo não encontrado com ID: " + id);
        }
        
        registroTempoRepository.deleteById(id);
        log.info("Registro de tempo removido com sucesso - ID: {}", id);
    }
	
    private Double calculateHours(LocalDateTime inicio, LocalDateTime termino) {
        if (inicio == null || termino == null) {
            return 0.0;
        }
        
        Duration duration = Duration.between(inicio, termino);
        return (double) duration.toMinutes() / 60.0;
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
	
    private void validateIniciarRegistroRequest(RegistroTempoRequestDTO requestDTO) {
        if (requestDTO == null) {
            throw new IllegalArgumentException("Dados do registro não podem ser nulos");
        }
        
        if (requestDTO.ordemServicoId() == null || requestDTO.ordemServicoId() <= 0) {
            throw new IllegalArgumentException("ID da Ordem de Serviço é obrigatório e deve ser positivo");
        }
        
        if (requestDTO.tecnicoId() == null || requestDTO.tecnicoId() <= 0) {
            throw new IllegalArgumentException("ID do técnico é obrigatório e deve ser positivo");
        }
    }
	
    private void validateNoActiveRegistroExists(Long ordemServicoId, Long tecnicoId) {
        Optional<RegistroTempo> registroAtivo = registroTempoRepository
                .findByOrdemServicoIdAndTecnicoIdAndHoraTerminoIsNull(ordemServicoId, tecnicoId);
        
        if (registroAtivo.isPresent()) {
            throw new BusinessException("Já existe um registro de tempo ativo para este técnico nesta OS.");
        }
    }
	
    private void validateRegistroNotFinished(RegistroTempo registro) {
        if (registro.getHoraTermino() != null) {
            throw new BusinessException("Este registro de tempo já foi finalizado.");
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
	
    private RegistroTempo findRegistroById(Long id) {
        return registroTempoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Registro de Tempo não encontrado com ID: " + id));
    }
	
    private RegistroTempo createRegistroTempo(OrdemServico ordemServico, Usuario tecnico) {
        RegistroTempo registro = new RegistroTempo();
        registro.setOrdemServico(ordemServico);
        registro.setTecnico(tecnico);
        registro.setHoraInicio(LocalDateTime.now());
        return registro;
    }
}