package com.ontimeos.ms.repository;

import com.ontimeos.ms.model.Empresa;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository responsável pelas operações de persistência da entidade Empresa.
 * Fornece métodos para consultas específicas e operações de CRUD.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */
@Repository
public interface EmpresaRepository extends JpaRepository<Empresa, Long> {
	
    Optional<Empresa> findByCnpjAndDeletedFalse(String cnpj);
	
    Optional<Empresa> findByEmailAndDeletedFalse(String email);
	
    List<Empresa> findByNomeFantasiaContainingIgnoreCaseAndDeletedFalse(String nomeFantasia);
	
    List<Empresa> findByRazaoSocialContainingIgnoreCaseAndDeletedFalse(String razaoSocial);
	
    List<Empresa> findByAtivoTrueAndDeletedFalse();
	
    List<Empresa> findByCidadeAndDeletedFalse(String cidade);
	
    List<Empresa> findByEstadoAndDeletedFalse(String estado);

    @Query("SELECT COUNT(e) > 0 FROM Empresa e WHERE e.cnpj = :cnpj AND e.deleted = false AND (:id IS NULL OR e.id != :id)")
    boolean existsByCnpjAndIdNot(@Param("cnpj") String cnpj, @Param("id") Long id);
	
    @Query("SELECT COUNT(e) > 0 FROM Empresa e WHERE e.email = :email AND e.deleted = false AND (:id IS NULL OR e.id != :id)")
    boolean existsByEmailAndIdNot(@Param("email") String email, @Param("id") Long id);
	
    @Query(value = "SELECT * FROM empresas e WHERE e.deleted = false " +
           "AND (:nomeFantasia IS NULL OR LOWER(e.nome_fantasia) LIKE LOWER(CONCAT('%', :nomeFantasia, '%'))) " +
           "AND (:razaoSocial IS NULL OR LOWER(e.razao_social) LIKE LOWER(CONCAT('%', :razaoSocial, '%'))) " +
           "AND (:cnpj IS NULL OR e.cnpj LIKE CONCAT('%', :cnpj, '%')) " +
           "AND (:cidade IS NULL OR LOWER(e.cidade) LIKE LOWER(CONCAT('%', :cidade, '%'))) " +
           "AND (:estado IS NULL OR LOWER(e.estado) = LOWER(:estado)) " +
           "AND (:ativo IS NULL OR e.ativo = :ativo)", nativeQuery = true)
    Page<Empresa> findWithFilters(
        @Param("nomeFantasia") String nomeFantasia,
        @Param("razaoSocial") String razaoSocial,
        @Param("cnpj") String cnpj,
        @Param("cidade") String cidade,
        @Param("estado") String estado,
        @Param("ativo") Boolean ativo,
        Pageable pageable
    );
	
    @Query("SELECT e FROM Empresa e WHERE e.deleted = false AND " +
           "(e.corPrimaria != '#1976d2' OR e.corSecundaria != '#424242' OR e.corDestaque != '#ff5722' " +
           "OR e.logo IS NOT NULL OR e.logoLogin IS NOT NULL OR e.tituloSistema != 'OntimeOS')")
    List<Empresa> findEmpresasComCustomizacao();

    @Query("SELECT e FROM Empresa e LEFT JOIN FETCH e.usuarios WHERE e.id = :id AND e.deleted = false")
    Optional<Empresa> findByIdWithUsuarios(@Param("id") Long id);
	
    @Query("SELECT e FROM Empresa e " +
           "LEFT JOIN FETCH e.usuarios " +
           "LEFT JOIN FETCH e.clientes " +
           "LEFT JOIN FETCH e.tiposServico " +
           "WHERE e.id = :id AND e.deleted = false")
    Optional<Empresa> findByIdWithAllRelations(@Param("id") Long id);

    @Query("SELECT COUNT(e) FROM Empresa e WHERE e.ativo = true AND e.deleted = false")
    long countEmpresasAtivas();
	
    @Query("SELECT e.estado, COUNT(e) FROM Empresa e WHERE e.deleted = false GROUP BY e.estado")
    List<Object[]> countEmpresasPorEstado();
	
    @Query("SELECT e FROM Empresa e WHERE e.ativo = true AND e.deleted = false")
    List<Empresa> findEmpresasAtivasParaCache();

    @Query("SELECT e.id FROM Empresa e WHERE e.cnpj = :cnpj AND e.deleted = false")
    Optional<Long> findIdByCnpj(@Param("cnpj") String cnpj);
	
    @Query("SELECT e.id FROM Empresa e WHERE e.email = :email AND e.deleted = false")
    Optional<Long> findIdByEmail(@Param("email") String email);
}
