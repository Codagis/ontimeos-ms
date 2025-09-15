package com.ontimeos.ms.service;

import com.ontimeos.ms.dto.OrcamentoRequestDTO;
import com.ontimeos.ms.dto.OrcamentoResponseDTO;
import com.ontimeos.ms.enumerator.StatusOrcamento;
import com.ontimeos.ms.exception.ResourceNotFoundException;
import com.ontimeos.ms.model.Cliente;
import com.ontimeos.ms.model.ItemOrcamento;
import com.ontimeos.ms.model.Orcamento;
import com.ontimeos.ms.model.OrdemServico;
import com.ontimeos.ms.repository.ClienteRepository;
import com.ontimeos.ms.repository.ItemOrcamentoRepository;
import com.ontimeos.ms.repository.OrcamentoRepository;
import com.ontimeos.ms.repository.OrdemServicoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service responsável pelo gerenciamento de orçamentos do sistema.
 * Fornece operações CRUD, cálculos de valores e controle de status.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */

@Service
public class OrcamentoService {

    @Autowired
    private OrcamentoRepository orcamentoRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private OrdemServicoRepository ordemServicoRepository;

    
    @Autowired
    private ItemOrcamentoRepository itemOrcamentoRepository;

    @Transactional(readOnly = true)
    public List<OrcamentoResponseDTO> findAllOrcamentos(Long clienteId, StatusOrcamento status, Long ordemServicoOrigemId, String searchTerm) {
        List<Orcamento> orçamentos = orcamentoRepository.findByFilters(clienteId, status != null ? status.name() : null, ordemServicoOrigemId, searchTerm);
        return orçamentos.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public OrcamentoResponseDTO findOrcamentoById(Long id) {
        recalcularEAtualizarValorTotal(id);
        Orcamento orçamento = orcamentoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Orçamento não encontrado com ID: " + id));
        return convertToDTO(orçamento);
    }

    public OrcamentoResponseDTO createOrcamento(OrcamentoRequestDTO orçamentoRequestDTO) {
        Cliente cliente = clienteRepository.findById(orçamentoRequestDTO.clienteId())
                .orElseThrow(() -> new ResourceNotFoundException("Cliente não encontrado com ID: " + orçamentoRequestDTO.clienteId()));
        OrdemServico ordemServicoOrigem = null;
        if (orçamentoRequestDTO.ordemServicoOrigemId() != null) {
            ordemServicoOrigem = ordemServicoRepository.findById(orçamentoRequestDTO.ordemServicoOrigemId())
                    .orElseThrow(() -> new ResourceNotFoundException("Ordem de Serviço de origem não encontrada com ID: " + orçamentoRequestDTO.ordemServicoOrigemId()));
        }
        Orcamento orçamento = convertToEntity(orçamentoRequestDTO);
        orçamento.setNumeroOrcamento(generateNumeroOrcamento());
        orçamento.setDataCriacao(LocalDate.now());
        orçamento.setCliente(cliente);
        orçamento.setOrdemServicoOrigem(ordemServicoOrigem);
        orçamento.setValorTotal(0.0); 

        Orcamento savedOrcamento = orcamentoRepository.save(orçamento);
        return convertToDTO(savedOrcamento);
    }

    public OrcamentoResponseDTO updateOrcamento(Long id, OrcamentoRequestDTO orçamentoRequestDTO) {
        Orcamento existingOrcamento = orcamentoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Orçamento não encontrado com ID: " + id));

        Cliente cliente = clienteRepository.findById(orçamentoRequestDTO.clienteId())
                .orElseThrow(() -> new ResourceNotFoundException("Cliente não encontrado com ID: " + orçamentoRequestDTO.clienteId()));

        OrdemServico ordemServicoOrigem = null;
        if (orçamentoRequestDTO.ordemServicoOrigemId() != null) {
            ordemServicoOrigem = ordemServicoRepository.findById(orçamentoRequestDTO.ordemServicoOrigemId())
                    .orElseThrow(() -> new ResourceNotFoundException("Ordem de Serviço de origem não encontrada com ID: " + orçamentoRequestDTO.ordemServicoOrigemId()));
        }

        existingOrcamento.setCliente(cliente);
        existingOrcamento.setOrdemServicoOrigem(ordemServicoOrigem);
        existingOrcamento.setDataValidade(orçamentoRequestDTO.dataValidade());
        existingOrcamento.setObservacoesCondicoes(orçamentoRequestDTO.observacoesCondicoes());
        existingOrcamento.setStatus(orçamentoRequestDTO.status());

        Orcamento updatedOrcamento = orcamentoRepository.save(existingOrcamento);
        return convertToDTO(updatedOrcamento);
    }

    public void deleteOrcamento(Long id) {
        if (!orcamentoRepository.existsById(id)) {
            throw new ResourceNotFoundException("Orçamento não encontrado com ID: " + id);
        }
        orcamentoRepository.deleteById(id);
    }
	 
    @Transactional
    public void recalcularEAtualizarValorTotal(Long orcamentoId) {
        Orcamento orcamento = orcamentoRepository.findById(orcamentoId)
                .orElseThrow(() -> new ResourceNotFoundException("Tentativa de recalcular um orçamento inexistente. ID: " + orcamentoId));

        List<ItemOrcamento> itens = itemOrcamentoRepository.findByOrcamentoId(orcamentoId);

        double novoTotal = itens.stream()
                .mapToDouble(item -> item.getSubtotal() != null ? item.getSubtotal() : 0.0)
                .sum();

        orcamento.setValorTotal(novoTotal);

        orcamentoRepository.saveAndFlush(orcamento);
    }

    private String generateNumeroOrcamento() {
        return "ORC-" + System.currentTimeMillis();
    }

    private OrcamentoResponseDTO convertToDTO(Orcamento orçamento) {
        return new OrcamentoResponseDTO(
            orçamento.getId(),
            orçamento.getNumeroOrcamento(),
            orçamento.getDataCriacao(),
            orçamento.getDataValidade(),
            orçamento.getStatus(),
            orçamento.getCliente().getId(),
            orçamento.getCliente().getNomeCompleto(),
            orçamento.getOrdemServicoOrigem() != null ? orçamento.getOrdemServicoOrigem().getId() : null,
            orçamento.getObservacoesCondicoes(),
            orçamento.getValorTotal()
        );
    }

    private Orcamento convertToEntity(OrcamentoRequestDTO orçamentoRequestDTO) {
        Orcamento orçamento = new Orcamento();
        orçamento.setDataValidade(orçamentoRequestDTO.dataValidade());
        orçamento.setObservacoesCondicoes(orçamentoRequestDTO.observacoesCondicoes());
        orçamento.setStatus(orçamentoRequestDTO.status());
        return orçamento;
    }
}