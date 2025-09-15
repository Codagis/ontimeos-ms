package com.ontimeos.ms.service;

import com.ontimeos.ms.dto.ItemOrcamentoRequestDTO;
import com.ontimeos.ms.dto.ItemOrcamentoResponseDTO;
import com.ontimeos.ms.exception.BusinessException;
import com.ontimeos.ms.exception.ResourceNotFoundException;
import com.ontimeos.ms.model.ItemOrcamento;
import com.ontimeos.ms.model.Orcamento;
import com.ontimeos.ms.model.PecaMaterial;
import com.ontimeos.ms.model.TipoServico;
import com.ontimeos.ms.repository.ItemOrcamentoRepository;
import com.ontimeos.ms.repository.OrcamentoRepository;
import com.ontimeos.ms.repository.PecaMaterialRepository;
import com.ontimeos.ms.repository.TipoServicoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service responsável pelo gerenciamento de itens de orçamento.
 * Gerencia peças, materiais e serviços incluídos em propostas comerciais.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ItemOrcamentoService {

    private final ItemOrcamentoRepository itemOrcamentoRepository;
    private final OrcamentoRepository orcamentoRepository;
    private final PecaMaterialRepository pecaMaterialRepository;
    private final TipoServicoRepository tipoServicoRepository;
	
    public List<ItemOrcamentoResponseDTO> findItensByOrcamentoId(Long orcamentoId) {
        log.debug("Buscando itens do orçamento ID: {}", orcamentoId);
        
        validateOrcamentoId(orcamentoId);
        
        List<ItemOrcamento> itens = itemOrcamentoRepository.findByOrcamentoId(orcamentoId);
        log.debug("Encontrados {} itens para o orçamento ID: {}", itens.size(), orcamentoId);
        
        return itens.stream()
                .map(ItemOrcamentoResponseDTO::fromEntity)
                .collect(Collectors.toList());
    }

    public ItemOrcamentoResponseDTO findItemOrcamentoById(Long id) {
        log.debug("Buscando item de orçamento por ID: {}", id);
        
        validateItemId(id);
        
        ItemOrcamento item = itemOrcamentoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Item do Orçamento não encontrado com ID: " + id));
        
        log.debug("Item de orçamento encontrado: ID {}", id);
        return ItemOrcamentoResponseDTO.fromEntity(item);
    }
	
    @Transactional
    public ItemOrcamentoResponseDTO createItemOrcamento(ItemOrcamentoRequestDTO itemOrcamentoRequestDTO) {
        log.info("Criando novo item de orçamento para orçamento ID: {}", itemOrcamentoRequestDTO.orcamentoId());
        
        validateCreateItemRequest(itemOrcamentoRequestDTO);
        
        Orcamento orcamento = findOrcamentoById(itemOrcamentoRequestDTO.orcamentoId());
        PecaMaterial pecaMaterial = findPecaMaterialIfProvided(itemOrcamentoRequestDTO.pecaMaterialId());
        TipoServico tipoServico = findTipoServicoIfProvided(itemOrcamentoRequestDTO.tipoServicoId());
        
        validateItemBusinessRules(itemOrcamentoRequestDTO, pecaMaterial, tipoServico);
        
        ItemOrcamento novoItem = createItemFromRequest(itemOrcamentoRequestDTO, orcamento, pecaMaterial, tipoServico);
        ItemOrcamento savedItem = itemOrcamentoRepository.saveAndFlush(novoItem);
        
        log.info("Item de orçamento criado com sucesso - ID: {}, Orçamento ID: {}", savedItem.getId(), orcamento.getId());
        
        recalculateOrcamentoTotal(orcamento.getId());
        
        return ItemOrcamentoResponseDTO.fromEntity(savedItem);
    }

    @Transactional
    public ItemOrcamentoResponseDTO updateItemOrcamento(Long id, ItemOrcamentoRequestDTO itemOrcamentoRequestDTO) {
        log.info("Atualizando item de orçamento ID: {}", id);
        
        validateItemId(id);
        validateUpdateItemRequest(itemOrcamentoRequestDTO);
        
        ItemOrcamento existingItem = findItemById(id);
        Long orcamentoOriginalId = existingItem.getOrcamento().getId();
        
        Orcamento orcamento = findOrcamentoById(itemOrcamentoRequestDTO.orcamentoId());
        PecaMaterial pecaMaterial = findPecaMaterialIfProvided(itemOrcamentoRequestDTO.pecaMaterialId());
        TipoServico tipoServico = findTipoServicoIfProvided(itemOrcamentoRequestDTO.tipoServicoId());
        
        updateItemFields(existingItem, itemOrcamentoRequestDTO, orcamento, pecaMaterial, tipoServico);
        
        ItemOrcamento updatedItem = itemOrcamentoRepository.saveAndFlush(existingItem);
        
        log.info("Item de orçamento atualizado com sucesso - ID: {}", id);
        
        recalculateOrcamentoTotal(updatedItem.getOrcamento().getId());
        
        if (!orcamentoOriginalId.equals(updatedItem.getOrcamento().getId())) {
            recalculateOrcamentoTotal(orcamentoOriginalId);
        }
        
        return ItemOrcamentoResponseDTO.fromEntity(updatedItem);
    }

    @Transactional
    public void deleteItemOrcamento(Long id) {
        log.info("Removendo item de orçamento ID: {}", id);
        
        validateItemId(id);
        
        ItemOrcamento item = findItemById(id);
        Long orcamentoIdAfetado = item.getOrcamento().getId();
        
        itemOrcamentoRepository.delete(item);
        log.info("Item de orçamento removido com sucesso - ID: {}", id);
        
        recalculateOrcamentoTotal(orcamentoIdAfetado);
    }

    @Transactional
    public void recalculateOrcamentoTotal(Long orcamentoId) {
        log.debug("Recalculando total do orçamento ID: {}", orcamentoId);
        
        List<ItemOrcamento> itens = itemOrcamentoRepository.findByOrcamentoId(orcamentoId);
        double total = calculateTotalFromItems(itens);
        
        Orcamento orcamento = findOrcamentoById(orcamentoId);
        orcamento.setValorTotal(total);
        
        orcamentoRepository.saveAndFlush(orcamento);
        log.debug("Total do orçamento ID: {} recalculado para: {}", orcamentoId, total);
    }

    private void validateOrcamentoId(Long orcamentoId) {
        if (orcamentoId == null || orcamentoId <= 0) {
            throw new IllegalArgumentException("ID do orçamento deve ser um número positivo");
        }
    }

    private void validateItemId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID do item deve ser um número positivo");
        }
    }

    private void validateCreateItemRequest(ItemOrcamentoRequestDTO requestDTO) {
        if (requestDTO == null) {
            throw new IllegalArgumentException("Dados do item não podem ser nulos");
        }
        
        if (requestDTO.orcamentoId() == null || requestDTO.orcamentoId() <= 0) {
            throw new IllegalArgumentException("ID do orçamento é obrigatório e deve ser positivo");
        }
    }

    private void validateUpdateItemRequest(ItemOrcamentoRequestDTO requestDTO) {
        if (requestDTO == null) {
            throw new IllegalArgumentException("Dados do item não podem ser nulos");
        }
        
        if (requestDTO.orcamentoId() == null || requestDTO.orcamentoId() <= 0) {
            throw new IllegalArgumentException("ID do orçamento é obrigatório e deve ser positivo");
        }
    }

    private void validateItemBusinessRules(ItemOrcamentoRequestDTO requestDTO, PecaMaterial pecaMaterial, TipoServico tipoServico) {
        if (pecaMaterial == null && tipoServico == null && 
            (requestDTO.descricao() == null || requestDTO.descricao().trim().isEmpty())) {
            throw new BusinessException("É necessário informar a descrição ou associar a uma peça/material ou tipo de serviço.");
        }
        
        if (requestDTO.quantidade() == null || requestDTO.quantidade() <= 0) {
            throw new BusinessException("A quantidade deve ser maior que zero.");
        }
        
        if (requestDTO.valorUnitario() == null || requestDTO.valorUnitario() < 0) {
            throw new BusinessException("O valor unitário não pode ser negativo.");
        }
    }

    private Orcamento findOrcamentoById(Long orcamentoId) {
        return orcamentoRepository.findById(orcamentoId)
                .orElseThrow(() -> new ResourceNotFoundException("Orçamento não encontrado com ID: " + orcamentoId));
    }
	
    private ItemOrcamento findItemById(Long id) {
        return itemOrcamentoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Item do Orçamento não encontrado com ID: " + id));
    }

    private PecaMaterial findPecaMaterialIfProvided(Long pecaMaterialId) {
        if (pecaMaterialId == null) {
            return null;
        }
        
        return pecaMaterialRepository.findById(pecaMaterialId)
                .orElseThrow(() -> new ResourceNotFoundException("Peça/Material não encontrado com ID: " + pecaMaterialId));
    }
	
    private TipoServico findTipoServicoIfProvided(Long tipoServicoId) {
        if (tipoServicoId == null) {
            return null;
        }
        
        return tipoServicoRepository.findById(tipoServicoId)
                .orElseThrow(() -> new ResourceNotFoundException("Tipo de Serviço não encontrado com ID: " + tipoServicoId));
    }
	
    private ItemOrcamento createItemFromRequest(ItemOrcamentoRequestDTO requestDTO, Orcamento orcamento, 
                                               PecaMaterial pecaMaterial, TipoServico tipoServico) {
        ItemOrcamento item = requestDTO.toEntity();
        item.setOrcamento(orcamento);
        item.setPecaMaterial(pecaMaterial);
        item.setTipoServico(tipoServico);
        item.setSubtotal(item.getQuantidade() * item.getValorUnitario());
        
        return item;
    }
	
    private void updateItemFields(ItemOrcamento item, ItemOrcamentoRequestDTO requestDTO, 
                                 Orcamento orcamento, PecaMaterial pecaMaterial, TipoServico tipoServico) {
        item.setOrcamento(orcamento);
        item.setPecaMaterial(pecaMaterial);
        item.setTipoServico(tipoServico);
        item.setDescricao(requestDTO.descricao());
        item.setQuantidade(requestDTO.quantidade());
        item.setValorUnitario(requestDTO.valorUnitario());
        item.setSubtotal(item.getQuantidade() * item.getValorUnitario());
    }

    private double calculateTotalFromItems(List<ItemOrcamento> itens) {
        return itens.stream()
                .mapToDouble(item -> item.getSubtotal() != null ? item.getSubtotal() : 0.0)
                .sum();
    }
}