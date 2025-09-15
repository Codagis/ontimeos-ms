package com.ontimeos.ms.repository;

import com.ontimeos.ms.model.RegistroTempo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository responsável pelo acesso a dados de registros de tempo.
 * Fornece métodos para consulta e persistência de horas trabalhadas pelos técnicos.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */

@Repository
public interface RegistroTempoRepository extends JpaRepository<RegistroTempo, Long> {
    
    @Query(value = "SELECT * FROM registros_tempo WHERE ordem_servico_id = :ordemServicoId AND empresa_id = :empresaId ORDER BY hora_inicio DESC", nativeQuery = true)
    List<RegistroTempo> findByOrdemServicoIdAndEmpresaId(@Param("ordemServicoId") Long ordemServicoId, @Param("empresaId") Long empresaId);

    @Query(value = "SELECT * FROM registros_tempo WHERE ordem_servico_id = :ordemServicoId AND tecnico_id = :tecnicoId AND empresa_id = :empresaId AND hora_termino IS NULL", nativeQuery = true)
    Optional<RegistroTempo> findByOrdemServicoIdAndTecnicoIdAndEmpresaIdAndHoraTerminoIsNull(@Param("ordemServicoId") Long ordemServicoId, @Param("tecnicoId") Long tecnicoId, @Param("empresaId") Long empresaId);

    @Query(value = "SELECT * FROM registros_tempo WHERE tecnico_id = :tecnicoId AND empresa_id = :empresaId ORDER BY hora_inicio DESC", nativeQuery = true)
    List<RegistroTempo> findByTecnicoIdAndEmpresaId(@Param("tecnicoId") Long tecnicoId, @Param("empresaId") Long empresaId);

    @Query(value = "SELECT * FROM registros_tempo WHERE ordem_servico_id = :ordemServicoId ORDER BY hora_inicio DESC", nativeQuery = true)
    List<RegistroTempo> findByOrdemServicoId(@Param("ordemServicoId") Long ordemServicoId);

    @Query(value = "SELECT * FROM registros_tempo WHERE ordem_servico_id = :ordemServicoId AND tecnico_id = :tecnicoId AND hora_termino IS NULL", nativeQuery = true)
    Optional<RegistroTempo> findByOrdemServicoIdAndTecnicoIdAndHoraTerminoIsNull(@Param("ordemServicoId") Long ordemServicoId, @Param("tecnicoId") Long tecnicoId);
}