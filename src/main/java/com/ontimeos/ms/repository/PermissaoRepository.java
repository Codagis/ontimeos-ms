package com.ontimeos.ms.repository;

import com.ontimeos.ms.model.Permissao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositório responsável pelo acesso aos dados de permissões.
 * Fornece métodos para consultas específicas de permissões.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */

@Repository
public interface PermissaoRepository extends JpaRepository<Permissao, Long> {
	
    Optional<Permissao> findByChaveAndEmpresaIdAndDeletedFalse(String chave, Long empresaId);
	
    List<Permissao> findByEmpresaIdAndAtivoTrueAndDeletedFalseOrderByCategoriaAscNomeAsc(Long empresaId);
	
    List<Permissao> findByCategoriaAndEmpresaIdAndAtivoTrueAndDeletedFalseOrderByNomeAsc(String categoria, Long empresaId);

    Page<Permissao> findByEmpresaIdAndDeletedFalseOrderByCategoriaAscNomeAsc(Long empresaId, Pageable pageable);

    @Query("SELECT p FROM Permissao p WHERE p.empresa.id = :empresaId AND p.deleted = false " +
           "AND (LOWER(p.nome) LIKE LOWER(CONCAT('%', :nome, '%')) " +
           "OR LOWER(p.descricao) LIKE LOWER(CONCAT('%', :nome, '%'))) " +
           "ORDER BY p.categoria ASC, p.nome ASC")
    List<Permissao> findByNomeContainingIgnoreCaseAndEmpresaId(@Param("nome") String nome, @Param("empresaId") Long empresaId);

    boolean existsByChaveAndEmpresaIdAndDeletedFalse(String chave, Long empresaId);

    long countByEmpresaIdAndAtivoTrueAndDeletedFalse(Long empresaId);

    @Query("SELECT p FROM Permissao p WHERE p.id IN :ids AND p.empresa.id = :empresaId AND p.deleted = false")
    List<Permissao> findByIdsAndEmpresaId(@Param("ids") List<Long> ids, @Param("empresaId") Long empresaId);
}
