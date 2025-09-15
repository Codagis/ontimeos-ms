package com.ontimeos.ms.repository;

import com.ontimeos.ms.model.TipoServico;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository responsável pelo acesso a dados de tipos de serviços.
 * Fornece métodos para consulta e persistência de categorias de serviços.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */

@Repository
public interface TipoServicoRepository extends JpaRepository<TipoServico, Long> {
    
    @Query(value = "SELECT * FROM tipos_servico WHERE descricao = :descricao AND empresa_id = :empresaId AND deleted = false", nativeQuery = true)
    Optional<TipoServico> findByDescricaoAndEmpresaId(@Param("descricao") String descricao, @Param("empresaId") Long empresaId);
    
    @Query(value = "SELECT * FROM tipos_servico WHERE categoria = :categoria AND empresa_id = :empresaId AND deleted = false", nativeQuery = true)
    List<TipoServico> findByCategoriaAndEmpresaId(@Param("categoria") String categoria, @Param("empresaId") Long empresaId);
    
    @Query(value = "SELECT * FROM tipos_servico WHERE empresa_id = :empresaId AND ativo = true AND deleted = false ORDER BY descricao ASC", nativeQuery = true)
    List<TipoServico> findByEmpresaIdAndAtivoTrue(@Param("empresaId") Long empresaId);
    
    @Query(value = "SELECT * FROM tipos_servico WHERE empresa_id = :empresaId AND ativo = false AND deleted = false ORDER BY descricao ASC", nativeQuery = true)
    List<TipoServico> findByEmpresaIdAndAtivoFalse(@Param("empresaId") Long empresaId);
    
    @Query(value = "SELECT * FROM tipos_servico WHERE empresa_id = :empresaId AND deleted = false ORDER BY descricao ASC", nativeQuery = true)
    List<TipoServico> findByEmpresaId(@Param("empresaId") Long empresaId);
    
    @Query(value = "SELECT DISTINCT categoria FROM tipos_servico WHERE empresa_id = :empresaId AND categoria IS NOT NULL AND deleted = false ORDER BY categoria ASC", nativeQuery = true)
    List<String> findDistinctCategoriasByEmpresaId(@Param("empresaId") Long empresaId);

    @Query(value = "SELECT * FROM tipos_servico WHERE descricao = :descricao AND deleted = false", nativeQuery = true)
    Optional<TipoServico> findByDescricao(@Param("descricao") String descricao);
    
    @Query(value = "SELECT * FROM tipos_servico WHERE categoria = :categoria AND deleted = false", nativeQuery = true)
    List<TipoServico> findByCategoria(@Param("categoria") String categoria);
    
    @Query(value = "SELECT * FROM tipos_servico WHERE ativo = true AND deleted = false", nativeQuery = true)
    List<TipoServico> findByAtivoTrue();
    
    @Query(value = "SELECT * FROM tipos_servico WHERE ativo = false AND deleted = false", nativeQuery = true)
    List<TipoServico> findByAtivoFalse();
    
    @Query(value = "SELECT DISTINCT categoria FROM tipos_servico WHERE categoria IS NOT NULL AND deleted = false", nativeQuery = true)
    List<String> findDistinctCategorias();
}