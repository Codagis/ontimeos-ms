package com.ontimeos.ms.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Entidade responsável pelo controle de deslocamentos dos técnicos.
 * Registra quilometragem, custos e informações de viagem.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */

@Entity
@Table(name = "registros_deslocamento",
       indexes = {
           @Index(name = "idx_registro_deslocamento_os", columnList = "ordem_servico_id"),
           @Index(name = "idx_registro_deslocamento_tecnico", columnList = "tecnico_id"),
           @Index(name = "idx_registro_deslocamento_data", columnList = "data"),
           @Index(name = "idx_registro_deslocamento_placa", columnList = "placa_veiculo")
       })
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = {"ordemServico"})
public class RegistroDeslocamento extends AuditableEntity {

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

    @NotNull(message = "Data é obrigatória")
    @Column(name = "data", nullable = false)
    private LocalDate data;

    @NotBlank(message = "Placa do veículo é obrigatória")
    @Pattern(regexp = "[A-Z]{3}[0-9]{4}|[A-Z]{3}[0-9][A-Z][0-9]{2}", message = "Placa deve ter formato válido")
    @Column(name = "placa_veiculo", nullable = false, length = 8)
    private String placaVeiculo;

    @PositiveOrZero(message = "KM inicial deve ser positivo ou zero")
    @Column(name = "km_inicial", precision = 10)
    private Double kmInicial;

    @PositiveOrZero(message = "KM final deve ser positivo ou zero")
    @Column(name = "km_final", precision = 10)
    private Double kmFinal;

    @PositiveOrZero(message = "Total de KM deve ser positivo ou zero")
    @Column(name = "total_km", precision = 10)
    private Double totalKm;

    @Size(max = 200, message = "Local de saída deve ter no máximo 200 caracteres")
    @Column(name = "saida_de", length = 200)
    private String saidaDe;

    @Size(max = 200, message = "Local de chegada deve ter no máximo 200 caracteres")
    @Column(name = "chegada_em", length = 200)
    private String chegadaEm;

    @Column(name = "hora_saida")
    private LocalDateTime horaSaida;

    @Column(name = "hora_chegada")
    private LocalDateTime horaChegada;

    @Column(name = "observacoes", columnDefinition = "TEXT")
    private String observacoes;

    @Column(name = "tipo_combustivel", length = 50)
    private String tipoCombustivel;

    @Column(name = "valor_combustivel", precision = 10)
    private Double valorCombustivel;

    @Column(name = "pedagio", precision = 10)
    private Double pedagio;

    @Column(name = "outros_custos", precision = 10)
    private Double outrosCustos;

    @PrePersist
    protected void onCreate() {
        super.onCreate();
        calcularTotalKm();
    }

    @PreUpdate
    protected void onUpdate() {
        super.onUpdate();
        calcularTotalKm();
    }
	
    public void calcularTotalKm() {
        if (kmInicial != null && kmFinal != null && kmFinal >= kmInicial) {
            this.totalKm = kmFinal - kmInicial;
        }
    }
	
    public Double getCustoTotalDeslocamento() {
        double total = 0.0;
        if (valorCombustivel != null) total += valorCombustivel;
        if (pedagio != null) total += pedagio;
        if (outrosCustos != null) total += outrosCustos;
        return total;
    }
	
    public boolean isCompleto() {
        return kmInicial != null && kmFinal != null && 
               saidaDe != null && chegadaEm != null;
    }
	
    public boolean isDoDiaAtual() {
        return data != null && data.equals(LocalDate.now());
    }
	
    public Long getDuracaoMinutos() {
        if (horaSaida == null || horaChegada == null) return null;
        return java.time.temporal.ChronoUnit.MINUTES.between(horaSaida, horaChegada);
    }
	
    public String getPlacaFormatada() {
        if (placaVeiculo == null) return null;
        return placaVeiculo.toUpperCase();
    }
}