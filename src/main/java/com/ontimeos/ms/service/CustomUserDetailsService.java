package com.ontimeos.ms.service;

import com.ontimeos.ms.model.Usuario;
import com.ontimeos.ms.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.stream.Collectors;

/**
 * Serviço personalizado para carregar detalhes do usuário para autenticação.
 * Integra o sistema de permissões com o Spring Security.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Usuario usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado com username: " + username));

        if (!usuario.podeFazerLogin()) {
            throw new UsernameNotFoundException("Usuário inativo ou bloqueado: " + username);
        }

        Collection<GrantedAuthority> authorities;
        
        if (usuario.isRoot()) {
            // Usuários root têm todas as permissões
            authorities = usuario.getPerfil().getPermissoes().stream()
                    .filter(permissao -> permissao.isAtiva())
                    .map(permissao -> new SimpleGrantedAuthority(permissao.getChave()))
                    .collect(Collectors.toList());
            // Adiciona permissão especial para root
            authorities.add(new SimpleGrantedAuthority("ROOT"));
        } else {
            // Usuários normais têm apenas as permissões do perfil
            authorities = usuario.getPerfil().getPermissoes().stream()
                    .filter(permissao -> permissao.isAtiva())
                    .map(permissao -> new SimpleGrantedAuthority(permissao.getChave()))
                    .collect(Collectors.toList());
        }

        return User.builder()
                .username(usuario.getUsername())
                .password(usuario.getSenha())
                .authorities(authorities)
                .accountExpired(false)
                .accountLocked(usuario.getContaBloqueada() != null && usuario.getContaBloqueada())
                .credentialsExpired(false)
                .disabled(usuario.getAtivo() == null || !usuario.getAtivo())
                .build();
    }
}