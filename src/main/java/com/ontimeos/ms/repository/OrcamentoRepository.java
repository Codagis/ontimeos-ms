package com.ontimeos.ms.repository;

import com.ontimeos.ms.model.Orcamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository responsável pelo acesso a dados de orçamentos.
 * Fornece métodos para consulta e persistência de propostas comerciais.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */

@Repository
public interface OrcamentoRepository extends JpaRepository<Orcamento, Long> {
    
    @Query(value = "SELECT * FROM orcamentos WHERE numero_orcamento = :numeroOrcamento AND empresa_id = :empresaId AND deleted = false", nativeQuery = true)
    Optional<Orcamento> findByNumeroOrcamentoAndEmpresaId(@Param("numeroOrcamento") String numeroOrcamento, @Param("empresaId") Long empresaId);
    
    @Query(value = "SELECT o.* FROM orcamentos o " +
                   "INNER JOIN clientes c ON o.cliente_id = c.id " +
                   "WHERE o.empresa_id = :empresaId AND o.deleted = false " +
                   "AND (:clienteId IS NULL OR o.cliente_id = :clienteId) " +
                   "AND (:status IS NULL OR o.status = :status) " +
                   "AND (:ordemServicoOrigemId IS NULL OR o.ordem_servico_origem_id = :ordemServicoOrigemId) " +
                   "AND (:searchTerm IS NULL OR :searchTerm = '' OR " +
                   "LOWER(o.numero_orcamento) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
                   "LOWER(c.nome_completo) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
                   "ORDER BY o.id DESC", nativeQuery = true)
    List<Orcamento> findByFiltersAndEmpresaId(@Param("clienteId") Long clienteId, 
                                              @Param("status") String status, 
                                              @Param("ordemServicoOrigemId") Long ordemServicoOrigemId, 
                                              @Param("searchTerm") String searchTerm,
                                              @Param("empresaId") Long empresaId);

    @Query(value = "SELECT * FROM orcamentos WHERE empresa_id = :empresaId AND deleted = false ORDER BY id DESC LIMIT 1", nativeQuery = true)
    Orcamento findTopByEmpresaIdOrderByIdDesc(@Param("empresaId") Long empresaId);

    @Query(value = "SELECT * FROM orcamentos WHERE numero_orcamento = :numeroOrcamento AND deleted = false", nativeQuery = true)
    Optional<Orcamento> findByNumeroOrcamento(@Param("numeroOrcamento") String numeroOrcamento);
    
    @Query(value = "SELECT o.* FROM orcamentos o " +
                   "INNER JOIN clientes c ON o.cliente_id = c.id " +
                   "WHERE o.deleted = false " +
                   "AND (:clienteId IS NULL OR o.cliente_id = :clienteId) " +
                   "AND (:status IS NULL OR o.status = :status) " +
                   "AND (:ordemServicoOrigemId IS NULL OR o.ordem_servico_origem_id = :ordemServicoOrigemId) " +
                   "AND (:searchTerm IS NULL OR :searchTerm = '' OR " +
                   "LOWER(o.numero_orcamento) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
                   "LOWER(c.nome_completo) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
                   "ORDER BY o.id DESC", nativeQuery = true)
    List<Orcamento> findByFilters(@Param("clienteId") Long clienteId, 
                                  @Param("status") String status, 
                                  @Param("ordemServicoOrigemId") Long ordemServicoOrigemId, 
                                  @Param("searchTerm") String searchTerm);
}