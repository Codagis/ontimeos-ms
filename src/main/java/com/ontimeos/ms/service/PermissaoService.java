package com.ontimeos.ms.service;

import com.ontimeos.ms.dto.PermissaoRequestDTO;
import com.ontimeos.ms.dto.PermissaoResponseDTO;
import com.ontimeos.ms.exception.BusinessException;
import com.ontimeos.ms.exception.ResourceNotFoundException;
import com.ontimeos.ms.model.Empresa;
import com.ontimeos.ms.model.Permissao;
import com.ontimeos.ms.repository.EmpresaRepository;
import com.ontimeos.ms.repository.PermissaoRepository;
import com.ontimeos.ms.util.EmpresaContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Serviço responsável pelo gerenciamento de permissões.
 * Fornece operações CRUD e validações de negócio para permissões.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */

@Service
@Transactional
public class PermissaoService {

    @Autowired
    private PermissaoRepository permissaoRepository;

    @Autowired
    private EmpresaRepository empresaRepository;

    @Transactional(readOnly = true)
    public List<PermissaoResponseDTO> findAllPermissoes() {
        Long empresaId = EmpresaContext.getEmpresaId();
        List<Permissao> permissoes = permissaoRepository.findByEmpresaIdAndAtivoTrueAndDeletedFalseOrderByCategoriaAscNomeAsc(empresaId);
        return permissoes.stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }
	
    @Transactional(readOnly = true)
    public Page<PermissaoResponseDTO> findAllPermissoes(Pageable pageable) {
        Long empresaId = EmpresaContext.getEmpresaId();
        Page<Permissao> permissoes = permissaoRepository.findByEmpresaIdAndDeletedFalseOrderByCategoriaAscNomeAsc(empresaId, pageable);
        return permissoes.map(this::convertToResponseDTO);
    }
	
    @Transactional(readOnly = true)
    public PermissaoResponseDTO findPermissaoById(Long id) {
        Long empresaId = EmpresaContext.getEmpresaId();
        Permissao permissao = permissaoRepository.findById(id)
                .filter(p -> p.getEmpresa().getId().equals(empresaId) && p.isActive())
                .orElseThrow(() -> new ResourceNotFoundException("Permissão não encontrada com ID: " + id));
        
        return convertToResponseDTO(permissao);
    }
	
    public PermissaoResponseDTO createPermissao(PermissaoRequestDTO requestDTO) {
        Long empresaId = EmpresaContext.getEmpresaId();
        
        if (permissaoRepository.existsByChaveAndEmpresaIdAndDeletedFalse(requestDTO.chave(), empresaId)) {
            throw new BusinessException("Já existe uma permissão com a chave: " + requestDTO.chave());
        }

        Empresa empresa = empresaRepository.findById(empresaId)
                .orElseThrow(() -> new ResourceNotFoundException("Empresa não encontrada"));

        Permissao permissao = new Permissao();
        permissao.setNome(requestDTO.nome());
        permissao.setDescricao(requestDTO.descricao());
        permissao.setChave(requestDTO.chave());
        permissao.setCategoria(requestDTO.categoria());
        permissao.setAtivo(requestDTO.ativo());
        permissao.setEmpresa(empresa);

        Permissao savedPermissao = permissaoRepository.save(permissao);
        return convertToResponseDTO(savedPermissao);
    }
	
    public PermissaoResponseDTO updatePermissao(Long id, PermissaoRequestDTO requestDTO) {
        Long empresaId = EmpresaContext.getEmpresaId();
        
        Permissao permissao = permissaoRepository.findById(id)
                .filter(p -> p.getEmpresa().getId().equals(empresaId) && p.isActive())
                .orElseThrow(() -> new ResourceNotFoundException("Permissão não encontrada com ID: " + id));


        if (!permissao.getChave().equals(requestDTO.chave()) &&
            permissaoRepository.existsByChaveAndEmpresaIdAndDeletedFalse(requestDTO.chave(), empresaId)) {
            throw new BusinessException("Já existe uma permissão com a chave: " + requestDTO.chave());
        }

        permissao.setNome(requestDTO.nome());
        permissao.setDescricao(requestDTO.descricao());
        permissao.setChave(requestDTO.chave());
        permissao.setCategoria(requestDTO.categoria());
        permissao.setAtivo(requestDTO.ativo());

        Permissao updatedPermissao = permissaoRepository.save(permissao);
        return convertToResponseDTO(updatedPermissao);
    }
	
    public void deletePermissao(Long id) {
        Long empresaId = EmpresaContext.getEmpresaId();
        
        Permissao permissao = permissaoRepository.findById(id)
                .filter(p -> p.getEmpresa().getId().equals(empresaId) && p.isActive())
                .orElseThrow(() -> new ResourceNotFoundException("Permissão não encontrada com ID: " + id));


        permissao.setDeleted(true);
        permissaoRepository.save(permissao);
    }
	
    @Transactional(readOnly = true)
    public List<PermissaoResponseDTO> findPermissoesByCategoria(String categoria) {
        Long empresaId = EmpresaContext.getEmpresaId();
        List<Permissao> permissoes = permissaoRepository.findByCategoriaAndEmpresaIdAndAtivoTrueAndDeletedFalseOrderByNomeAsc(categoria, empresaId);
        return permissoes.stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<PermissaoResponseDTO> searchPermissoes(String nome) {
        Long empresaId = EmpresaContext.getEmpresaId();
        List<Permissao> permissoes = permissaoRepository.findByNomeContainingIgnoreCaseAndEmpresaId(nome, empresaId);
        return permissoes.stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }
	
    private PermissaoResponseDTO convertToResponseDTO(Permissao permissao) {
        return new PermissaoResponseDTO(
                permissao.getId(),
                permissao.getNome(),
                permissao.getDescricao(),
                permissao.getChave(),
                permissao.getCategoria(),
                permissao.getAtivo(),
                permissao.getEmpresa().getId(),
                permissao.getEmpresa().getNomeFantasia(),
                permissao.getCreatedAt(),
                permissao.getUpdatedAt()
        );
    }
}
