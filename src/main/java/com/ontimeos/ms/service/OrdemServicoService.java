package com.ontimeos.ms.service;

import com.ontimeos.ms.dto.*;
import com.ontimeos.ms.enumerator.PrioridadeOS;
import com.ontimeos.ms.enumerator.StatusOS;
import com.ontimeos.ms.exception.BusinessException;
import com.ontimeos.ms.exception.ResourceNotFoundException;
import com.ontimeos.ms.model.*;
import com.ontimeos.ms.repository.ClienteRepository;
import com.ontimeos.ms.repository.EquipamentoRepository;
import com.ontimeos.ms.repository.OrdemServicoRepository;
import com.ontimeos.ms.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service principal responsável pelo gerenciamento de ordens de serviço.
 * Fornece operações CRUD, controle de status e geração de números sequenciais.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */

@Service
public class OrdemServicoService {

    @Autowired
    private OrdemServicoRepository ordemServicoRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private EquipamentoRepository equipamentoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Transactional(readOnly = true)
    public List<OrdemServicoResponseDTO> findAllOrdensServico(Long tecnicoId, Long clienteId, StatusOS status, String searchTerm) {
        List<OrdemServico> ordens = ordemServicoRepository.findByFilters(tecnicoId, clienteId, status != null ? status.name() : null, searchTerm);
        return ordens.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public OrdemServicoResponseDTO findOrdemServicoById(Long id) {
        OrdemServico ordem = ordemServicoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ordem de Serviço não encontrada com ID: " + id));
        return convertToDTO(ordem);
    }

    @Transactional
    public OrdemServicoResponseDTO createOrdemServico(OrdemServicoRequestDTO ordemServicoRequestDTO) {
        if (ordemServicoRequestDTO.cliente() == null || ordemServicoRequestDTO.cliente().id() == null) {
            throw new BusinessException("O ID do Cliente é obrigatório.");
        }
        Long clienteId = ordemServicoRequestDTO.cliente().id(); 
        Cliente cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente não encontrado com ID: " + clienteId));
        
        if (ordemServicoRequestDTO.equipamento() == null || ordemServicoRequestDTO.equipamento().id() == null) {
            throw new BusinessException("O ID do Equipamento é obrigatório.");
        }
        Long equipamentoId = ordemServicoRequestDTO.equipamento().id(); 
        Equipamento equipamento = equipamentoRepository.findById(equipamentoId)
                .orElseThrow(() -> new ResourceNotFoundException("Equipamento não encontrado com ID: " + equipamentoId));

        
        Usuario tecnicoAtribuido = null;
        if (ordemServicoRequestDTO.tecnicoAtribuido() != null && ordemServicoRequestDTO.tecnicoAtribuido().id() != null) {
            Long tecnicoId = ordemServicoRequestDTO.tecnicoAtribuido().id();
            tecnicoAtribuido = usuarioRepository.findById(tecnicoId)
                    .orElseThrow(() -> new ResourceNotFoundException("Técnico não encontrado com ID: " + tecnicoId));
            
        }

        OrdemServico ordemServico = new OrdemServico();
        ordemServico.setNumeroOS(generateNewNumeroOS());
        ordemServico.setStatus(StatusOS.EM_ABERTO);
        ordemServico.setDataAbertura(LocalDateTime.now());
        ordemServico.setDataAgendamento(ordemServicoRequestDTO.dataAgendamento());
        ordemServico.setCliente(cliente);
        ordemServico.setPrioridade(ordemServicoRequestDTO.prioridade() != null ? ordemServicoRequestDTO.prioridade() : PrioridadeOS.MEDIA);
        ordemServico.setEquipamento(equipamento);
        ordemServico.setTecnicoAtribuido(tecnicoAtribuido);
        ordemServico.setProblemaRelatado(ordemServicoRequestDTO.problemaRelatado());

        OrdemServico savedOrdemServico = ordemServicoRepository.save(ordemServico);
        return convertToDTO(savedOrdemServico);
    }

    @Transactional
    public OrdemServicoResponseDTO updateOrdemServico(Long id, OrdemServicoRequestDTO ordemServicoRequestDTO) {
        OrdemServico existingOrdemServico = ordemServicoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ordem de Serviço não encontrada com ID: " + id));
        if (ordemServicoRequestDTO.cliente() != null && ordemServicoRequestDTO.cliente().id() != null) {
            Long novoClienteId = ordemServicoRequestDTO.cliente().id();
            if (!novoClienteId.equals(existingOrdemServico.getCliente().getId())) {
                Cliente novoCliente = clienteRepository.findById(novoClienteId)
                        .orElseThrow(() -> new ResourceNotFoundException("Cliente não encontrado com ID: " + novoClienteId));
                existingOrdemServico.setCliente(novoCliente);
            }
        }

        if (ordemServicoRequestDTO.equipamento() != null && ordemServicoRequestDTO.equipamento().id() != null) {
            Long novoEquipamentoId = ordemServicoRequestDTO.equipamento().id();
            if (!novoEquipamentoId.equals(existingOrdemServico.getEquipamento().getId())) {
                Equipamento novoEquipamento = equipamentoRepository.findById(novoEquipamentoId)
                        .orElseThrow(() -> new ResourceNotFoundException("Equipamento não encontrado com ID: " + novoEquipamentoId));
                existingOrdemServico.setEquipamento(novoEquipamento);
            }
        }

        if (ordemServicoRequestDTO.tecnicoAtribuido() != null) {
            Long novoTecnicoId = ordemServicoRequestDTO.tecnicoAtribuido().id();
            
            if (novoTecnicoId == null) {
                existingOrdemServico.setTecnicoAtribuido(null);
            } else {
                
                if (existingOrdemServico.getTecnicoAtribuido() == null || !novoTecnicoId.equals(existingOrdemServico.getTecnicoAtribuido().getId())) {
                    Usuario novoTecnico = usuarioRepository.findById(novoTecnicoId)
                            .orElseThrow(() -> new ResourceNotFoundException("Técnico não encontrado com ID: " + novoTecnicoId));
                    existingOrdemServico.setTecnicoAtribuido(novoTecnico);
                }
            }
        }

        if (ordemServicoRequestDTO.problemaRelatado() != null) {
            existingOrdemServico.setProblemaRelatado(ordemServicoRequestDTO.problemaRelatado());
        }
        if (ordemServicoRequestDTO.dataAgendamento() != null) {
            existingOrdemServico.setDataAgendamento(ordemServicoRequestDTO.dataAgendamento());
        }
        if (ordemServicoRequestDTO.prioridade() != null) {
            existingOrdemServico.setPrioridade(ordemServicoRequestDTO.prioridade());
        }
        if (ordemServicoRequestDTO.analiseFalha() != null) {
            existingOrdemServico.setAnaliseFalha(ordemServicoRequestDTO.analiseFalha());
        }
        if (ordemServicoRequestDTO.solucaoAplicada() != null) {
            existingOrdemServico.setSolucaoAplicada(ordemServicoRequestDTO.solucaoAplicada());
        }
        if (ordemServicoRequestDTO.status() != null && existingOrdemServico.getStatus() != ordemServicoRequestDTO.status()) {
            existingOrdemServico.setStatus(ordemServicoRequestDTO.status());
            boolean isFinalStatus = ordemServicoRequestDTO.status() == StatusOS.CONCLUIDA || ordemServicoRequestDTO.status() == StatusOS.ENCERRADA;
            if (isFinalStatus && existingOrdemServico.getDataFechamento() == null) {
                existingOrdemServico.setDataFechamento(LocalDateTime.now());
            } else if (!isFinalStatus) {
                existingOrdemServico.setDataFechamento(null);
            }
        }

        OrdemServico updatedOrdemServico = ordemServicoRepository.save(existingOrdemServico);
        return convertToDTO(updatedOrdemServico);
    }

    @Transactional
    public void deleteOrdemServico(Long id) {
        if (!ordemServicoRepository.existsById(id)) {
            throw new ResourceNotFoundException("Ordem de Serviço não encontrada com ID: " + id);
        }
        try {
            ordemServicoRepository.deleteById(id);
            ordemServicoRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new BusinessException("Não é possível excluir esta Ordem de Serviço, pois ela já está vinculada a um Orçamento existente.");
        }
    }

    @Transactional
    public void updateOrdemServicoStatus(Long id, StatusOS novoStatus) {
        OrdemServico ordemServico = ordemServicoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ordem de Serviço não encontrada com ID: " + id));
        ordemServico.setStatus(novoStatus);

        if (novoStatus == StatusOS.CONCLUIDA) {
            ordemServico.setDataFechamento(LocalDateTime.now());
        }
        ordemServicoRepository.save(ordemServico);
    }

    @Transactional
    public void updateDataHoraEmissao(Long id) {
        OrdemServico ordemServico = ordemServicoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ordem de Serviço não encontrada com ID: " + id));
        ordemServico.setDataHoraEmissao(LocalDateTime.now());
        ordemServicoRepository.save(ordemServico);
    }

    private String generateNewNumeroOS() {
        return "OS-" + getNextOsNumber();
    }

    @Transactional(readOnly = true)
    private OrdemServicoResponseDTO convertToDTO(OrdemServico ordemServico) {
        
        ClienteResponseDTO clienteDTO = null;
        if (ordemServico.getCliente() != null) {
            clienteDTO = ClienteResponseDTO.fromEntity(ordemServico.getCliente());
        }
        
        EquipamentoResponseDTO equipamentoDTO = null;
        if (ordemServico.getEquipamento() != null) {
            equipamentoDTO = EquipamentoResponseDTO.fromEntity(ordemServico.getEquipamento());
        }

        UsuarioResponseDTO tecnicoDTO = null;
        if (ordemServico.getTecnicoAtribuido() != null) {
            Usuario tecnicoEntity = ordemServico.getTecnicoAtribuido();
            PerfilSimplificadoDTO perfilDTO = new PerfilSimplificadoDTO(
                    tecnicoEntity.getPerfil().getId(),
                    tecnicoEntity.getPerfil().getNome(),
                    tecnicoEntity.getPerfil().getDescricao(),
                    tecnicoEntity.getPerfil().getAtivo()
            );
            
            tecnicoDTO = new UsuarioResponseDTO(
                    tecnicoEntity.getId(),
                    tecnicoEntity.getNome(),
                    tecnicoEntity.getUsername(),
                    tecnicoEntity.getCracha(),
                    tecnicoEntity.getEmail(),
                    perfilDTO,
                    tecnicoEntity.getFotoPerfil(),
                    tecnicoEntity.getRoot()
            );
        }

        List<RegistroTempoResponseDTO> registrosTempoDTO = null;
        if (ordemServico.getRegistrosTempo() != null && !ordemServico.getRegistrosTempo().isEmpty()) {
            registrosTempoDTO = ordemServico.getRegistrosTempo().stream()
                    .map(this::convertRegistroTempoToDTO)
                    .collect(Collectors.toList());
        }

        return new OrdemServicoResponseDTO(
                ordemServico.getId(),
                ordemServico.getNumeroOS(),
                ordemServico.getStatus(),
                ordemServico.getPrioridade(),
                ordemServico.getDataAbertura(),
                ordemServico.getDataAgendamento(),
                ordemServico.getDataFechamento(),
                ordemServico.getDataHoraEmissao(),
                clienteDTO,
                equipamentoDTO,
                tecnicoDTO,
                ordemServico.getProblemaRelatado(),
                ordemServico.getAnaliseFalha(),
                ordemServico.getSolucaoAplicada(),
                registrosTempoDTO,
                null, 
                null, 
                null, 
                null  
        );
    }

    public String getNextOsNumber() {
        Optional<OrdemServico> ultimaOS = Optional.ofNullable(ordemServicoRepository.findTopByOrderByIdDesc());

        long nextNumber = 1;
        if (ultimaOS.isPresent() && ultimaOS.get().getNumeroOS() != null) {
            try {
                String lastNumStr = ultimaOS.get().getNumeroOS().replaceAll("OS-", "").replaceAll("[^0-9]", "");
                if (!lastNumStr.isEmpty()) {
                    long lastNum = Long.parseLong(lastNumStr);
                    nextNumber = lastNum + 1;
                }
            } catch (NumberFormatException e) {
                System.err.println("WARN: Não foi possível parsear o último numeroOS: " + ultimaOS.get().getNumeroOS() + ". Gerando novo número a partir de 1.");
            }
        }
        return String.valueOf(nextNumber);
    }

    private String formatarHorasDecimais(Double horasDecimais) {
        if (horasDecimais == null || horasDecimais < 0) {
            return "N/A";
        }
        int horas = horasDecimais.intValue();
        int minutos = (int) Math.round((horasDecimais - horas) * 60);
        return String.format("%dh %02dm", horas, minutos);
    }

    private RegistroTempoResponseDTO convertRegistroTempoToDTO(RegistroTempo registro) {
        if (registro == null) {
            return null;
        }

        return new RegistroTempoResponseDTO(
                registro.getId(),
                registro.getOrdemServico().getId(),
                registro.getTecnico().getId(),
                registro.getTecnico().getNome(),
                registro.getHoraInicio(),
                registro.getHoraTermino(),
                registro.getHorasTrabalhadas(),
                formatarHorasDecimais(registro.getHorasTrabalhadas())
        );
    }
}