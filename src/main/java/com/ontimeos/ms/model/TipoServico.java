package com.ontimeos.ms.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Entidade responsável pelo gerenciamento de tipos de serviços oferecidos.
 * Define categorias, tempos médios e valores base para serviços.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */

@Entity
@Table(name = "tipos_servico",
       indexes = {
           @Index(name = "idx_tipo_servico_descricao", columnList = "descricao"),
           @Index(name = "idx_tipo_servico_categoria", columnList = "categoria"),
           @Index(name = "idx_tipo_servico_ativo", columnList = "ativo"),
           @Index(name = "idx_tipo_servico_deleted", columnList = "deleted")
       },
       uniqueConstraints = {
           @UniqueConstraint(name = "uk_tipo_servico_descricao", columnNames = "descricao")
       })
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = {"empresa"})
public class TipoServico extends BaseEntity {

    @NotBlank(message = "Descrição é obrigatória")
    @Size(max = 200, message = "Descrição deve ter no máximo 200 caracteres")
    @Column(name = "descricao", nullable = false, unique = true, length = 200)
    private String descricao;

    @Size(max = 100, message = "Categoria deve ter no máximo 100 caracteres")
    @Column(name = "categoria", length = 100)
    private String categoria;

    @PositiveOrZero(message = "Tempo médio deve ser positivo ou zero")
    @Column(name = "tempo_medio_horas", precision = 5)
    private Double tempoMedioHoras;

    @PositiveOrZero(message = "Valor base deve ser positivo ou zero")
    @Column(name = "valor_base", precision = 10)
    private Double valorBase;

    @Column(name = "ativo", nullable = false)
    private Boolean ativo = true;

    @Column(name = "observacoes", columnDefinition = "TEXT")
    private String observacoes;

    
    @OneToMany(mappedBy = "tipoServico", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<ItemOrcamento> itensOrcamento = new ArrayList<>();

    @NotNull(message = "Empresa é obrigatória")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "empresa_id", nullable = false)
    private Empresa empresa;
	
    public boolean isTipoServicoAtivo() {
        return isActive() && ativo;
    }
	
    public String getDescricaoCompleta() {
        StringBuilder sb = new StringBuilder(descricao);
        if (categoria != null && !categoria.isEmpty()) {
            sb.append(" (").append(categoria).append(")");
        }
        if (tempoMedioHoras != null) {
            sb.append(" - ").append(tempoMedioHoras).append("h");
        }
        return sb.toString();
    }
}