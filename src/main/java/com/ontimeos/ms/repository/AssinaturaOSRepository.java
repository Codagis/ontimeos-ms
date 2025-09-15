package com.ontimeos.ms.repository;

import com.ontimeos.ms.model.AssinaturaOS;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository responsável pelo acesso a dados de assinaturas de ordens de serviço.
 * Fornece métodos para consulta e persistência de assinaturas digitais.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */

@Repository
public interface AssinaturaOSRepository extends JpaRepository<AssinaturaOS, Long> {
    
    @Query(value = "SELECT * FROM assinaturas_os WHERE ordem_servico_id = :ordemServicoId AND empresa_id = :empresaId", nativeQuery = true)
    Optional<AssinaturaOS> findByOrdemServicoIdAndEmpresaId(@Param("ordemServicoId") Long ordemServicoId, @Param("empresaId") Long empresaId);

    @Query(value = "SELECT * FROM assinaturas_os WHERE ordem_servico_id = :ordemServicoId", nativeQuery = true)
    Optional<AssinaturaOS> findByOrdemServicoId(@Param("ordemServicoId") Long ordemServicoId);
}