package com.ontimeos.ms.repository;

import com.ontimeos.ms.model.Perfil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositório responsável pelo acesso aos dados de perfis.
 * Fornece métodos para consultas específicas de perfis.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */

@Repository
public interface PerfilRepository extends JpaRepository<Perfil, Long> {
	
    Optional<Perfil> findByNomeAndEmpresaIdAndDeletedFalse(String nome, Long empresaId);

    List<Perfil> findByEmpresaIdAndAtivoTrueAndDeletedFalseOrderByNomeAsc(Long empresaId);
	
    Page<Perfil> findByEmpresaIdAndDeletedFalseOrderByNomeAsc(Long empresaId, Pageable pageable);
	
    @Query("SELECT p FROM Perfil p WHERE p.empresa.id = :empresaId AND p.deleted = false " +
           "AND (LOWER(p.nome) LIKE LOWER(CONCAT('%', :nome, '%')) " +
           "OR LOWER(p.descricao) LIKE LOWER(CONCAT('%', :nome, '%'))) " +
           "ORDER BY p.nome ASC")
    List<Perfil> findByNomeContainingIgnoreCaseAndEmpresaId(@Param("nome") String nome, @Param("empresaId") Long empresaId);
	
    boolean existsByNomeAndEmpresaIdAndDeletedFalse(String nome, Long empresaId);
	
    long countByEmpresaIdAndAtivoTrueAndDeletedFalse(Long empresaId);
	
    @Query("SELECT p FROM Perfil p JOIN p.permissoes perm WHERE perm.id = :permissaoId " +
           "AND p.empresa.id = :empresaId AND p.deleted = false")
    List<Perfil> findByPermissaoIdAndEmpresaId(@Param("permissaoId") Long permissaoId, @Param("empresaId") Long empresaId);
	
    @Query("SELECT p FROM Perfil p LEFT JOIN FETCH p.permissoes WHERE p.id = :id AND p.deleted = false")
    Optional<Perfil> findByIdWithPermissoes(@Param("id") Long id);
	
    @Query("SELECT COUNT(u) > 0 FROM Usuario u WHERE u.perfil.id = :perfilId AND u.deleted = false")
    boolean isPerfilEmUso(@Param("perfilId") Long perfilId);
}
