package com.ontimeos.ms.service;

import com.ontimeos.ms.dto.PecaMaterialRequestDTO;
import com.ontimeos.ms.dto.PecaMaterialResponseDTO;
import com.ontimeos.ms.exception.BusinessException;
import com.ontimeos.ms.exception.ResourceNotFoundException;
import com.ontimeos.ms.model.PecaMaterial;
import com.ontimeos.ms.repository.PecaMaterialRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service responsável pelo gerenciamento de peças e materiais do estoque.
 * Fornece operações CRUD, controle de inventário e validações de disponibilidade.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PecaMaterialService {

    private final PecaMaterialRepository pecaMaterialRepository;
	
    public List<PecaMaterialResponseDTO> findAllPecasMateriais() {
        log.debug("Buscando todas as peças e materiais");
        
        List<PecaMaterial> pecasMateriais = pecaMaterialRepository.findAll();
        log.debug("Encontradas {} peças/materiais", pecasMateriais.size());
        
        return pecasMateriais.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
	
    public PecaMaterial findPecaMaterialById(Long id) {
        log.debug("Buscando peça/material por ID: {}", id);
        
        validatePecaMaterialId(id);
        
        PecaMaterial pecaMaterial = pecaMaterialRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Peça/Material não encontrado com ID: " + id));
        
        log.debug("Peça/material encontrada: {} - {}", pecaMaterial.getCodigo(), pecaMaterial.getDescricao());
        return pecaMaterial;
    }
	
    @Transactional
    public PecaMaterialResponseDTO createPecaMaterial(PecaMaterialRequestDTO pecaMaterialRequestDTO) {
        log.info("Criando nova peça/material: {} - {}", pecaMaterialRequestDTO.codigo(), pecaMaterialRequestDTO.descricao());
        
        validateCreatePecaMaterialRequest(pecaMaterialRequestDTO);
        
        PecaMaterial pecaMaterial = convertToEntity(pecaMaterialRequestDTO);
        PecaMaterial savedPecaMaterial = pecaMaterialRepository.save(pecaMaterial);
        
        log.info("Peça/material criada com sucesso - ID: {}, Código: {}", savedPecaMaterial.getId(), savedPecaMaterial.getCodigo());
        return convertToDTO(savedPecaMaterial);
    }
	
    @Transactional
    public PecaMaterialResponseDTO updatePecaMaterial(Long id, PecaMaterialRequestDTO pecaMaterialRequestDTO) {
        log.info("Atualizando peça/material ID: {}", id);
        
        validatePecaMaterialId(id);
        validateUpdatePecaMaterialRequest(pecaMaterialRequestDTO);
        
        PecaMaterial existingPecaMaterial = findPecaMaterialById(id);
        updatePecaMaterialFields(existingPecaMaterial, pecaMaterialRequestDTO);
        
        PecaMaterial updatedPecaMaterial = pecaMaterialRepository.save(existingPecaMaterial);
        log.info("Peça/material atualizada com sucesso - ID: {}", id);
        
        return convertToDTO(updatedPecaMaterial);
    }
	
    @Transactional
    public void deletePecaMaterial(Long id) {
        log.info("Removendo peça/material ID: {}", id);
        
        validatePecaMaterialId(id);
        
        if (!pecaMaterialRepository.existsById(id)) {
            throw new ResourceNotFoundException("Peça/Material não encontrado com ID: " + id);
        }
        
        try {
            pecaMaterialRepository.deleteById(id);
            pecaMaterialRepository.flush();
            log.info("Peça/material removida com sucesso - ID: {}", id);
        } catch (DataIntegrityViolationException e) {
            log.error("Erro ao remover peça/material ID: {} - {}", id, e.getMessage());
            throw new BusinessException("Não é possível excluir esta Peça/Material, pois está em uso em um Orçamento ou Ordem de Serviço.");
        }
    }
	
    private void validatePecaMaterialId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID da peça/material deve ser um número positivo");
        }
    }
	
    private void validateCreatePecaMaterialRequest(PecaMaterialRequestDTO requestDTO) {
        if (requestDTO == null) {
            throw new IllegalArgumentException("Dados da peça/material não podem ser nulos");
        }
        
        if (requestDTO.codigo() == null || requestDTO.codigo().trim().isEmpty()) {
            throw new BusinessException("O código da peça/material é obrigatório.");
        }
        
        if (requestDTO.descricao() == null || requestDTO.descricao().trim().isEmpty()) {
            throw new BusinessException("A descrição da peça/material é obrigatória.");
        }
        
        if (requestDTO.preco() != null && requestDTO.preco() < 0) {
            throw new BusinessException("O preço não pode ser negativo.");
        }
        
        if (requestDTO.estoque() != null && requestDTO.estoque() < 0) {
            throw new BusinessException("O estoque não pode ser negativo.");
        }
    }
	
    private void validateUpdatePecaMaterialRequest(PecaMaterialRequestDTO requestDTO) {
        if (requestDTO == null) {
            throw new IllegalArgumentException("Dados da peça/material não podem ser nulos");
        }
        
        if (requestDTO.codigo() == null || requestDTO.codigo().trim().isEmpty()) {
            throw new BusinessException("O código da peça/material é obrigatório.");
        }
        
        if (requestDTO.descricao() == null || requestDTO.descricao().trim().isEmpty()) {
            throw new BusinessException("A descrição da peça/material é obrigatória.");
        }
        
        if (requestDTO.preco() != null && requestDTO.preco() < 0) {
            throw new BusinessException("O preço não pode ser negativo.");
        }
        
        if (requestDTO.estoque() != null && requestDTO.estoque() < 0) {
            throw new BusinessException("O estoque não pode ser negativo.");
        }
    }
	
    private void updatePecaMaterialFields(PecaMaterial pecaMaterial, PecaMaterialRequestDTO requestDTO) {
        pecaMaterial.setCodigo(requestDTO.codigo());
        pecaMaterial.setDescricao(requestDTO.descricao());
        pecaMaterial.setPreco(requestDTO.preco());
        pecaMaterial.setEstoque(requestDTO.estoque());
    }
	
    public PecaMaterialResponseDTO convertToDTO(PecaMaterial pecaMaterial) {
        return new PecaMaterialResponseDTO(
                pecaMaterial.getId(),
                pecaMaterial.getCodigo(),
                pecaMaterial.getDescricao(),
                pecaMaterial.getPreco(),
                pecaMaterial.getEstoque()
        );
    }
	
    private PecaMaterial convertToEntity(PecaMaterialRequestDTO requestDTO) {
        PecaMaterial pecaMaterial = new PecaMaterial();
        pecaMaterial.setCodigo(requestDTO.codigo());
        pecaMaterial.setDescricao(requestDTO.descricao());
        pecaMaterial.setPreco(requestDTO.preco());
        pecaMaterial.setEstoque(requestDTO.estoque());
        return pecaMaterial;
    }
}