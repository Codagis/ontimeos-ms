package com.ontimeos.ms.model;

import com.ontimeos.ms.enumerator.PrioridadeOS;
import com.ontimeos.ms.enumerator.StatusOS;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidade principal responsável pelo gerenciamento de ordens de serviço.
 * Representa solicitações de manutenção e reparo de equipamentos.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */

@Entity
@Table(name = "ordens_servico",
       indexes = {
           @Index(name = "idx_os_numero", columnList = "numero_os"),
           @Index(name = "idx_os_status", columnList = "status"),
           @Index(name = "idx_os_prioridade", columnList = "prioridade"),
           @Index(name = "idx_os_cliente", columnList = "cliente_id"),
           @Index(name = "idx_os_equipamento", columnList = "equipamento_id"),
           @Index(name = "idx_os_tecnico", columnList = "tecnico_id"),
           @Index(name = "idx_os_data_abertura", columnList = "data_abertura"),
           @Index(name = "idx_os_data_agendamento", columnList = "data_agendamento"),
           @Index(name = "idx_os_deleted", columnList = "deleted")
       },
       uniqueConstraints = {
           @UniqueConstraint(name = "uk_os_numero", columnNames = "numero_os")
       })
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = {"cliente", "empresa", "tecnicoAtribuido"})
public class OrdemServico extends BaseEntity {

    @NotBlank(message = "Número da OS é obrigatório")
    @Size(max = 20, message = "Número da OS deve ter no máximo 20 caracteres")
    @Column(name = "numero_os", nullable = false, unique = true, length = 20)
    private String numeroOS; 

    @NotNull(message = "Status é obrigatório")
    @Enumerated(EnumType.STRING) 
    @Column(name = "status", nullable = false, length = 20)
    private StatusOS status; 

    @Column(name = "data_abertura")
    private LocalDateTime dataAbertura;

    @Column(name = "data_agendamento")
    private LocalDateTime dataAgendamento;

    @Column(name = "data_fechamento")
    private LocalDateTime dataFechamento;

    @Column(name = "data_hora_emissao")
    private LocalDateTime dataHoraEmissao; 

    @NotNull(message = "Cliente é obrigatório")
    @ManyToOne(fetch = FetchType.LAZY) 
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    @NotNull(message = "Equipamento é obrigatório")
    @ManyToOne(fetch = FetchType.LAZY) 
    @JoinColumn(name = "equipamento_id", nullable = false)
    private Equipamento equipamento;

    @ManyToOne(fetch = FetchType.LAZY) 
    @JoinColumn(name = "tecnico_id") 
    private Usuario tecnicoAtribuido;

    @NotBlank(message = "Problema relatado é obrigatório")
    @Column(name = "problema_relatado", columnDefinition = "TEXT", nullable = false)
    private String problemaRelatado;

    @Column(name = "analise_falha", columnDefinition = "TEXT")
    private String analiseFalha; 

    @Column(name = "solucao_aplicada", columnDefinition = "TEXT")
    private String solucaoAplicada; 

    @NotNull(message = "Prioridade é obrigatória")
    @Enumerated(EnumType.STRING)
    @Column(name = "prioridade", nullable = false, length = 20)
    private PrioridadeOS prioridade;

    @Column(name = "observacoes", columnDefinition = "TEXT")
    private String observacoes;

    @Column(name = "tempo_estimado_horas")
    private Double tempoEstimadoHoras;

    @Column(name = "tempo_real_horas")
    private Double tempoRealHoras;

    @Column(name = "custo_total")
    private Double custoTotal;

    @OneToMany(mappedBy = "ordemServico", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<RegistroTempo> registrosTempo = new ArrayList<>();

    @OneToMany(mappedBy = "ordemServico", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<RegistroDeslocamento> registrosDeslocamento = new ArrayList<>();

    @OneToMany(mappedBy = "ordemServico", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<ItemOSUtilizado> itensUtilizados = new ArrayList<>();

    @OneToMany(mappedBy = "ordemServico", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<FotoOS> fotos = new ArrayList<>();

    @OneToOne(mappedBy = "ordemServico", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private AssinaturaOS assinatura;

    @NotNull(message = "Empresa é obrigatória")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "empresa_id", nullable = false)
    private Empresa empresa;

    public Double getTempoTotalTrabalhado() {
        return registrosTempo.stream()
                .filter(rt -> rt.getHorasTrabalhadas() != null)
                .mapToDouble(RegistroTempo::getHorasTrabalhadas)
                .sum();
    }
	
    public Double getTempoTotalDeslocamento() {
        return registrosDeslocamento.stream()
                .filter(rd -> rd.getTotalKm() != null)
                .mapToDouble(RegistroDeslocamento::getTotalKm)
                .sum();
    }
	
    public Long getIdadeOSDias() {
        if (dataAbertura == null) return null;
        return ChronoUnit.DAYS.between(dataAbertura, LocalDateTime.now());
    }
	
    public boolean isAtrasada() {
        if (dataAgendamento == null || status == StatusOS.ENCERRADA) return false;
        return LocalDateTime.now().isAfter(dataAgendamento);
    }
	
    public boolean podeSerFechada() {
        return status != StatusOS.ENCERRADA &&
               analiseFalha != null && 
               solucaoAplicada != null &&
               assinatura != null;
    }
	
    public void fecharOS() {
        if (podeSerFechada()) {
            this.status = StatusOS.ENCERRADA;
            this.dataFechamento = LocalDateTime.now();
            this.tempoRealHoras = getTempoTotalTrabalhado();
        }
    }

    public boolean isAltaPrioridade() {
        return prioridade == PrioridadeOS.ALTA || prioridade == PrioridadeOS.URGENTE;
    }

    public int getPercentualConclusao() {
        return switch (status) {
			case EM_ABERTO -> 10;
            case ATRIBUIDA -> 20;
            case EM_ANDAMENTO -> 50;
            case PENDENTE_PECAS -> 70;
            case AGUARDANDO_APROVACAO -> 80;
			case CONCLUIDA, ENCERRADA -> 100;
			case CANCELADA -> 0;
        };
    }
}