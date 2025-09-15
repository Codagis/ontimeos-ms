package com.ontimeos.ms.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

/**
 * Entidade responsável pelo gerenciamento de permissões do sistema.
 * Define as ações que podem ser executadas pelos usuários.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */

@Entity
@Table(name = "permissoes", 
       indexes = {
           @Index(name = "idx_permissao_chave", columnList = "chave"),
           @Index(name = "idx_permissao_deleted", columnList = "deleted")
       },
       uniqueConstraints = {
           @UniqueConstraint(name = "uk_permissao_chave", columnNames = "chave")
       })
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = {"empresa"})
public class Permissao extends BaseEntity {

    @NotBlank(message = "Nome é obrigatório")
    @Size(max = 100, message = "Nome deve ter no máximo 100 caracteres")
    @Column(name = "nome", nullable = false, length = 100)
    private String nome;

    @NotBlank(message = "Descrição é obrigatória")
    @Size(max = 255, message = "Descrição deve ter no máximo 255 caracteres")
    @Column(name = "descricao", nullable = false, length = 255)
    private String descricao;

    @NotBlank(message = "Chave é obrigatória")
    @Size(max = 50, message = "Chave deve ter no máximo 50 caracteres")
    @Column(name = "chave", nullable = false, unique = true, length = 50)
    private String chave;

    @Size(max = 100, message = "Categoria deve ter no máximo 100 caracteres")
    @Column(name = "categoria", length = 100)
    private String categoria;

    @Column(name = "ativo", nullable = false)
    private Boolean ativo = true;

    @NotNull(message = "Empresa é obrigatória")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "empresa_id", nullable = false)
    private Empresa empresa;
	
    public boolean isAtiva() {
        return isActive() && ativo;
    }
}
