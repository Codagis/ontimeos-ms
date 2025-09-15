package com.ontimeos.ms.service;

import com.ontimeos.ms.dto.DesempenhoTecnicoDTO;
import com.ontimeos.ms.dto.PerfilSimplificadoDTO;
import com.ontimeos.ms.dto.UsuarioRequestDTO;
import com.ontimeos.ms.dto.UsuarioResponseDTO;
import com.ontimeos.ms.enumerator.StatusOS;
import com.ontimeos.ms.exception.BusinessException;
import com.ontimeos.ms.exception.ResourceNotFoundException;
import com.ontimeos.ms.model.OrdemServico;
import com.ontimeos.ms.model.Perfil;
import com.ontimeos.ms.model.Usuario;
import com.ontimeos.ms.repository.OrdemServicoRepository;
import com.ontimeos.ms.repository.PerfilRepository;
import com.ontimeos.ms.repository.UsuarioRepository;
import com.ontimeos.ms.util.EmpresaContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service responsável pelo gerenciamento de usuários do sistema.
 * Fornece operações CRUD, controle de senhas e relatórios de desempenho técnico.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */

@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private OrdemServicoRepository ordemServicoRepository;

    @Autowired
    private PerfilRepository perfilRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public List<UsuarioResponseDTO> findAllUsuarios() {
        List<Usuario> usuarios = usuarioRepository.findAll();
        return usuarios.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public UsuarioResponseDTO findUsuarioById(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado com ID: " + id));
        return convertToDTO(usuario);
    }

    public UsuarioResponseDTO createUsuario(UsuarioRequestDTO usuarioRequestDTO) {
        if (usuarioRepository.findByEmail(usuarioRequestDTO.email()).isPresent()) {
            throw new BusinessException("O e-mail informado já está em uso.");
        }
        if (usuarioRepository.findByUsername(usuarioRequestDTO.username()).isPresent()) {
            throw new BusinessException("O nome de usuário informado já está em uso.");
        }
        if (usuarioRepository.findByCracha(usuarioRequestDTO.cracha()).isPresent()) {
            throw new BusinessException("O crachá informado já está em uso.");
        }

        Perfil perfil = perfilRepository.findById(usuarioRequestDTO.perfilId())
                .filter(p -> p.getEmpresa().getId().equals(EmpresaContext.getEmpresaId()) && p.isActive())
                .orElseThrow(() -> new ResourceNotFoundException("Perfil não encontrado com ID: " + usuarioRequestDTO.perfilId()));

        Usuario usuario = new Usuario();
        usuario.setNome(usuarioRequestDTO.nome());
        usuario.setUsername(usuarioRequestDTO.username());
        usuario.setCracha(usuarioRequestDTO.cracha());
        usuario.setEmail(usuarioRequestDTO.email());
        usuario.setSenha(passwordEncoder.encode(usuarioRequestDTO.senha()));
        usuario.setPerfil(perfil);
        usuario.setFotoPerfil(usuarioRequestDTO.fotoPerfil());
        usuario.setRoot(usuarioRequestDTO.root());

        Usuario savedUsuario = usuarioRepository.save(usuario);
        return convertToDTO(savedUsuario);
    }


    public UsuarioResponseDTO updateUsuario(Long id, UsuarioRequestDTO usuarioRequestDTO) {
        Usuario existingUsuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado com ID: " + id));

        usuarioRepository.findByEmail(usuarioRequestDTO.email()).ifPresent(user -> {
            if (!user.getId().equals(id)) {
                throw new BusinessException("O e-mail informado já está em uso por outro usuário.");
            }
        });

        usuarioRepository.findByUsername(usuarioRequestDTO.username()).ifPresent(user -> {
            if (!user.getId().equals(id)) {
                throw new BusinessException("O nome de usuário informado já está em uso por outro usuário.");
            }
        });

        usuarioRepository.findByCracha(usuarioRequestDTO.cracha()).ifPresent(user -> {
            if (!user.getId().equals(id)) {
                throw new BusinessException("O crachá informado já está em uso por outro usuário.");
            }
        });

        Perfil perfil = perfilRepository.findById(usuarioRequestDTO.perfilId())
                .filter(p -> p.getEmpresa().getId().equals(EmpresaContext.getEmpresaId()) && p.isActive())
                .orElseThrow(() -> new ResourceNotFoundException("Perfil não encontrado com ID: " + usuarioRequestDTO.perfilId()));

        existingUsuario.setNome(usuarioRequestDTO.nome());
        existingUsuario.setUsername(usuarioRequestDTO.username());
        existingUsuario.setCracha(usuarioRequestDTO.cracha());
        existingUsuario.setEmail(usuarioRequestDTO.email());
        existingUsuario.setPerfil(perfil);
        existingUsuario.setFotoPerfil(usuarioRequestDTO.fotoPerfil());
        existingUsuario.setRoot(usuarioRequestDTO.root());

        Usuario updatedUsuario = usuarioRepository.save(existingUsuario);
        return convertToDTO(updatedUsuario);
    }

    @Transactional
    public void updatePassword(Long userId, String newPassword) {
        if (newPassword == null || newPassword.trim().isEmpty() || newPassword.length() < 6) {
            throw new BusinessException("A nova senha deve ter no mínimo 6 caracteres.");
        }
        Usuario usuario = usuarioRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado com ID: " + userId));

        usuario.setSenha(passwordEncoder.encode(newPassword));
        usuarioRepository.save(usuario);
    }

    @Transactional
    public void deleteUsuario(Long id) {
        if (!usuarioRepository.existsById(id)) {
            throw new ResourceNotFoundException("Usuário não encontrado com ID: " + id);
        }

        List<OrdemServico> ordensServico = ordemServicoRepository.findByFilters(id, null, null, null);
        if (!ordensServico.isEmpty()) {
            throw new BusinessException("Não é possível excluir o usuário, pois ele está associado a ordens de serviço.");
        }

        usuarioRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public Optional<Usuario> findByEmail(String email) {
        return usuarioRepository.findByEmail(email);
    }

    @Transactional(readOnly = true)
    public Optional<Usuario> findByUsername(String username) {
        return usuarioRepository.findByUsername(username);
    }

    @Transactional(readOnly = true)
    public List<DesempenhoTecnicoDTO> getDesempenhoTecnicos() {
        List<Usuario> usuarios = usuarioRepository.findAll();
        List<Usuario> tecnicos = usuarios.stream()
                .filter(u -> u.possuiPermissao("TECNICO_OS") || u.isRoot())
                .collect(Collectors.toList());

        return tecnicos.stream()
                .map(this::convertToDesempenhoDTO)
                .collect(Collectors.toList());
    }

    private DesempenhoTecnicoDTO convertToDesempenhoDTO(Usuario tecnico) {
        int totalOS = ordemServicoRepository.countByTecnicoAtribuidoId(tecnico.getId());
        int osConcluidas = ordemServicoRepository.countByTecnicoAtribuidoIdAndStatus(tecnico.getId(), StatusOS.CONCLUIDA.name());
        double desempenho = (totalOS > 0) ? ((double) osConcluidas / totalOS) : 0.0;
        return new DesempenhoTecnicoDTO(
                tecnico.getId(),
                tecnico.getNome(),
                tecnico.getFotoPerfil(),
                totalOS, 
                desempenho
        );
    }

    public UsuarioResponseDTO convertToDTO(Usuario usuario) {
        PerfilSimplificadoDTO perfilDTO = new PerfilSimplificadoDTO(
                usuario.getPerfil().getId(),
                usuario.getPerfil().getNome(),
                usuario.getPerfil().getDescricao(),
                usuario.getPerfil().getAtivo()
        );

        return new UsuarioResponseDTO(
            usuario.getId(),
            usuario.getNome(),
            usuario.getUsername(),
            usuario.getCracha(),
            usuario.getEmail(),
            perfilDTO,
            usuario.getFotoPerfil(),
            usuario.getRoot()
        );
    }

}
