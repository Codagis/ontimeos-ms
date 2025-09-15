package com.ontimeos.ms.service;

import com.ontimeos.ms.dto.ItemOSUtilizadoRequestDTO;
import com.ontimeos.ms.dto.ItemOSUtilizadoResponseDTO;
import com.ontimeos.ms.exception.BusinessException;
import com.ontimeos.ms.exception.ResourceNotFoundException;
import com.ontimeos.ms.model.ItemOSUtilizado;
import com.ontimeos.ms.model.OrdemServico;
import com.ontimeos.ms.model.PecaMaterial;
import com.ontimeos.ms.repository.ItemOSUtilizadoRepository;
import com.ontimeos.ms.repository.OrdemServicoRepository;
import com.ontimeos.ms.repository.PecaMaterialRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service responsável pelo controle de peças e materiais utilizados em ordens de serviço.
 * Gerencia quantidades requisitadas, utilizadas e devolvidas com controle de estoque.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ItemOSUtilizadoService {

    private final ItemOSUtilizadoRepository itemOSUtilizadoRepository;
    private final OrdemServicoRepository ordemServicoRepository;
    private final PecaMaterialRepository pecaMaterialRepository;
	
    public List<ItemOSUtilizadoResponseDTO> findItensUtilizadosByOrdemServicoId(Long ordemServicoId) {
        log.debug("Buscando itens utilizados para OS ID: {}", ordemServicoId);
        
        validateOrdemServicoId(ordemServicoId);
        
        List<ItemOSUtilizado> itens = itemOSUtilizadoRepository.findByOrdemServicoId(ordemServicoId);
        log.debug("Encontrados {} itens utilizados para OS ID: {}", itens.size(), ordemServicoId);
        
        return itens.stream()
                .map(ItemOSUtilizadoResponseDTO::fromEntity)
                .collect(Collectors.toList());
    }
	
    public ItemOSUtilizadoResponseDTO findItemOSUtilizadoById(Long id) {
        log.debug("Buscando item utilizado por ID: {}", id);
        
        validateItemId(id);
        
        ItemOSUtilizado item = itemOSUtilizadoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Item utilizado na OS não encontrado com ID: " + id));
        
        log.debug("Item utilizado encontrado: ID {}", id);
        return ItemOSUtilizadoResponseDTO.fromEntity(item);
    }
	
    @Transactional
    public ItemOSUtilizadoResponseDTO createItemOSUtilizado(ItemOSUtilizadoRequestDTO itemOSUtilizadoRequestDTO) {
        log.info("Criando novo item utilizado para OS ID: {}", itemOSUtilizadoRequestDTO.ordemServicoId());
        
        validateCreateItemRequest(itemOSUtilizadoRequestDTO);
        
        OrdemServico ordemServico = findOrdemServicoById(itemOSUtilizadoRequestDTO.ordemServicoId());
        PecaMaterial pecaMaterial = findPecaMaterialById(itemOSUtilizadoRequestDTO.pecaMaterialId());
        
        ItemOSUtilizado novoItem = createItemFromRequest(itemOSUtilizadoRequestDTO, ordemServico, pecaMaterial);
        ItemOSUtilizado savedItem = itemOSUtilizadoRepository.save(novoItem);
        
        log.info("Item utilizado criado com sucesso - ID: {}, OS ID: {}", savedItem.getId(), ordemServico.getId());
        return ItemOSUtilizadoResponseDTO.fromEntity(savedItem);
    }

    @Transactional
    public ItemOSUtilizadoResponseDTO updateItemOSUtilizado(Long id, ItemOSUtilizadoRequestDTO itemOSUtilizadoRequestDTO) {
        log.info("Atualizando item utilizado ID: {}", id);
        
        validateItemId(id);
        validateUpdateItemRequest(itemOSUtilizadoRequestDTO);
        
        ItemOSUtilizado existingItem = findItemById(id);
        OrdemServico ordemServico = findOrdemServicoById(itemOSUtilizadoRequestDTO.ordemServicoId());
        PecaMaterial pecaMaterial = findPecaMaterialById(itemOSUtilizadoRequestDTO.pecaMaterialId());
        
        updateItemFields(existingItem, itemOSUtilizadoRequestDTO, ordemServico, pecaMaterial);
        
        ItemOSUtilizado updatedItem = itemOSUtilizadoRepository.save(existingItem);
        log.info("Item utilizado atualizado com sucesso - ID: {}", id);
        
        return ItemOSUtilizadoResponseDTO.fromEntity(updatedItem);
    }

    @Transactional
    public void deleteItemOSUtilizado(Long id) {
        log.info("Removendo item utilizado ID: {}", id);
        
        validateItemId(id);
        
        if (!itemOSUtilizadoRepository.existsById(id)) {
            throw new ResourceNotFoundException("Item utilizado na OS não encontrado com ID: " + id);
        }
        
        itemOSUtilizadoRepository.deleteById(id);
        log.info("Item utilizado removido com sucesso - ID: {}", id);
    }

    private void validateOrdemServicoId(Long ordemServicoId) {
        if (ordemServicoId == null || ordemServicoId <= 0) {
            throw new IllegalArgumentException("ID da Ordem de Serviço deve ser um número positivo");
        }
    }

    private void validateItemId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID do item deve ser um número positivo");
        }
    }

    private void validateCreateItemRequest(ItemOSUtilizadoRequestDTO requestDTO) {
        if (requestDTO == null) {
            throw new IllegalArgumentException("Dados do item não podem ser nulos");
        }
        
        if (requestDTO.ordemServicoId() == null || requestDTO.ordemServicoId() <= 0) {
            throw new IllegalArgumentException("ID da Ordem de Serviço é obrigatório e deve ser positivo");
        }
        
        if (requestDTO.pecaMaterialId() == null || requestDTO.pecaMaterialId() <= 0) {
            throw new IllegalArgumentException("ID da Peça/Material é obrigatório e deve ser positivo");
        }
        
        validateQuantities(requestDTO);
    }
	
    private void validateUpdateItemRequest(ItemOSUtilizadoRequestDTO requestDTO) {
        if (requestDTO == null) {
            throw new IllegalArgumentException("Dados do item não podem ser nulos");
        }
        
        if (requestDTO.ordemServicoId() == null || requestDTO.ordemServicoId() <= 0) {
            throw new IllegalArgumentException("ID da Ordem de Serviço é obrigatório e deve ser positivo");
        }
        
        if (requestDTO.pecaMaterialId() == null || requestDTO.pecaMaterialId() <= 0) {
            throw new IllegalArgumentException("ID da Peça/Material é obrigatório e deve ser positivo");
        }
        
        validateQuantities(requestDTO);
    }
	
    private void validateQuantities(ItemOSUtilizadoRequestDTO requestDTO) {
        if (requestDTO.quantidadeRequisitada() != null && requestDTO.quantidadeRequisitada() < 0) {
            throw new BusinessException("A quantidade requisitada não pode ser negativa.");
        }
        
        if (requestDTO.quantidadeUtilizada() != null && requestDTO.quantidadeUtilizada() < 0) {
            throw new BusinessException("A quantidade utilizada não pode ser negativa.");
        }
        
        if (requestDTO.quantidadeDevolvida() != null && requestDTO.quantidadeDevolvida() < 0) {
            throw new BusinessException("A quantidade devolvida não pode ser negativa.");
        }
        
        if (requestDTO.quantidadeUtilizada() != null && requestDTO.quantidadeRequisitada() != null &&
            requestDTO.quantidadeUtilizada() > requestDTO.quantidadeRequisitada()) {
            throw new BusinessException("A quantidade utilizada não pode ser maior que a quantidade requisitada.");
        }
    }
	
    private OrdemServico findOrdemServicoById(Long ordemServicoId) {
        return ordemServicoRepository.findById(ordemServicoId)
                .orElseThrow(() -> new ResourceNotFoundException("Ordem de Serviço não encontrada com ID: " + ordemServicoId));
    }
	
    private PecaMaterial findPecaMaterialById(Long pecaMaterialId) {
        return pecaMaterialRepository.findById(pecaMaterialId)
                .orElseThrow(() -> new ResourceNotFoundException("Peça/Material não encontrado com ID: " + pecaMaterialId));
    }
	
    private ItemOSUtilizado findItemById(Long id) {
        return itemOSUtilizadoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Item utilizado na OS não encontrado com ID: " + id));
    }
	
    private ItemOSUtilizado createItemFromRequest(ItemOSUtilizadoRequestDTO requestDTO, 
                                                 OrdemServico ordemServico, PecaMaterial pecaMaterial) {
        ItemOSUtilizado item = requestDTO.toEntity();
        item.setOrdemServico(ordemServico);
        item.setPecaMaterial(pecaMaterial);
        return item;
    }
	
    private void updateItemFields(ItemOSUtilizado item, ItemOSUtilizadoRequestDTO requestDTO,
                                 OrdemServico ordemServico, PecaMaterial pecaMaterial) {
        item.setOrdemServico(ordemServico);
        item.setPecaMaterial(pecaMaterial);
        item.setQuantidadeRequisitada(requestDTO.quantidadeRequisitada());
        item.setQuantidadeUtilizada(requestDTO.quantidadeUtilizada());
        item.setQuantidadeDevolvida(requestDTO.quantidadeDevolvida());
    }
}