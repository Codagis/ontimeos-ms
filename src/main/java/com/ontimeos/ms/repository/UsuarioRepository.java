package com.ontimeos.ms.repository;

import com.ontimeos.ms.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository responsável pelo acesso a dados de usuários.
 * Fornece métodos para consulta e persistência de informações de usuários do sistema.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    
    @Query(value = "SELECT * FROM usuarios WHERE email = :email AND empresa_id = :empresaId AND deleted = false", nativeQuery = true)
    Optional<Usuario> findByEmailAndEmpresaId(@Param("email") String email, @Param("empresaId") Long empresaId);
    
    @Query(value = "SELECT * FROM usuarios WHERE username = :username AND empresa_id = :empresaId AND deleted = false", nativeQuery = true)
    Optional<Usuario> findByUsernameAndEmpresaId(@Param("username") String username, @Param("empresaId") Long empresaId);
    
    @Query(value = "SELECT * FROM usuarios WHERE cracha = :cracha AND empresa_id = :empresaId AND deleted = false", nativeQuery = true)
    Optional<Usuario> findByCrachaAndEmpresaId(@Param("cracha") String cracha, @Param("empresaId") Long empresaId);
    
    @Query(value = "SELECT * FROM usuarios WHERE perfil = :perfil AND empresa_id = :empresaId AND deleted = false ORDER BY nome ASC", nativeQuery = true)
    List<Usuario> findByPerfilAndEmpresaId(@Param("perfil") String perfil, @Param("empresaId") Long empresaId);

    @Query(value = "SELECT * FROM usuarios WHERE email = :email AND deleted = false", nativeQuery = true)
    Optional<Usuario> findByEmail(@Param("email") String email);
    
    @Query(value = "SELECT * FROM usuarios WHERE username = :username AND deleted = false", nativeQuery = true)
    Optional<Usuario> findByUsername(@Param("username") String username);
    
    @Query(value = "SELECT * FROM usuarios WHERE cracha = :cracha AND deleted = false", nativeQuery = true)
    Optional<Usuario> findByCracha(@Param("cracha") String cracha);
    
    @Query(value = "SELECT * FROM usuarios WHERE perfil = :perfil AND deleted = false ORDER BY nome ASC", nativeQuery = true)
    List<Usuario> findByPerfil(@Param("perfil") String perfil);

    @Query(value = "SELECT * FROM usuarios WHERE empresa_id = :empresaId AND deleted = false ORDER BY nome ASC", nativeQuery = true)
    List<Usuario> findByEmpresaId(@Param("empresaId") Long empresaId);

    @Query(value = "SELECT * FROM usuarios WHERE empresa_id = :empresaId AND ativo = true AND deleted = false ORDER BY nome ASC", nativeQuery = true)
    List<Usuario> findByEmpresaIdAndAtivo(@Param("empresaId") Long empresaId);

    @Query(value = "SELECT * FROM usuarios WHERE empresa_id = :empresaId AND ativo = false AND deleted = false ORDER BY nome ASC", nativeQuery = true)
    List<Usuario> findByEmpresaIdAndInativo(@Param("empresaId") Long empresaId);
}