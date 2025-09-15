package com.ontimeos.ms.repository;

import com.ontimeos.ms.model.ItemOSUtilizado;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository responsável pelo acesso a dados de itens utilizados em ordens de serviço.
 * Fornece métodos para consulta e persistência de peças e materiais utilizados.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */

@Repository
public interface ItemOSUtilizadoRepository extends JpaRepository<ItemOSUtilizado, Long> {
    
    @Query(value = "SELECT * FROM itens_os_utilizados WHERE ordem_servico_id = :ordemServicoId AND empresa_id = :empresaId ORDER BY data_utilizacao DESC", nativeQuery = true)
    List<ItemOSUtilizado> findByOrdemServicoIdAndEmpresaId(@Param("ordemServicoId") Long ordemServicoId, @Param("empresaId") Long empresaId);

    @Query(value = "SELECT * FROM itens_os_utilizados WHERE ordem_servico_id = :ordemServicoId ORDER BY data_utilizacao DESC", nativeQuery = true)
    List<ItemOSUtilizado> findByOrdemServicoId(@Param("ordemServicoId") Long ordemServicoId);
}