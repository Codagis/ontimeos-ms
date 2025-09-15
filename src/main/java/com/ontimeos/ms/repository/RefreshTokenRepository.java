package com.ontimeos.ms.repository;

import com.ontimeos.ms.model.RefreshToken;
import com.ontimeos.ms.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repositório para operações com refresh tokens.
 * Fornece métodos para gerenciar tokens de renovação de autenticação.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */
@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
	
    @Query("SELECT rt FROM RefreshToken rt WHERE rt.token = :token AND rt.empresa.id = :empresaId")
    Optional<RefreshToken> findByTokenAndEmpresaId(@Param("token") String token, @Param("empresaId") Long empresaId);
	
    @Query("SELECT rt FROM RefreshToken rt WHERE rt.usuario = :usuario AND rt.empresa.id = :empresaId AND rt.isRevoked = false AND rt.expiresAt > :now")
    List<RefreshToken> findValidTokensByUsuarioAndEmpresaId(@Param("usuario") Usuario usuario, @Param("empresaId") Long empresaId, @Param("now") LocalDateTime now);
	
    @Query("SELECT rt FROM RefreshToken rt WHERE rt.usuario = :usuario AND rt.empresa.id = :empresaId AND rt.deviceFingerprint = :deviceFingerprint")
    List<RefreshToken> findByUsuarioAndEmpresaIdAndDeviceFingerprint(@Param("usuario") Usuario usuario, @Param("empresaId") Long empresaId, @Param("deviceFingerprint") String deviceFingerprint);
	
    @Modifying
    @Query("UPDATE RefreshToken rt SET rt.isRevoked = true WHERE rt.usuario = :usuario AND rt.empresa.id = :empresaId")
    void revokeAllTokensByUsuarioAndEmpresaId(@Param("usuario") Usuario usuario, @Param("empresaId") Long empresaId);
	
    @Query("SELECT COUNT(rt) FROM RefreshToken rt WHERE rt.usuario = :usuario AND rt.empresa.id = :empresaId AND rt.isRevoked = false AND rt.expiresAt > :now")
    long countActiveTokensByUsuarioAndEmpresaId(@Param("usuario") Usuario usuario, @Param("empresaId") Long empresaId, @Param("now") LocalDateTime now);

    Optional<RefreshToken> findByToken(String token);
	
    @Query("SELECT rt FROM RefreshToken rt WHERE rt.usuario = :usuario AND rt.isRevoked = false AND rt.expiresAt > :now")
    List<RefreshToken> findValidTokensByUsuario(@Param("usuario") Usuario usuario, @Param("now") LocalDateTime now);
	
    List<RefreshToken> findByUsuarioAndDeviceFingerprint(Usuario usuario, String deviceFingerprint);
	
    @Modifying
    @Query("UPDATE RefreshToken rt SET rt.isRevoked = true WHERE rt.usuario = :usuario")
    void revokeAllTokensByUsuario(@Param("usuario") Usuario usuario);
  
    @Modifying
    @Query("UPDATE RefreshToken rt SET rt.isRevoked = true WHERE rt.expiresAt < :now")
    void revokeExpiredTokens(@Param("now") LocalDateTime now);
	
    @Modifying
    @Query("DELETE FROM RefreshToken rt WHERE rt.expiresAt < :now OR rt.isRevoked = true")
    void deleteExpiredAndRevokedTokens(@Param("now") LocalDateTime now);
	
    @Query("SELECT COUNT(rt) FROM RefreshToken rt WHERE rt.usuario = :usuario AND rt.isRevoked = false AND rt.expiresAt > :now")
    long countActiveTokensByUsuario(@Param("usuario") Usuario usuario, @Param("now") LocalDateTime now);
}
