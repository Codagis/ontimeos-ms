package com.ontimeos.ms.repository;

import com.ontimeos.ms.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository responsável pelo acesso a dados de clientes.
 * Fornece métodos para consulta e persistência de informações de clientes.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    @Query(value = "SELECT * FROM clientes WHERE cpf_cnpj = :cpfCnpj AND empresa_id = :empresaId AND deleted = false", nativeQuery = true)
    Optional<Cliente> findByCpfCnpjAndEmpresaId(@Param("cpfCnpj") String cpfCnpj, @Param("empresaId") Long empresaId);
    
    @Query(value = "SELECT * FROM clientes WHERE email = :email AND empresa_id = :empresaId AND deleted = false", nativeQuery = true)
    Optional<Cliente> findByEmailAndEmpresaId(@Param("email") String email, @Param("empresaId") Long empresaId);

    @Query(value = "SELECT * FROM clientes WHERE empresa_id = :empresaId AND deleted = false " +
                   "AND (:searchTerm IS NULL OR :searchTerm = '' OR " +
                   "LOWER(nome_completo) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
                   "LOWER(cpf_cnpj) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
                   "LOWER(email) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
                   "AND (:tipoCliente IS NULL OR tipo_cliente = :tipoCliente) " +
                   "ORDER BY nome_completo ASC", nativeQuery = true)
    List<Cliente> findAllWithFiltersAndEmpresaId(@Param("searchTerm") String searchTerm, @Param("tipoCliente") String tipoCliente, @Param("empresaId") Long empresaId);
    
    @Query(value = "SELECT * FROM clientes WHERE empresa_id = :empresaId AND ativo = true AND deleted = false ORDER BY nome_completo ASC", nativeQuery = true)
    List<Cliente> findByEmpresaIdAndAtivoTrue(@Param("empresaId") Long empresaId);
    
    @Query(value = "SELECT * FROM clientes WHERE empresa_id = :empresaId AND ativo = false AND deleted = false ORDER BY nome_completo ASC", nativeQuery = true)
    List<Cliente> findByEmpresaIdAndAtivoFalse(@Param("empresaId") Long empresaId);
    
    @Query(value = "SELECT * FROM clientes WHERE empresa_id = :empresaId AND tipo_cliente = :tipoCliente AND deleted = false ORDER BY nome_completo ASC", nativeQuery = true)
    List<Cliente> findByEmpresaIdAndTipoCliente(@Param("empresaId") Long empresaId, @Param("tipoCliente") String tipoCliente);
    
    @Query(value = "SELECT COUNT(*) FROM clientes WHERE empresa_id = :empresaId AND tipo_cliente = :tipoCliente AND deleted = false", nativeQuery = true)
    Long countByEmpresaIdAndTipoCliente(@Param("empresaId") Long empresaId, @Param("tipoCliente") String tipoCliente);
    
    @Query(value = "SELECT COUNT(*) FROM clientes WHERE empresa_id = :empresaId AND ativo = true AND deleted = false", nativeQuery = true)
    Long countByEmpresaIdAndAtivoTrue(@Param("empresaId") Long empresaId);
    
    @Query(value = "SELECT COUNT(*) FROM clientes WHERE empresa_id = :empresaId AND ativo = false AND deleted = false", nativeQuery = true)
    Long countByEmpresaIdAndAtivoFalse(@Param("empresaId") Long empresaId);

    @Query(value = "SELECT * FROM clientes WHERE cpf_cnpj = :cpfCnpj AND deleted = false", nativeQuery = true)
    Optional<Cliente> findByCpfCnpj(@Param("cpfCnpj") String cpfCnpj);
    
    @Query(value = "SELECT * FROM clientes WHERE email = :email AND deleted = false", nativeQuery = true)
    Optional<Cliente> findByEmail(@Param("email") String email);

    @Query(value = "SELECT * FROM clientes WHERE deleted = false " +
                   "AND (:searchTerm IS NULL OR :searchTerm = '' OR " +
                   "LOWER(nome_completo) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
                   "LOWER(cpf_cnpj) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
                   "LOWER(email) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
                   "AND (:tipoCliente IS NULL OR tipo_cliente = :tipoCliente) " +
                   "ORDER BY nome_completo ASC", nativeQuery = true)
    List<Cliente> findAllWithFilters(@Param("searchTerm") String searchTerm, @Param("tipoCliente") String tipoCliente);
    
    @Query(value = "SELECT * FROM clientes WHERE ativo = true AND deleted = false ORDER BY nome_completo ASC", nativeQuery = true)
    List<Cliente> findByAtivoTrue();
    
    @Query(value = "SELECT * FROM clientes WHERE ativo = false AND deleted = false ORDER BY nome_completo ASC", nativeQuery = true)
    List<Cliente> findByAtivoFalse();
    
    @Query(value = "SELECT COUNT(*) FROM clientes WHERE tipo_cliente = :tipoCliente AND deleted = false", nativeQuery = true)
    Long countByTipoCliente(@Param("tipoCliente") String tipoCliente);
    
    @Query(value = "SELECT COUNT(*) FROM clientes WHERE ativo = true AND deleted = false", nativeQuery = true)
    Long countByAtivoTrue();
    
    @Query(value = "SELECT COUNT(*) FROM clientes WHERE ativo = false AND deleted = false", nativeQuery = true)
    Long countByAtivoFalse();
}