package com.ontimeos.ms.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * Entidade responsável pelo controle de tempo trabalhado pelos técnicos.
 * Registra horas de início, término e atividades realizadas.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */

@Entity
@Table(name = "registros_tempo",
       indexes = {
           @Index(name = "idx_registro_tempo_os", columnList = "ordem_servico_id"),
           @Index(name = "idx_registro_tempo_tecnico", columnList = "tecnico_id"),
           @Index(name = "idx_registro_tempo_inicio", columnList = "hora_inicio"),
           @Index(name = "idx_registro_tempo_termino", columnList = "hora_termino"),
           @Index(name = "idx_registro_tempo_data", columnList = "data_registro")
       })
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = {"ordemServico"})
public class RegistroTempo extends AuditableEntity {

    @NotNull(message = "Ordem de serviço é obrigatória")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ordem_servico_id", nullable = false)
    private OrdemServico ordemServico;

    @NotNull(message = "Técnico é obrigatório")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tecnico_id", nullable = false)
    private Usuario tecnico;

    @NotNull(message = "Empresa é obrigatória")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "empresa_id", nullable = false)
    private Empresa empresa;

    @NotNull(message = "Hora de início é obrigatória")
    @Column(name = "hora_inicio", nullable = false)
    private LocalDateTime horaInicio;

    @Column(name = "hora_termino")
    private LocalDateTime horaTermino;

    @PositiveOrZero(message = "Horas trabalhadas deve ser positivo ou zero")
    @Column(name = "horas_trabalhadas", precision = 5)
    private Double horasTrabalhadas;

    @Column(name = "data_registro")
    private LocalDateTime dataRegistro;

    @Column(name = "observacoes", columnDefinition = "TEXT")
    private String observacoes;

    @Column(name = "tipo_atividade", length = 100)
    private String tipoAtividade;

    @Column(name = "local_trabalho", length = 200)
    private String localTrabalho;

    @PrePersist
    protected void onCreate() {
        super.onCreate();
        if (dataRegistro == null) {
            dataRegistro = LocalDateTime.now();
        }
        if (horaInicio != null && horaTermino != null) {
            calcularHorasTrabalhadas();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        super.onUpdate();
        if (horaInicio != null && horaTermino != null) {
            calcularHorasTrabalhadas();
        }
    }
	
    public void calcularHorasTrabalhadas() {
        if (horaInicio != null && horaTermino != null) {
            long minutos = ChronoUnit.MINUTES.between(horaInicio, horaTermino);
            this.horasTrabalhadas = minutos / 60.0;
        }
    }
	
    public void finalizarRegistro() {
        if (horaTermino == null) {
            this.horaTermino = LocalDateTime.now();
            calcularHorasTrabalhadas();
        }
    }
	
    public boolean isAtivo() {
        return horaTermino == null;
    }
	
    public boolean isFinalizado() {
        return horaTermino != null;
    }
	
    public Long getDuracaoMinutos() {
        if (horaInicio == null || horaTermino == null) return null;
        return ChronoUnit.MINUTES.between(horaInicio, horaTermino);
    }
	
    public boolean isDoDiaAtual() {
        if (dataRegistro == null) return false;
        return dataRegistro.toLocalDate().equals(LocalDateTime.now().toLocalDate());
    }
}