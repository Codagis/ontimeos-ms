package com.ontimeos.ms.service;

import com.ontimeos.ms.dto.PerfilRequestDTO;
import com.ontimeos.ms.dto.PerfilResponseDTO;
import com.ontimeos.ms.dto.PerfilSimplificadoDTO;
import com.ontimeos.ms.dto.PermissaoResponseDTO;
import com.ontimeos.ms.exception.BusinessException;
import com.ontimeos.ms.exception.ResourceNotFoundException;
import com.ontimeos.ms.model.Empresa;
import com.ontimeos.ms.model.Perfil;
import com.ontimeos.ms.model.Permissao;
import com.ontimeos.ms.repository.EmpresaRepository;
import com.ontimeos.ms.repository.PerfilRepository;
import com.ontimeos.ms.repository.PermissaoRepository;
import com.ontimeos.ms.util.EmpresaContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Serviço responsável pelo gerenciamento de perfis.
 * Fornece operações CRUD e validações de negócio para perfis.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */

@Service
@Transactional
public class PerfilService {

    @Autowired
    private PerfilRepository perfilRepository;

    @Autowired
    private PermissaoRepository permissaoRepository;

    @Autowired
    private EmpresaRepository empresaRepository;

    @Transactional(readOnly = true)
    public List<PerfilSimplificadoDTO> findAllPerfis() {
        Long empresaId = EmpresaContext.getEmpresaId();
        List<Perfil> perfis = perfilRepository.findByEmpresaIdAndAtivoTrueAndDeletedFalseOrderByNomeAsc(empresaId);
        return perfis.stream()
                .map(this::convertToSimplificadoDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Page<PerfilResponseDTO> findAllPerfis(Pageable pageable) {
        Long empresaId = EmpresaContext.getEmpresaId();
        Page<Perfil> perfis = perfilRepository.findByEmpresaIdAndDeletedFalseOrderByNomeAsc(empresaId, pageable);
        return perfis.map(this::convertToResponseDTO);
    }

    @Transactional(readOnly = true)
    public PerfilResponseDTO findPerfilById(Long id) {
        Long empresaId = EmpresaContext.getEmpresaId();
        Perfil perfil = perfilRepository.findByIdWithPermissoes(id)
                .filter(p -> p.getEmpresa().getId().equals(empresaId) && p.isActive())
                .orElseThrow(() -> new ResourceNotFoundException("Perfil não encontrado com ID: " + id));
        
        return convertToResponseDTO(perfil);
    }

    public PerfilResponseDTO createPerfil(PerfilRequestDTO requestDTO) {
        Long empresaId = EmpresaContext.getEmpresaId();
        
        if (perfilRepository.existsByNomeAndEmpresaIdAndDeletedFalse(requestDTO.nome(), empresaId)) {
            throw new BusinessException("Já existe um perfil com o nome: " + requestDTO.nome());
        }

        Empresa empresa = empresaRepository.findById(empresaId)
                .orElseThrow(() -> new ResourceNotFoundException("Empresa não encontrada"));

        Perfil perfil = new Perfil();
        perfil.setNome(requestDTO.nome());
        perfil.setDescricao(requestDTO.descricao());
        perfil.setAtivo(requestDTO.ativo());
        perfil.setEmpresa(empresa);

        if (requestDTO.permissaoIds() != null && !requestDTO.permissaoIds().isEmpty()) {
            List<Permissao> permissoes = permissaoRepository.findByIdsAndEmpresaId(requestDTO.permissaoIds(), empresaId);
            if (permissoes.size() != requestDTO.permissaoIds().size()) {
                throw new BusinessException("Uma ou mais permissões não foram encontradas");
            }
            perfil.setPermissoes(Set.copyOf(permissoes));
        }

        Perfil savedPerfil = perfilRepository.save(perfil);
        return convertToResponseDTO(savedPerfil);
    }

    public PerfilResponseDTO updatePerfil(Long id, PerfilRequestDTO requestDTO) {
        Long empresaId = EmpresaContext.getEmpresaId();
        
        Perfil perfil = perfilRepository.findByIdWithPermissoes(id)
                .filter(p -> p.getEmpresa().getId().equals(empresaId) && p.isActive())
                .orElseThrow(() -> new ResourceNotFoundException("Perfil não encontrado com ID: " + id));


        if (!perfil.getNome().equals(requestDTO.nome()) && 
            perfilRepository.existsByNomeAndEmpresaIdAndDeletedFalse(requestDTO.nome(), empresaId)) {
            throw new BusinessException("Já existe um perfil com o nome: " + requestDTO.nome());
        }

        perfil.setNome(requestDTO.nome());
        perfil.setDescricao(requestDTO.descricao());
        perfil.setAtivo(requestDTO.ativo());

        if (requestDTO.permissaoIds() != null) {
            if (requestDTO.permissaoIds().isEmpty()) {
                perfil.getPermissoes().clear();
            } else {
                List<Permissao> permissoes = permissaoRepository.findByIdsAndEmpresaId(requestDTO.permissaoIds(), empresaId);
                if (permissoes.size() != requestDTO.permissaoIds().size()) {
                    throw new BusinessException("Uma ou mais permissões não foram encontradas");
                }
                perfil.setPermissoes(Set.copyOf(permissoes));
            }
        }

        Perfil updatedPerfil = perfilRepository.save(perfil);
        return convertToResponseDTO(updatedPerfil);
    }

    public void deletePerfil(Long id) {
        Long empresaId = EmpresaContext.getEmpresaId();
        
        Perfil perfil = perfilRepository.findById(id)
                .filter(p -> p.getEmpresa().getId().equals(empresaId) && p.isActive())
                .orElseThrow(() -> new ResourceNotFoundException("Perfil não encontrado com ID: " + id));


        if (perfilRepository.isPerfilEmUso(id)) {
            throw new BusinessException("Não é possível excluir o perfil pois ele está sendo usado por um ou mais usuários");
        }

        perfil.setDeleted(true);
        perfilRepository.save(perfil);
    }

    @Transactional(readOnly = true)
    public List<PerfilSimplificadoDTO> searchPerfis(String nome) {
        Long empresaId = EmpresaContext.getEmpresaId();
        List<Perfil> perfis = perfilRepository.findByNomeContainingIgnoreCaseAndEmpresaId(nome, empresaId);
        return perfis.stream()
                .map(this::convertToSimplificadoDTO)
                .collect(Collectors.toList());
    }

    private PerfilResponseDTO convertToResponseDTO(Perfil perfil) {
        List<PermissaoResponseDTO> permissoesDTO = perfil.getPermissoes().stream()
                .map(permissao -> new PermissaoResponseDTO(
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
                ))
                .collect(Collectors.toList());

        return new PerfilResponseDTO(
                perfil.getId(),
                perfil.getNome(),
                perfil.getDescricao(),
                perfil.getAtivo(),
                perfil.getEmpresa().getId(),
                perfil.getEmpresa().getNomeFantasia(),
                permissoesDTO,
                perfil.getCreatedAt(),
                perfil.getUpdatedAt()
        );
    }

    private PerfilSimplificadoDTO convertToSimplificadoDTO(Perfil perfil) {
        return new PerfilSimplificadoDTO(
                perfil.getId(),
                perfil.getNome(),
                perfil.getDescricao(),
                perfil.getAtivo()
        );
    }
}
