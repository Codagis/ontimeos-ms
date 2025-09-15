package com.ontimeos.ms.repository;

import com.ontimeos.ms.model.FotoOS;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository responsável pelo acesso a dados de fotos das ordens de serviço.
 * Fornece métodos para consulta e persistência de imagens em Base64.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */

@Repository
public interface FotoOSRepository extends JpaRepository<FotoOS, Long> {
    
    @Query(value = "SELECT * FROM fotos_os WHERE ordem_servico_id = :ordemServicoId AND empresa_id = :empresaId ORDER BY data_upload DESC", nativeQuery = true)
    List<FotoOS> findByOrdemServicoIdAndEmpresaId(@Param("ordemServicoId") Long ordemServicoId, @Param("empresaId") Long empresaId);

    @Query(value = "SELECT * FROM fotos_os WHERE ordem_servico_id = :ordemServicoId ORDER BY data_upload DESC", nativeQuery = true)
    List<FotoOS> findByOrdemServicoId(@Param("ordemServicoId") Long ordemServicoId);
}