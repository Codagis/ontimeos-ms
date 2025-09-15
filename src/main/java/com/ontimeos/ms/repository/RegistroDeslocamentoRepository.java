package com.ontimeos.ms.repository;

import com.ontimeos.ms.model.RegistroDeslocamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository responsável pelo acesso a dados de registros de deslocamento.
 * Fornece métodos para consulta e persistência de informações de viagem dos técnicos.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */

@Repository
public interface RegistroDeslocamentoRepository extends JpaRepository<RegistroDeslocamento, Long> {
    
    @Query(value = "SELECT * FROM registros_deslocamento WHERE ordem_servico_id = :ordemServicoId AND empresa_id = :empresaId ORDER BY data_saida DESC", nativeQuery = true)
    List<RegistroDeslocamento> findByOrdemServicoIdAndEmpresaId(@Param("ordemServicoId") Long ordemServicoId, @Param("empresaId") Long empresaId);
    
    @Query(value = "SELECT * FROM registros_deslocamento WHERE tecnico_id = :tecnicoId AND empresa_id = :empresaId ORDER BY data_saida DESC", nativeQuery = true)
    List<RegistroDeslocamento> findByTecnicoIdAndEmpresaId(@Param("tecnicoId") Long tecnicoId, @Param("empresaId") Long empresaId);

    @Query(value = "SELECT * FROM registros_deslocamento WHERE ordem_servico_id = :ordemServicoId ORDER BY data_saida DESC", nativeQuery = true)
    List<RegistroDeslocamento> findByOrdemServicoId(@Param("ordemServicoId") Long ordemServicoId);
    
    @Query(value = "SELECT * FROM registros_deslocamento WHERE tecnico_id = :tecnicoId ORDER BY data_saida DESC", nativeQuery = true)
    List<RegistroDeslocamento> findByTecnicoId(@Param("tecnicoId") Long tecnicoId);
}