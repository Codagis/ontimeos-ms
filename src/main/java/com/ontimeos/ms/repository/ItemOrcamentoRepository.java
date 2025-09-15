package com.ontimeos.ms.repository;

import com.ontimeos.ms.model.ItemOrcamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository responsável pelo acesso a dados de itens de orçamento.
 * Fornece métodos para consulta e persistência de peças, materiais e serviços.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */

@Repository
public interface ItemOrcamentoRepository extends JpaRepository<ItemOrcamento, Long> {
    
    @Query(value = "SELECT * FROM itens_orcamento WHERE orcamento_id = :orcamentoId AND empresa_id = :empresaId ORDER BY ordem_item ASC", nativeQuery = true)
    List<ItemOrcamento> findByOrcamentoIdAndEmpresaId(@Param("orcamentoId") Long orcamentoId, @Param("empresaId") Long empresaId);

    @Query(value = "SELECT * FROM itens_orcamento WHERE orcamento_id = :orcamentoId ORDER BY ordem_item ASC", nativeQuery = true)
    List<ItemOrcamento> findByOrcamentoId(@Param("orcamentoId") Long orcamentoId);
}