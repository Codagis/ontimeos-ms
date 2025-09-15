package com.ontimeos.ms.repository;

import com.ontimeos.ms.model.Equipamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository responsável pelo acesso a dados de equipamentos.
 * Fornece métodos para consulta e persistência de máquinas e veículos dos clientes.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */

@Repository
public interface EquipamentoRepository extends JpaRepository<Equipamento, Long> {
    
    @Query(value = "SELECT * FROM equipamentos WHERE cliente_id = :clienteId AND empresa_id = :empresaId AND deleted = false ORDER BY tipo ASC", nativeQuery = true)
    List<Equipamento> findByClienteIdAndEmpresaId(@Param("clienteId") Long clienteId, @Param("empresaId") Long empresaId);

    @Query(value = "SELECT * FROM equipamentos WHERE empresa_id = :empresaId AND deleted = false " +
                   "AND (:clienteId IS NULL OR cliente_id = :clienteId) " +
                   "AND (:searchTerm IS NULL OR :searchTerm = '' OR " +
                   "LOWER(tipo) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
                   "LOWER(marca_modelo) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
                   "LOWER(numero_serie_chassi) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
                   "ORDER BY tipo ASC, marca_modelo ASC", nativeQuery = true)
    List<Equipamento> findAllWithFiltersAndEmpresaId(@Param("clienteId") Long clienteId, @Param("searchTerm") String searchTerm, @Param("empresaId") Long empresaId);
    
    @Query(value = "SELECT * FROM equipamentos WHERE numero_serie_chassi = :numeroSerieChassi AND empresa_id = :empresaId AND deleted = false", nativeQuery = true)
    Optional<Equipamento> findByNumeroSerieChassiAndEmpresaId(@Param("numeroSerieChassi") String numeroSerieChassi, @Param("empresaId") Long empresaId);
    
    @Query(value = "SELECT * FROM equipamentos WHERE tipo = :tipo AND empresa_id = :empresaId AND deleted = false ORDER BY marca_modelo ASC", nativeQuery = true)
    List<Equipamento> findByTipoAndEmpresaId(@Param("tipo") String tipo, @Param("empresaId") Long empresaId);
    
    @Query(value = "SELECT DISTINCT tipo FROM equipamentos WHERE empresa_id = :empresaId AND tipo IS NOT NULL AND deleted = false ORDER BY tipo ASC", nativeQuery = true)
    List<String> findDistinctTiposByEmpresaId(@Param("empresaId") Long empresaId);
    
    @Query(value = "SELECT COUNT(*) FROM equipamentos WHERE cliente_id = :clienteId AND empresa_id = :empresaId AND deleted = false", nativeQuery = true)
    Long countByClienteIdAndEmpresaId(@Param("clienteId") Long clienteId, @Param("empresaId") Long empresaId);

    @Query(value = "SELECT * FROM equipamentos WHERE empresa_id = :empresaId AND deleted = false ORDER BY tipo ASC", nativeQuery = true)
    List<Equipamento> findByEmpresaId(@Param("empresaId") Long empresaId);

    @Query(value = "SELECT * FROM equipamentos WHERE cliente_id = :clienteId AND deleted = false ORDER BY tipo ASC", nativeQuery = true)
    List<Equipamento> findByClienteId(@Param("clienteId") Long clienteId);

    @Query(value = "SELECT * FROM equipamentos WHERE deleted = false " +
                   "AND (:clienteId IS NULL OR cliente_id = :clienteId) " +
                   "AND (:searchTerm IS NULL OR :searchTerm = '' OR " +
                   "LOWER(tipo) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
                   "LOWER(marca_modelo) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
                   "LOWER(numero_serie_chassi) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
                   "ORDER BY tipo ASC, marca_modelo ASC", nativeQuery = true)
    List<Equipamento> findAllWithFilters(@Param("clienteId") Long clienteId, @Param("searchTerm") String searchTerm);
    
    @Query(value = "SELECT * FROM equipamentos WHERE numero_serie_chassi = :numeroSerieChassi AND deleted = false", nativeQuery = true)
    Optional<Equipamento> findByNumeroSerieChassi(@Param("numeroSerieChassi") String numeroSerieChassi);
    
    @Query(value = "SELECT * FROM equipamentos WHERE tipo = :tipo AND deleted = false ORDER BY marca_modelo ASC", nativeQuery = true)
    List<Equipamento> findByTipo(@Param("tipo") String tipo);
    
    @Query(value = "SELECT DISTINCT tipo FROM equipamentos WHERE tipo IS NOT NULL AND deleted = false ORDER BY tipo ASC", nativeQuery = true)
    List<String> findDistinctTipos();
    
    @Query(value = "SELECT COUNT(*) FROM equipamentos WHERE cliente_id = :clienteId AND deleted = false", nativeQuery = true)
    Long countByClienteId(@Param("clienteId") Long clienteId);
}