package com.ontimeos.ms.repository;

import com.ontimeos.ms.model.PecaMaterial;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository responsável pelo acesso a dados de peças e materiais.
 * Fornece métodos para consulta e persistência de itens do estoque.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */

@Repository
public interface PecaMaterialRepository extends JpaRepository<PecaMaterial, Long> {
    
    @Query(value = "SELECT * FROM pecas_materiais WHERE codigo = :codigo AND empresa_id = :empresaId AND deleted = false", nativeQuery = true)
    Optional<PecaMaterial> findByCodigoAndEmpresaId(@Param("codigo") String codigo, @Param("empresaId") Long empresaId);

    @Query(value = "SELECT * FROM pecas_materiais WHERE empresa_id = :empresaId AND ativo = true AND deleted = false ORDER BY descricao ASC", nativeQuery = true)
    java.util.List<PecaMaterial> findByEmpresaIdAndAtivoTrue(@Param("empresaId") Long empresaId);

    @Query(value = "SELECT * FROM pecas_materiais WHERE empresa_id = :empresaId AND deleted = false ORDER BY descricao ASC", nativeQuery = true)
    java.util.List<PecaMaterial> findByEmpresaId(@Param("empresaId") Long empresaId);

    @Query(value = "SELECT * FROM pecas_materiais WHERE empresa_id = :empresaId AND estoque <= estoque_minimo AND deleted = false ORDER BY descricao ASC", nativeQuery = true)
    java.util.List<PecaMaterial> findEstoqueBaixoByEmpresaId(@Param("empresaId") Long empresaId);

    @Query(value = "SELECT * FROM pecas_materiais WHERE codigo = :codigo AND deleted = false", nativeQuery = true)
    Optional<PecaMaterial> findByCodigo(@Param("codigo") String codigo);
}