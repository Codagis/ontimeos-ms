package com.ontimeos.ms.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

/**
 * Entidade responsável pelo gerenciamento de usuários do sistema.
 * Representa técnicos, administradores e outros perfis com controle de acesso.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */

@Entity
@Table(name = "usuarios", 
       indexes = {
           @Index(name = "idx_usuario_email", columnList = "email"),
           @Index(name = "idx_usuario_username", columnList = "username"),
           @Index(name = "idx_usuario_cracha", columnList = "cracha"),
           @Index(name = "idx_usuario_perfil", columnList = "perfil_id"),
           @Index(name = "idx_usuario_deleted", columnList = "deleted")
       },
       uniqueConstraints = {
           @UniqueConstraint(name = "uk_usuario_email", columnNames = "email"),
           @UniqueConstraint(name = "uk_usuario_username", columnNames = "username"),
           @UniqueConstraint(name = "uk_usuario_cracha", columnNames = "cracha")
       })
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = {"perfil", "empresa"})
public class Usuario extends BaseEntity {

    @NotBlank(message = "Nome é obrigatório")
    @Size(max = 100, message = "Nome deve ter no máximo 100 caracteres")
    @Column(name = "nome", nullable = false, length = 100)
    private String nome;

    @NotBlank(message = "Nome de usuário é obrigatório")
    @Size(max = 50, message = "Nome de usuário deve ter no máximo 50 caracteres")
    @Column(name = "username", nullable = false, unique = true, length = 50)
    private String username;

    @NotBlank(message = "Crachá é obrigatório")
    @Size(max = 20, message = "Crachá deve ter no máximo 20 caracteres")
    @Column(name = "cracha", nullable = false, unique = true, length = 20)
    private String cracha;

    @NotBlank(message = "Email é obrigatório")
    @Email(message = "Email deve ter formato válido")
    @Size(max = 100, message = "Email deve ter no máximo 100 caracteres")
    @Column(name = "email", nullable = false, unique = true, length = 100)
    private String email;

    @NotBlank(message = "Senha é obrigatória")
    @Size(min = 6, message = "Senha deve ter no mínimo 6 caracteres")
    @Column(name = "senha", nullable = false)
    private String senha;

    @NotNull(message = "Perfil é obrigatório")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "perfil_id", nullable = false)
    private Perfil perfil;

    @Lob
    @Column(name = "foto_perfil", columnDefinition = "TEXT")
    private String fotoPerfil;

    @Column(name = "ativo", nullable = false)
    private Boolean ativo = true;

    @Column(name = "ultimo_login")
    private java.time.LocalDateTime ultimoLogin;

    @Column(name = "tentativas_login_falhadas")
    private Integer tentativasLoginFalhadas = 0;

    @Column(name = "conta_bloqueada")
    private Boolean contaBloqueada = false;

    @Column(name = "root", nullable = false)
    private Boolean root = false;

    @NotNull(message = "Empresa é obrigatória")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "empresa_id", nullable = false)
    private Empresa empresa;
	
    public boolean podeFazerLogin() {
        return isActive() && ativo && (contaBloqueada == null || !contaBloqueada);
    }
	
    public void incrementarTentativasFalhadas() {
        this.tentativasLoginFalhadas = (this.tentativasLoginFalhadas == null ? 0 : this.tentativasLoginFalhadas) + 1;
		if (this.tentativasLoginFalhadas >= 5) {
            this.contaBloqueada = true;
        }
    }
	
    public void resetarTentativasFalhadas() {
        this.tentativasLoginFalhadas = 0;
        this.contaBloqueada = false;
    }

    public boolean possuiPermissao(String chavePermissao) {
        return isRoot() || (perfil != null && perfil.possuiPermissao(chavePermissao));
    }

    public boolean possuiPermissao(Permissao permissao) {
        return isRoot() || (perfil != null && perfil.possuiPermissao(permissao));
    }

    public boolean isRoot() {
        return root != null && root;
    }
}