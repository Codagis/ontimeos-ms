package com.ontimeos.ms.model;

import com.ontimeos.ms.enumerator.TipoItemOrcamento;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.*;

/**
 * Entidade responsável pelo gerenciamento de itens de orçamento.
 * Representa peças, materiais e serviços incluídos em um orçamento.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */

@Entity
@Table(name = "itens_orcamento",
       indexes = {
           @Index(name = "idx_item_orcamento_orcamento", columnList = "orcamento_id"),
           @Index(name = "idx_item_orcamento_peca", columnList = "peca_material_id"),
           @Index(name = "idx_item_orcamento_servico", columnList = "tipo_servico_id"),
           @Index(name = "idx_item_orcamento_tipo", columnList = "tipo_item")
       })
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = {"orcamento", "pecaMaterial"})
public class ItemOrcamento extends AuditableEntity {

    @NotNull(message = "Orçamento é obrigatório")
    @ManyToOne(fetch = FetchType.LAZY) 
    @JoinColumn(name = "orcamento_id", nullable = false)
    private Orcamento orcamento;

    @NotNull(message = "Empresa é obrigatória")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "empresa_id", nullable = false)
    private Empresa empresa;

    @ManyToOne(fetch = FetchType.LAZY) 
    @JoinColumn(name = "peca_material_id")
    private PecaMaterial pecaMaterial;

    @ManyToOne(fetch = FetchType.LAZY) 
    @JoinColumn(name = "tipo_servico_id")
    private TipoServico tipoServico;

    @NotBlank(message = "Descrição é obrigatória")
    @Size(max = 500, message = "Descrição deve ter no máximo 500 caracteres")
    @Column(name = "descricao", nullable = false, length = 500)
    private String descricao; 

    @NotNull(message = "Quantidade é obrigatória")
    @Positive(message = "Quantidade deve ser positiva")
    @Column(name = "quantidade", nullable = false, precision = 10)
    private Double quantidade; 

    @NotNull(message = "Valor unitário é obrigatório")
    @PositiveOrZero(message = "Valor unitário deve ser positivo ou zero")
    @Column(name = "valor_unitario", nullable = false, precision = 10)
    private Double valorUnitario; 

    @PositiveOrZero(message = "Subtotal deve ser positivo ou zero")
    @Column(name = "subtotal", precision = 10)
    private Double subtotal;

    @NotNull(message = "Tipo do item é obrigatório")
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_item", nullable = false, length = 20)
    private TipoItemOrcamento tipoItem;

    @Column(name = "unidade", length = 20)
    private String unidade;

    @Column(name = "desconto_percentual", precision = 5)
    private Double descontoPercentual;

    @Column(name = "desconto_valor", precision = 10)
    private Double descontoValor;

    @Column(name = "observacoes", columnDefinition = "TEXT")
    private String observacoes;

    @PrePersist
    protected void onCreate() {
        super.onCreate();
        calcularSubtotal();
    }

    @PreUpdate
    protected void onUpdate() {
        super.onUpdate();
        calcularSubtotal();
    }
	
    public void calcularSubtotal() {
        if (quantidade != null && valorUnitario != null) {
            Double total = quantidade * valorUnitario;
            
            if (descontoPercentual != null && descontoPercentual > 0) {
                total = total * (1 - descontoPercentual / 100);
            }
            
            if (descontoValor != null && descontoValor > 0) {
                total = Math.max(0, total - descontoValor);
            }
            
            this.subtotal = total;
        }
    }
	
    public Double getValorTotalSemDesconto() {
        if (quantidade == null || valorUnitario == null) return null;
        return quantidade * valorUnitario;
    }
	
    public Double getValorTotalDesconto() {
        Double totalSemDesconto = getValorTotalSemDesconto();
        if (totalSemDesconto == null) return null;
        
        Double totalComDesconto = subtotal != null ? subtotal : totalSemDesconto;
        return totalSemDesconto - totalComDesconto;
    }
	
    public boolean temDesconto() {
        return (descontoPercentual != null && descontoPercentual > 0) ||
               (descontoValor != null && descontoValor > 0);
    }
	
    public boolean isPeca() {
        return tipoItem == TipoItemOrcamento.PECA;
    }
	
    public boolean isServico() {
        return tipoItem == TipoItemOrcamento.SERVICO;
    }
	
    public String getDescricaoCompleta() {
        StringBuilder sb = new StringBuilder(descricao);
        if (quantidade != null && unidade != null) {
            sb.append(" (").append(quantidade).append(" ").append(unidade).append(")");
        }
        return sb.toString();
    }
}