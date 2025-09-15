package com.ontimeos.ms.service;

import com.ontimeos.ms.dto.*;
import com.ontimeos.ms.exception.AuthenticationException;
import com.ontimeos.ms.exception.BusinessException;
import com.ontimeos.ms.model.RefreshToken;
import com.ontimeos.ms.model.Usuario;
import com.ontimeos.ms.repository.RefreshTokenRepository;
import com.ontimeos.ms.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Serviço responsável pela autenticação de usuários.
 * Gerencia login, logout, renovação de tokens e controle de sessões.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */
@Service
@Transactional
public class AuthService {
    
    @Autowired
    private UsuarioService usuarioService;
    
    @Autowired
    private EmpresaService empresaService;
    
    @Autowired
    private RefreshTokenRepository refreshTokenRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    private static final int MAX_ACTIVE_SESSIONS = 5;
    

    public LoginResponseDTO authenticate(LoginRequestDTO loginRequest, String ipAddress, 
                                       String userAgent, String deviceFingerprint) {
        
        Optional<Usuario> usuarioOptional = usuarioService.findByUsername(loginRequest.username());
        if (usuarioOptional.isEmpty()) {
            throw new AuthenticationException("Credenciais inválidas");
        }
        
        Usuario usuario = usuarioOptional.get();
        
        if (!passwordEncoder.matches(loginRequest.password(), usuario.getSenha())) {
            throw new AuthenticationException("Credenciais inválidas");
        }
        
        if (usuario.getAtivo() == null || !usuario.getAtivo()) {
            throw new AuthenticationException("Usuário inativo");
        }
        
        limitActiveSessions(usuario);
        
        String accessToken = jwtUtil.generateAccessToken(
            usuario.getUsername(), 
            usuario.getId(), 
            usuario.getPerfil().toString(),
            usuario.getEmpresa().getId()
        );
        
        String refreshTokenString = jwtUtil.generateRefreshToken(
            usuario.getUsername(), 
            usuario.getId(),
            usuario.getEmpresa().getId()
        );
        
        RefreshToken refreshToken = new RefreshToken(
            refreshTokenString, 
            usuario, 
            LocalDateTime.now().plusDays(7)
        );
        refreshToken.setIpAddress(ipAddress);
        refreshToken.setUserAgent(userAgent);
        refreshToken.setDeviceFingerprint(deviceFingerprint);
        refreshToken.setEmpresa(usuario.getEmpresa());
        
        refreshTokenRepository.save(refreshToken);
        
        EmpresaLoginDTO empresaLogin = empresaService.buscarEmpresaParaLogin(usuario.getEmpresa().getId());
        
        PerfilSimplificadoDTO perfilDTO = new PerfilSimplificadoDTO(
                usuario.getPerfil().getId(),
                usuario.getPerfil().getNome(),
                usuario.getPerfil().getDescricao(),
                usuario.getPerfil().getAtivo()
        );

        List<PermissaoResponseDTO> permissoesDTO = usuario.getPerfil().getPermissoes().stream()
                .filter(permissao -> permissao.isAtiva())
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
                .collect(java.util.stream.Collectors.toList());

        return new LoginResponseDTO(
            usuario.getId(),
            usuario.getNome(),
            usuario.getCracha(),
            usuario.getEmail(),
            perfilDTO,
            usuario.getRoot(),
            permissoesDTO,
            empresaLogin,
            accessToken,
            refreshTokenString,
            "Bearer",
            JwtUtil.ACCESS_TOKEN_VALIDITY / 1000,
            usuario.getFotoPerfil()
        );
    }
	
    public TokenResponseDTO refreshToken(RefreshTokenRequestDTO refreshTokenRequest, 
                                       String ipAddress, String userAgent) {
        
        Optional<RefreshToken> refreshTokenOptional = refreshTokenRepository
            .findByToken(refreshTokenRequest.refreshToken());
        
        if (refreshTokenOptional.isEmpty()) {
            throw new AuthenticationException("Refresh token inválido");
        }
        
        RefreshToken refreshToken = refreshTokenOptional.get();
        
        if (!refreshToken.isValid()) {
            refreshTokenRepository.delete(refreshToken);
            throw new AuthenticationException("Refresh token expirado ou revogado");
        }
        
        if (!jwtUtil.validateRefreshToken(refreshTokenRequest.refreshToken())) {
            refreshTokenRepository.delete(refreshToken);
            throw new AuthenticationException("Refresh token inválido");
        }
        
        Usuario usuario = refreshToken.getUsuario();
        
        if (usuario.getAtivo() == null || !usuario.getAtivo()) {
            refreshTokenRepository.delete(refreshToken);
            throw new AuthenticationException("Usuário inativo");
        }
        
        String newAccessToken = jwtUtil.generateAccessToken(
            usuario.getUsername(), 
            usuario.getId(), 
            usuario.getPerfil().toString(),
            usuario.getEmpresa().getId()
        );
        
        String newRefreshTokenString = jwtUtil.generateRefreshToken(
            usuario.getUsername(), 
            usuario.getId(),
            usuario.getEmpresa().getId()
        );
        
        refreshTokenRepository.delete(refreshToken);
        
        RefreshToken newRefreshToken = new RefreshToken(
            newRefreshTokenString, 
            usuario, 
            LocalDateTime.now().plusDays(7)
        );
        newRefreshToken.setIpAddress(ipAddress);
        newRefreshToken.setUserAgent(userAgent);
        newRefreshToken.setDeviceFingerprint(refreshToken.getDeviceFingerprint());
        
        refreshTokenRepository.save(newRefreshToken);
        
        return new TokenResponseDTO(
            newAccessToken,
            newRefreshTokenString,
            "Bearer",
            JwtUtil.ACCESS_TOKEN_VALIDITY / 1000
        );
    }
	
    public void logout(LogoutRequestDTO logoutRequest) {
        Optional<RefreshToken> refreshTokenOptional = refreshTokenRepository
            .findByToken(logoutRequest.refreshToken());
        
        if (refreshTokenOptional.isPresent()) {
            RefreshToken refreshToken = refreshTokenOptional.get();
            refreshToken.revoke();
            refreshTokenRepository.save(refreshToken);
        }
    }
	
    public void logoutAllSessions(Long userId) {
        refreshTokenRepository.revokeExpiredTokens(java.time.LocalDateTime.now());
    }
	
    private void limitActiveSessions(Usuario usuario) {
        long activeSessions = refreshTokenRepository.countActiveTokensByUsuario(
            usuario, LocalDateTime.now()
        );
        
        if (activeSessions >= MAX_ACTIVE_SESSIONS) {
            refreshTokenRepository.revokeAllTokensByUsuario(usuario);
        }
    }
	
    public boolean validateAccessToken(String token) {
        return jwtUtil.validateAccessToken(token);
    }
	
    public Usuario getUserFromToken(String token) {
        String username = jwtUtil.extractUsername(token);
        return usuarioService.findByUsername(username)
            .orElseThrow(() -> new BusinessException("Usuário não encontrado"));
    }
	
    @Transactional
    public void cleanupExpiredTokens() {
        refreshTokenRepository.deleteExpiredAndRevokedTokens(LocalDateTime.now());
    }

    @Transactional(readOnly = true)
    public UsuarioResponseDTO getUsuarioByUsername(String username) {
        Optional<Usuario> usuarioOptional = usuarioService.findByUsername(username);
        if (usuarioOptional.isEmpty()) {
            throw new BusinessException("Usuário não encontrado");
        }
        
        Usuario usuario = usuarioOptional.get();
        return usuarioService.convertToDTO(usuario);
    }
}
