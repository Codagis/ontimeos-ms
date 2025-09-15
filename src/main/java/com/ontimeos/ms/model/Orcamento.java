package com.ontimeos.ms.model;

import com.ontimeos.ms.enumerator.StatusOrcamento;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidade responsável pelo gerenciamento de orçamentos do sistema.
 * Representa propostas comerciais com itens, valores e condições de pagamento.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */

@Entity
@Table(name = "orcamentos",
       indexes = {
           @Index(name = "idx_orcamento_numero", columnList = "numero_orcamento"),
           @Index(name = "idx_orcamento_status", columnList = "status"),
           @Index(name = "idx_orcamento_cliente", columnList = "cliente_id"),
           @Index(name = "idx_orcamento_data_criacao", columnList = "data_criacao"),
           @Index(name = "idx_orcamento_data_validade", columnList = "data_validade"),
           @Index(name = "idx_orcamento_deleted", columnList = "deleted")
       },
       uniqueConstraints = {
           @UniqueConstraint(name = "uk_orcamento_numero", columnNames = "numero_orcamento")
       })
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = {"cliente", "empresa"})
public class Orcamento extends BaseEntity {

    @NotBlank(message = "Número do orçamento é obrigatório")
    @Size(max = 20, message = "Número do orçamento deve ter no máximo 20 caracteres")
    @Column(name = "numero_orcamento", nullable = false, unique = true, length = 20)
    private String numeroOrcamento; 

    @NotNull(message = "Data de criação é obrigatória")
    @Column(name = "data_criacao", nullable = false)
    private LocalDate dataCriacao;

    @NotNull(message = "Data de validade é obrigatória")
    @Column(name = "data_validade", nullable = false)
    private LocalDate dataValidade;

    @NotNull(message = "Status é obrigatório")
    @Enumerated(EnumType.STRING) 
    @Column(name = "status", nullable = false, length = 20)
    private StatusOrcamento status; 

    @NotNull(message = "Cliente é obrigatório")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ordem_servico_id") 
    private OrdemServico ordemServicoOrigem;

    @Column(name = "observacoes_condicoes", columnDefinition = "TEXT")
    private String observacoesCondicoes; 

    @PositiveOrZero(message = "Valor total deve ser positivo ou zero")
    @Column(name = "valor_total", precision = 10)
    private Double valorTotal; 

    @Column(name = "desconto_percentual", precision = 5)
    private Double descontoPercentual;

    @Column(name = "desconto_valor", precision = 10)
    private Double descontoValor;

    @Column(name = "valor_final", precision = 10)
    private Double valorFinal;

    @Column(name = "prazo_entrega_dias")
    private Integer prazoEntregaDias;

    @Column(name = "condicoes_pagamento", length = 200)
    private String condicoesPagamento;

    @OneToMany(mappedBy = "orcamento", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<ItemOrcamento> itensOrcamento = new ArrayList<>();

    @NotNull(message = "Empresa é obrigatória")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "empresa_id", nullable = false)
    private Empresa empresa;

    public Double calcularValorTotal() {
        return itensOrcamento.stream()
                .filter(item -> item.getSubtotal() != null)
                .mapToDouble(ItemOrcamento::getSubtotal)
                .sum();
    }
	
    public Double calcularValorFinal() {
        Double total = calcularValorTotal();
        if (total == null) return null;

        Double valorComDesconto = total;
        
        if (descontoPercentual != null && descontoPercentual > 0) {
            valorComDesconto = total * (1 - descontoPercentual / 100);
        }
        
        if (descontoValor != null && descontoValor > 0) {
            valorComDesconto = Math.max(0, valorComDesconto - descontoValor);
        }
        
        return valorComDesconto;
    }
	
    public boolean isVencido() {
        return dataValidade != null && LocalDate.now().isAfter(dataValidade);
    }
	
    public boolean podeSerAprovado() {
        return status == StatusOrcamento.PENDENTE && !isVencido();
    }
	
    public boolean podeSerRejeitado() {
        return status == StatusOrcamento.PENDENTE;
    }
	
    public void aprovar() {
        if (podeSerAprovado()) {
            this.status = StatusOrcamento.APROVADO;
        }
    }
	
    public void rejeitar() {
        if (podeSerRejeitado()) {
            this.status = StatusOrcamento.REJEITADO;
        }
    }
	
    public Long getDiasRestantesVencimento() {
        if (dataValidade == null) return null;
        return ChronoUnit.DAYS.between(LocalDate.now(), dataValidade);
    }
	
    public boolean isProximoVencimento() {
        Long diasRestantes = getDiasRestantesVencimento();
        return diasRestantes != null && diasRestantes <= 7 && diasRestantes > 0;
    }
}