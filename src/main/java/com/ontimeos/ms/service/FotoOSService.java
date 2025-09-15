package com.ontimeos.ms.service;

import com.ontimeos.ms.dto.FotoOSResponseDTO;
import com.ontimeos.ms.dto.FotoOSUploadRequestDTO;
import com.ontimeos.ms.exception.BusinessException;
import com.ontimeos.ms.exception.ResourceNotFoundException;
import com.ontimeos.ms.model.FotoOS;
import com.ontimeos.ms.model.OrdemServico;
import com.ontimeos.ms.repository.FotoOSRepository;
import com.ontimeos.ms.repository.OrdemServicoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service responsável pelo gerenciamento de fotos das ordens de serviço.
 * Gerencia upload, armazenamento e consulta de imagens em Base64.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FotoOSService {

    private final FotoOSRepository fotoOSRepository;
    private final OrdemServicoRepository ordemServicoRepository;
	
    public List<FotoOSResponseDTO> findFotosByOrdemServicoId(Long ordemServicoId) {
        log.debug("Buscando fotos para OS ID: {}", ordemServicoId);
        
        validateOrdemServicoId(ordemServicoId);
        
        List<FotoOS> fotos = fotoOSRepository.findByOrdemServicoId(ordemServicoId);
        log.debug("Encontradas {} fotos para OS ID: {}", fotos.size(), ordemServicoId);
        
        return fotos.stream()
                .map(FotoOSResponseDTO::fromEntity)
                .collect(Collectors.toList());
    }
	
    @Transactional
    public FotoOSResponseDTO saveFoto(Long ordemServicoId, FotoOSUploadRequestDTO requestDTO) {
        log.info("Salvando foto para OS ID: {}", ordemServicoId);
        
        validateOrdemServicoId(ordemServicoId);
        validateFotoRequest(requestDTO);
        
        OrdemServico ordemServico = findOrdemServicoById(ordemServicoId);
        FotoOS fotoOS = createFotoOSFromRequest(requestDTO, ordemServico);
        
        FotoOS savedFotoOS = fotoOSRepository.save(fotoOS);
        log.info("Foto salva com sucesso - ID: {}, OS ID: {}", savedFotoOS.getId(), ordemServicoId);
        
        return FotoOSResponseDTO.fromEntity(savedFotoOS);
    }

    @Transactional
    public void deleteFoto(Long fotoId) {
        log.info("Removendo foto ID: {}", fotoId);
        
        validateFotoId(fotoId);
        
        if (!fotoOSRepository.existsById(fotoId)) {
            throw new ResourceNotFoundException("Foto não encontrada com ID: " + fotoId);
        }
        
        fotoOSRepository.deleteById(fotoId);
        log.info("Foto removida com sucesso - ID: {}", fotoId);
    }

    private void validateOrdemServicoId(Long ordemServicoId) {
        if (ordemServicoId == null || ordemServicoId <= 0) {
            throw new IllegalArgumentException("ID da Ordem de Serviço deve ser um número positivo");
        }
    }

    private void validateFotoId(Long fotoId) {
        if (fotoId == null || fotoId <= 0) {
            throw new IllegalArgumentException("ID da foto deve ser um número positivo");
        }
    }

    private void validateFotoRequest(FotoOSUploadRequestDTO requestDTO) {
        if (requestDTO == null) {
            throw new IllegalArgumentException("Dados da foto não podem ser nulos");
        }
        
        if (requestDTO.fotoBase64() == null || requestDTO.fotoBase64().trim().isEmpty()) {
            throw new BusinessException("A imagem (string Base64) não pode ser nula ou vazia.");
        }
        
        if (requestDTO.tamanhoArquivo() != null && requestDTO.tamanhoArquivo() <= 0) {
            throw new BusinessException("O tamanho do arquivo deve ser maior que zero.");
        }
    }

    private OrdemServico findOrdemServicoById(Long ordemServicoId) {
        return ordemServicoRepository.findById(ordemServicoId)
                .orElseThrow(() -> new ResourceNotFoundException("Ordem de Serviço não encontrada com ID: " + ordemServicoId));
    }

    private FotoOS createFotoOSFromRequest(FotoOSUploadRequestDTO requestDTO, OrdemServico ordemServico) {
        FotoOS fotoOS = new FotoOS();
        fotoOS.setOrdemServico(ordemServico);
        fotoOS.setFotoBase64(requestDTO.fotoBase64());
        fotoOS.setDescricao(requestDTO.descricao());
        fotoOS.setNomeArquivoOriginal(requestDTO.nomeArquivoOriginal());
        fotoOS.setTipoConteudo(requestDTO.tipoConteudo());
        fotoOS.setTamanhoArquivo(requestDTO.tamanhoArquivo());
        fotoOS.setDataUpload(LocalDateTime.now());
        return fotoOS;
    }
}