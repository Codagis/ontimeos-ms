package com.ontimeos.ms.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

/**
 * Entidade responsável pelo gerenciamento de perfis do sistema.
 * Um perfil pode ter várias permissões e é atribuído aos usuários.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */

@Entity
@Table(name = "perfis", 
       indexes = {
           @Index(name = "idx_perfil_nome", columnList = "nome"),
           @Index(name = "idx_perfil_deleted", columnList = "deleted")
       },
       uniqueConstraints = {
           @UniqueConstraint(name = "uk_perfil_nome_empresa", columnNames = {"nome", "empresa_id"})
       })
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = {"permissoes", "empresa"})
public class Perfil extends BaseEntity {

    @NotBlank(message = "Nome é obrigatório")
    @Size(max = 100, message = "Nome deve ter no máximo 100 caracteres")
    @Column(name = "nome", nullable = false, length = 100)
    private String nome;

    @Size(max = 255, message = "Descrição deve ter no máximo 255 caracteres")
    @Column(name = "descricao", length = 255)
    private String descricao;

    @Column(name = "ativo", nullable = false)
    private Boolean ativo = true;

    @NotNull(message = "Empresa é obrigatória")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "empresa_id", nullable = false)
    private Empresa empresa;

    @ManyToMany(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
        name = "perfil_permissoes",
        joinColumns = @JoinColumn(name = "perfil_id"),
        inverseJoinColumns = @JoinColumn(name = "permissao_id"),
        indexes = {
            @Index(name = "idx_perfil_permissoes_perfil", columnList = "perfil_id"),
            @Index(name = "idx_perfil_permissoes_permissao", columnList = "permissao_id")
        }
    )
    private Set<Permissao> permissoes = new HashSet<>();

    public boolean isAtivo() {
        return isActive() && ativo;
    }

    public void adicionarPermissao(Permissao permissao) {
        this.permissoes.add(permissao);
    }

    public void removerPermissao(Permissao permissao) {
        this.permissoes.remove(permissao);
    }

    public boolean possuiPermissao(String chavePermissao) {
        return permissoes.stream()
                .anyMatch(permissao -> permissao.getChave().equals(chavePermissao) && permissao.isAtiva());
    }
	
    public boolean possuiPermissao(Permissao permissao) {
        return permissoes.contains(permissao) && permissao.isAtiva();
    }
}
