package com.ontimeos.ms.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Entidade responsável pelo controle de peças e materiais utilizados em ordens de serviço.
 * Gerencia quantidades requisitadas, utilizadas e devolvidas.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */

@Entity
@Table(name = "itens_os_utilizados",
       indexes = {
           @Index(name = "idx_item_os_utilizado_os", columnList = "ordem_servico_id"),
           @Index(name = "idx_item_os_utilizado_peca", columnList = "peca_material_id"),
           @Index(name = "idx_item_os_utilizado_data", columnList = "data_utilizacao")
       })
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = {"ordemServico", "pecaMaterial"})
public class ItemOSUtilizado extends AuditableEntity {

    @NotNull(message = "Ordem de serviço é obrigatória")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ordem_servico_id", nullable = false)
    private OrdemServico ordemServico;

    @NotNull(message = "Peça/Material é obrigatório")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "peca_material_id", nullable = false)
    private PecaMaterial pecaMaterial;

    @NotNull(message = "Empresa é obrigatória")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "empresa_id", nullable = false)
    private Empresa empresa;

    @PositiveOrZero(message = "Quantidade requisitada deve ser positiva ou zero")
    @Column(name = "quantidade_requisitada")
    private Integer quantidadeRequisitada = 0;

    @PositiveOrZero(message = "Quantidade utilizada deve ser positiva ou zero")
    @Column(name = "quantidade_utilizada")
    private Integer quantidadeUtilizada = 0;

    @PositiveOrZero(message = "Quantidade devolvida deve ser positiva ou zero")
    @Column(name = "quantidade_devolvida")
    private Integer quantidadeDevolvida = 0;

    @Column(name = "data_utilizacao")
    private LocalDateTime dataUtilizacao;

    @Column(name = "data_devolucao")
    private LocalDateTime dataDevolucao;

    @Column(name = "observacoes", columnDefinition = "TEXT")
    private String observacoes;

    @Column(name = "valor_unitario", precision = 10)
    private Double valorUnitario;

    @Column(name = "valor_total", precision = 10)
    private Double valorTotal;

    @Column(name = "status", length = 20)
    private String status;

    @PrePersist
    protected void onCreate() {
        super.onCreate();
        if (dataUtilizacao == null) {
            dataUtilizacao = LocalDateTime.now();
        }
        calcularValorTotal();
    }

    @PreUpdate
    protected void onUpdate() {
        super.onUpdate();
        calcularValorTotal();
    }
	
    public void calcularValorTotal() {
        if (quantidadeUtilizada != null && valorUnitario != null) {
            this.valorTotal = quantidadeUtilizada * valorUnitario;
        }
    }

    public Integer getQuantidadeEfetiva() {
        if (quantidadeUtilizada == null) return 0;
        if (quantidadeDevolvida == null) return quantidadeUtilizada;
        return Math.max(0, quantidadeUtilizada - quantidadeDevolvida);
    }
	
    public boolean isTotalmenteUtilizado() {
        return quantidadeUtilizada != null && quantidadeRequisitada != null &&
               quantidadeUtilizada.equals(quantidadeRequisitada);
    }
	
    public boolean isTotalmenteDevolvido() {
        return quantidadeDevolvida != null && quantidadeUtilizada != null &&
               quantidadeDevolvida.equals(quantidadeUtilizada);
    }
	
    public boolean isParcialmenteDevolvido() {
        return quantidadeDevolvida != null && quantidadeUtilizada != null &&
               quantidadeDevolvida > 0 && quantidadeDevolvida < quantidadeUtilizada;
    }
	
    public boolean temQuantidadeParaDevolver() {
        return getQuantidadeEfetiva() > 0;
    }
	
    public void utilizarQuantidade(Integer quantidade) {
        if (quantidade != null && quantidade > 0) {
            this.quantidadeUtilizada = (this.quantidadeUtilizada == null ? 0 : this.quantidadeUtilizada) + quantidade;
            this.dataUtilizacao = LocalDateTime.now();
            calcularValorTotal();
        }
    }
	
    public void devolverQuantidade(Integer quantidade) {
        if (quantidade != null && quantidade > 0 && temQuantidadeParaDevolver()) {
            Integer quantidadeDisponivel = getQuantidadeEfetiva();
            Integer quantidadeADevolver = Math.min(quantidade, quantidadeDisponivel);
            
            this.quantidadeDevolvida = (this.quantidadeDevolvida == null ? 0 : this.quantidadeDevolvida) + quantidadeADevolver;
            this.dataDevolucao = LocalDateTime.now();
        }
    }
	
    public void atualizarStatus() {
        if (isTotalmenteDevolvido()) {
            this.status = "DEVOLVIDO";
        } else if (isParcialmenteDevolvido()) {
            this.status = "PARCIALMENTE_DEVOLVIDO";
        } else if (isTotalmenteUtilizado()) {
            this.status = "UTILIZADO";
        } else {
            this.status = "REQUISITADO";
        }
    }
}