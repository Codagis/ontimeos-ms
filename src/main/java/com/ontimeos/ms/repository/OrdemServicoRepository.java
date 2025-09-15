package com.ontimeos.ms.repository;

import com.ontimeos.ms.model.OrdemServico;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository responsável pelo acesso a dados de ordens de serviço.
 * Fornece métodos para consulta e persistência de solicitações de manutenção.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */

@Repository
public interface OrdemServicoRepository extends JpaRepository<OrdemServico, Long> {
    
    @Query(value = "SELECT * FROM ordens_servico WHERE numero_os = :numeroOS AND empresa_id = :empresaId AND deleted = false", nativeQuery = true)
    Optional<OrdemServico> findByNumeroOSAndEmpresaId(@Param("numeroOS") String numeroOS, @Param("empresaId") Long empresaId);

    @Query(value = "SELECT COUNT(*) FROM ordens_servico WHERE tecnico_id = :tecnicoId AND empresa_id = :empresaId AND deleted = false", nativeQuery = true)
    int countByTecnicoAtribuidoIdAndEmpresaId(@Param("tecnicoId") Long tecnicoId, @Param("empresaId") Long empresaId);

    @Query(value = "SELECT COUNT(*) FROM ordens_servico WHERE tecnico_id = :tecnicoId AND status = :status AND empresa_id = :empresaId AND deleted = false", nativeQuery = true)
    int countByTecnicoAtribuidoIdAndStatusAndEmpresaId(@Param("tecnicoId") Long tecnicoId, @Param("status") String status, @Param("empresaId") Long empresaId);

    @Query(value = "SELECT * FROM ordens_servico WHERE empresa_id = :empresaId AND deleted = false ORDER BY id DESC LIMIT 1", nativeQuery = true)
    OrdemServico findTopByEmpresaIdOrderByIdDesc(@Param("empresaId") Long empresaId);
    
    @Query(value = "SELECT os.* FROM ordens_servico os " +
                   "INNER JOIN clientes c ON os.cliente_id = c.id " +
                   "LEFT JOIN usuarios u ON os.tecnico_id = u.id " +
                   "WHERE os.empresa_id = :empresaId AND os.deleted = false " +
                   "AND (:tecnicoId IS NULL OR os.tecnico_id = :tecnicoId) " +
                   "AND (:clienteId IS NULL OR os.cliente_id = :clienteId) " +
                   "AND (:status IS NULL OR os.status = :status) " +
                   "AND (:searchTerm IS NULL OR :searchTerm = '' OR " +
                   "CAST(os.id AS VARCHAR) LIKE CONCAT('%', :searchTerm, '%') OR " +
                   "LOWER(c.nome_completo) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
                   "LOWER(u.nome) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
                   "LOWER(os.problema_relatado) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
                   "ORDER BY os.id DESC", nativeQuery = true)
    List<OrdemServico> findByFiltersAndEmpresaId(@Param("tecnicoId") Long tecnicoId, 
                                                 @Param("clienteId") Long clienteId, 
                                                 @Param("status") String status, 
                                                 @Param("searchTerm") String searchTerm,
                                                 @Param("empresaId") Long empresaId);

    @Query(value = "SELECT * FROM ordens_servico WHERE numero_os = :numeroOS AND deleted = false", nativeQuery = true)
    Optional<OrdemServico> findByNumeroOS(@Param("numeroOS") String numeroOS);

    @Query(value = "SELECT COUNT(*) FROM ordens_servico WHERE tecnico_id = :tecnicoId AND deleted = false", nativeQuery = true)
    int countByTecnicoAtribuidoId(@Param("tecnicoId") Long tecnicoId);

    @Query(value = "SELECT COUNT(*) FROM ordens_servico WHERE tecnico_id = :tecnicoId AND status = :status AND deleted = false", nativeQuery = true)
    int countByTecnicoAtribuidoIdAndStatus(@Param("tecnicoId") Long tecnicoId, @Param("status") String status);

    @Query(value = "SELECT * FROM ordens_servico WHERE deleted = false ORDER BY id DESC LIMIT 1", nativeQuery = true)
    OrdemServico findTopByOrderByIdDesc();
    
    @Query(value = "SELECT os.* FROM ordens_servico os " +
                   "INNER JOIN clientes c ON os.cliente_id = c.id " +
                   "LEFT JOIN usuarios u ON os.tecnico_id = u.id " +
                   "WHERE os.deleted = false " +
                   "AND (:tecnicoId IS NULL OR os.tecnico_id = :tecnicoId) " +
                   "AND (:clienteId IS NULL OR os.cliente_id = :clienteId) " +
                   "AND (:status IS NULL OR os.status = :status) " +
                   "AND (:searchTerm IS NULL OR :searchTerm = '' OR " +
                   "CAST(os.id AS VARCHAR) LIKE CONCAT('%', :searchTerm, '%') OR " +
                   "LOWER(c.nome_completo) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
                   "LOWER(u.nome) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
                   "LOWER(os.problema_relatado) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
                   "ORDER BY os.id DESC", nativeQuery = true)
    List<OrdemServico> findByFilters(@Param("tecnicoId") Long tecnicoId, 
                                     @Param("clienteId") Long clienteId, 
                                     @Param("status") String status, 
                                     @Param("searchTerm") String searchTerm);
}
