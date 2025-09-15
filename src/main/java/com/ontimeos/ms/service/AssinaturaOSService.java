package com.ontimeos.ms.service;

import com.ontimeos.ms.dto.AssinaturaOSRequestDTO;
import com.ontimeos.ms.dto.AssinaturaOSResponseDTO;
import com.ontimeos.ms.exception.ResourceNotFoundException;
import com.ontimeos.ms.model.AssinaturaOS;
import com.ontimeos.ms.model.OrdemServico;
import com.ontimeos.ms.repository.AssinaturaOSRepository;
import com.ontimeos.ms.repository.OrdemServicoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Service responsável pelo gerenciamento de assinaturas digitais de ordens de serviço.
 * Gerencia criação, atualização e consulta de assinaturas de clientes e técnicos.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AssinaturaOSService {
	
	private final AssinaturaOSRepository assinaturaOSRepository;
	private final OrdemServicoRepository ordemServicoRepository;

	public Optional<AssinaturaOSResponseDTO> findAssinaturaByOrdemServicoId(Long ordemServicoId) {
		log.debug("Buscando assinatura para OS ID: {}", ordemServicoId);
		
		validateOrdemServicoId(ordemServicoId);
		
		return assinaturaOSRepository.findByOrdemServicoId(ordemServicoId)
				.map(assinatura -> {
					log.debug("Assinatura encontrada para OS ID: {}", ordemServicoId);
					return AssinaturaOSResponseDTO.fromEntity(assinatura);
				});
	}

	@Transactional
	public AssinaturaOSResponseDTO saveOrUpdateAssinatura(Long ordemServicoId, AssinaturaOSRequestDTO requestDTO) {
		log.info("Salvando/atualizando assinatura para OS ID: {}", ordemServicoId);
		
		validateOrdemServicoId(ordemServicoId);
		validateRequestDTO(requestDTO);
		
		OrdemServico ordemServico = findOrdemServicoById(ordemServicoId);
		AssinaturaOS assinatura = findOrCreateAssinatura(ordemServicoId);
		
		updateAssinaturaData(assinatura, ordemServico, requestDTO);
		
		AssinaturaOS savedAssinatura = assinaturaOSRepository.save(assinatura);
		log.info("Assinatura salva/atualizada com sucesso para OS ID: {}", ordemServicoId);
		
		return AssinaturaOSResponseDTO.fromEntity(savedAssinatura);
	}

	@Transactional
	public void deleteAssinatura(Long osId) {
		log.info("Removendo assinatura da OS ID: {}", osId);
		
		validateOrdemServicoId(osId);
		
		Optional<AssinaturaOS> assinaturaOpt = assinaturaOSRepository.findByOrdemServicoId(osId);
		if (assinaturaOpt.isPresent()) {
			assinaturaOSRepository.delete(assinaturaOpt.get());
			log.info("Assinatura removida com sucesso da OS ID: {}", osId);
		} else {
			log.warn("Nenhuma assinatura encontrada para remoção na OS ID: {}", osId);
		}
	}

	private void validateOrdemServicoId(Long ordemServicoId) {
		if (ordemServicoId == null || ordemServicoId <= 0) {
			throw new IllegalArgumentException("ID da Ordem de Serviço deve ser um número positivo");
		}
	}

	private void validateRequestDTO(AssinaturaOSRequestDTO requestDTO) {
		if (requestDTO == null) {
			throw new IllegalArgumentException("Dados da assinatura não podem ser nulos");
		}
	}

	private OrdemServico findOrdemServicoById(Long ordemServicoId) {
		return ordemServicoRepository.findById(ordemServicoId)
				.orElseThrow(() -> new ResourceNotFoundException(
						"Ordem de Serviço não encontrada com ID: " + ordemServicoId));
	}

	private AssinaturaOS findOrCreateAssinatura(Long ordemServicoId) {
		return assinaturaOSRepository.findByOrdemServicoId(ordemServicoId)
				.orElse(new AssinaturaOS());
	}

	private void updateAssinaturaData(AssinaturaOS assinatura, OrdemServico ordemServico, AssinaturaOSRequestDTO requestDTO) {
		assinatura.setOrdemServico(ordemServico);
		requestDTO.updateEntity(assinatura);
		assinatura.setDataHoraColeta(LocalDateTime.now());
	}
}