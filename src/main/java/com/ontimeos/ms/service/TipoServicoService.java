package com.ontimeos.ms.service;

import com.ontimeos.ms.dto.TipoServicoRequestDTO;
import com.ontimeos.ms.dto.TipoServicoResponseDTO;
import com.ontimeos.ms.exception.BusinessException;
import com.ontimeos.ms.exception.ResourceNotFoundException;
import com.ontimeos.ms.model.TipoServico;
import com.ontimeos.ms.repository.TipoServicoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service responsável pelo gerenciamento de tipos de serviços oferecidos.
 * Fornece operações CRUD para categorias e definições de serviços.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TipoServicoService {

    private final TipoServicoRepository tipoServicoRepository;
	
    public List<TipoServicoResponseDTO> findAllTiposServico() {
        log.debug("Buscando todos os tipos de serviço");
        
        List<TipoServico> tiposServico = tipoServicoRepository.findAll();
        log.debug("Encontrados {} tipos de serviço", tiposServico.size());
        
        return tiposServico.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
	
    public TipoServicoResponseDTO findTipoServicoById(Long id) {
        log.debug("Buscando tipo de serviço por ID: {}", id);
        
        validateTipoServicoId(id);
        
        TipoServico tipoServico = findTipoServicoEntityById(id);
        
        log.debug("Tipo de serviço encontrado: {}", tipoServico.getDescricao());
        return convertToDTO(tipoServico);
    }
	
    @Transactional
    public TipoServicoResponseDTO createTipoServico(TipoServicoRequestDTO tipoServicoRequestDTO) {
        log.info("Criando novo tipo de serviço: {}", tipoServicoRequestDTO.descricao());
        
        validateCreateTipoServicoRequest(tipoServicoRequestDTO);
        
        // Verificar se já existe um tipo de serviço com a mesma descrição
        if (tipoServicoRepository.findByDescricao(tipoServicoRequestDTO.descricao()).isPresent()) {
            throw new BusinessException("Já existe um tipo de serviço com a descrição: " + tipoServicoRequestDTO.descricao());
        }
        
        TipoServico tipoServico = convertToEntity(tipoServicoRequestDTO);
        TipoServico savedTipoServico = tipoServicoRepository.save(tipoServico);
        
        log.info("Tipo de serviço criado com sucesso - ID: {}, Descrição: {}", savedTipoServico.getId(), savedTipoServico.getDescricao());
        return convertToDTO(savedTipoServico);
    }
	
    @Transactional
    public TipoServicoResponseDTO updateTipoServico(Long id, TipoServicoRequestDTO tipoServicoRequestDTO) {
        log.info("Atualizando tipo de serviço ID: {}", id);
        
        validateTipoServicoId(id);
        validateUpdateTipoServicoRequest(tipoServicoRequestDTO);
        
        TipoServico existingTipoServico = findTipoServicoEntityById(id);
        
        // Verificar se a nova descrição já existe em outro tipo de serviço
        if (!existingTipoServico.getDescricao().equals(tipoServicoRequestDTO.descricao())) {
            if (tipoServicoRepository.findByDescricao(tipoServicoRequestDTO.descricao()).isPresent()) {
                throw new BusinessException("Já existe um tipo de serviço com a descrição: " + tipoServicoRequestDTO.descricao());
            }
        }
        
        // Atualizar todos os campos
        existingTipoServico.setDescricao(tipoServicoRequestDTO.descricao());
        existingTipoServico.setCategoria(tipoServicoRequestDTO.categoria());
        existingTipoServico.setTempoMedioHoras(tipoServicoRequestDTO.tempoMedioHoras());
        existingTipoServico.setValorBase(tipoServicoRequestDTO.valorBase());
        existingTipoServico.setAtivo(tipoServicoRequestDTO.ativo() != null ? tipoServicoRequestDTO.ativo() : true);
        existingTipoServico.setObservacoes(tipoServicoRequestDTO.observacoes());
        
        TipoServico updatedTipoServico = tipoServicoRepository.save(existingTipoServico);
        log.info("Tipo de serviço atualizado com sucesso - ID: {}", id);
        
        return convertToDTO(updatedTipoServico);
    }
	
    @Transactional
    public void deleteTipoServico(Long id) {
        log.info("Removendo tipo de serviço ID: {}", id);
        
        validateTipoServicoId(id);
        
        TipoServico tipoServico = findTipoServicoEntityById(id);
        
        try {
            tipoServicoRepository.delete(tipoServico);
            tipoServicoRepository.flush();
            log.info("Tipo de serviço removido com sucesso - ID: {}", id);
        } catch (DataIntegrityViolationException e) {
            log.error("Erro ao remover tipo de serviço ID: {} - {}", id, e.getMessage());
            throw new BusinessException("Não é possível excluir este Tipo de Serviço, pois ele já está em uso em um Orçamento ou Ordem de Serviço.");
        }
    }
	
    private void validateTipoServicoId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID do tipo de serviço deve ser um número positivo");
        }
    }

    private void validateCreateTipoServicoRequest(TipoServicoRequestDTO requestDTO) {
        if (requestDTO == null) {
            throw new IllegalArgumentException("Dados do tipo de serviço não podem ser nulos");
        }
        
        if (requestDTO.descricao() == null || requestDTO.descricao().trim().isEmpty()) {
            throw new BusinessException("A descrição do tipo de serviço é obrigatória.");
        }
        
        if (requestDTO.descricao().length() > 200) {
            throw new BusinessException("A descrição deve ter no máximo 200 caracteres.");
        }
        
        if (requestDTO.categoria() != null && requestDTO.categoria().length() > 100) {
            throw new BusinessException("A categoria deve ter no máximo 100 caracteres.");
        }
        
        if (requestDTO.tempoMedioHoras() != null && requestDTO.tempoMedioHoras() < 0) {
            throw new BusinessException("O tempo médio deve ser positivo ou zero.");
        }
        
        if (requestDTO.valorBase() != null && requestDTO.valorBase() < 0) {
            throw new BusinessException("O valor base deve ser positivo ou zero.");
        }
    }
	
    private void validateUpdateTipoServicoRequest(TipoServicoRequestDTO requestDTO) {
        if (requestDTO == null) {
            throw new IllegalArgumentException("Dados do tipo de serviço não podem ser nulos");
        }
        
        if (requestDTO.descricao() == null || requestDTO.descricao().trim().isEmpty()) {
            throw new BusinessException("A descrição do tipo de serviço é obrigatória.");
        }
        
        if (requestDTO.descricao().length() > 200) {
            throw new BusinessException("A descrição deve ter no máximo 200 caracteres.");
        }
        
        if (requestDTO.categoria() != null && requestDTO.categoria().length() > 100) {
            throw new BusinessException("A categoria deve ter no máximo 100 caracteres.");
        }
        
        if (requestDTO.tempoMedioHoras() != null && requestDTO.tempoMedioHoras() < 0) {
            throw new BusinessException("O tempo médio deve ser positivo ou zero.");
        }
        
        if (requestDTO.valorBase() != null && requestDTO.valorBase() < 0) {
            throw new BusinessException("O valor base deve ser positivo ou zero.");
        }
    }


    private TipoServico findTipoServicoEntityById(Long id) {
        return tipoServicoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tipo de Serviço não encontrado com ID: " + id));
    }
	
    private TipoServicoResponseDTO convertToDTO(TipoServico tipoServico) {
        return new TipoServicoResponseDTO(
                tipoServico.getId(),
                tipoServico.getDescricao(),
                tipoServico.getCategoria(),
                tipoServico.getTempoMedioHoras(),
                tipoServico.getValorBase(),
                tipoServico.getAtivo(),
                tipoServico.getObservacoes()
        );
    }
	
    private TipoServico convertToEntity(TipoServicoRequestDTO requestDTO) {
        TipoServico tipoServico = new TipoServico();
        tipoServico.setDescricao(requestDTO.descricao());
        tipoServico.setCategoria(requestDTO.categoria());
        tipoServico.setTempoMedioHoras(requestDTO.tempoMedioHoras());
        tipoServico.setValorBase(requestDTO.valorBase());
        tipoServico.setAtivo(requestDTO.ativo() != null ? requestDTO.ativo() : true);
        tipoServico.setObservacoes(requestDTO.observacoes());
        return tipoServico;
    }
    
    // Métodos adicionais para funcionalidades extras
    
    public List<TipoServicoResponseDTO> findTiposServicoByCategoria(String categoria) {
        log.debug("Buscando tipos de serviço por categoria: {}", categoria);
        
        if (categoria == null || categoria.trim().isEmpty()) {
            throw new IllegalArgumentException("Categoria não pode ser nula ou vazia");
        }
        
        List<TipoServico> tiposServico = tipoServicoRepository.findByCategoria(categoria);
        log.debug("Encontrados {} tipos de serviço na categoria: {}", tiposServico.size(), categoria);
        
        return tiposServico.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<TipoServicoResponseDTO> findTiposServicoAtivos() {
        log.debug("Buscando tipos de serviço ativos");
        
        List<TipoServico> tiposServico = tipoServicoRepository.findByAtivoTrue();
        log.debug("Encontrados {} tipos de serviço ativos", tiposServico.size());
        
        return tiposServico.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<TipoServicoResponseDTO> findTiposServicoInativos() {
        log.debug("Buscando tipos de serviço inativos");
        
        List<TipoServico> tiposServico = tipoServicoRepository.findByAtivoFalse();
        log.debug("Encontrados {} tipos de serviço inativos", tiposServico.size());
        
        return tiposServico.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<String> findAllCategorias() {
        log.debug("Buscando todas as categorias de tipos de serviço");
        
        List<String> categorias = tipoServicoRepository.findDistinctCategorias();
        log.debug("Encontradas {} categorias", categorias.size());
        
        return categorias;
    }
    
    @Transactional
    public TipoServicoResponseDTO ativarTipoServico(Long id) {
        log.info("Ativando tipo de serviço ID: {}", id);
        
        validateTipoServicoId(id);
        TipoServico tipoServico = findTipoServicoEntityById(id);
        tipoServico.setAtivo(true);
        
        TipoServico updatedTipoServico = tipoServicoRepository.save(tipoServico);
        log.info("Tipo de serviço ativado com sucesso - ID: {}", id);
        
        return convertToDTO(updatedTipoServico);
    }
    
    @Transactional
    public TipoServicoResponseDTO inativarTipoServico(Long id) {
        log.info("Inativando tipo de serviço ID: {}", id);
        
        validateTipoServicoId(id);
        TipoServico tipoServico = findTipoServicoEntityById(id);
        tipoServico.setAtivo(false);
        
        TipoServico updatedTipoServico = tipoServicoRepository.save(tipoServico);
        log.info("Tipo de serviço inativado com sucesso - ID: {}", id);
        
        return convertToDTO(updatedTipoServico);
    }
}