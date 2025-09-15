package com.ontimeos.ms.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Entidade responsável pelo gerenciamento de assinaturas digitais de ordens de serviço.
 * Armazena assinaturas de clientes e técnicos, além de informações de coleta e validação.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */

@Entity
@Table(name = "assinaturas_os",
       indexes = {
           @Index(name = "idx_assinatura_os_ordem_servico", columnList = "ordem_servico_id"),
           @Index(name = "idx_assinatura_os_data_coleta", columnList = "data_hora_coleta"),
           @Index(name = "idx_assinatura_os_status", columnList = "status")
       },
       uniqueConstraints = {
           @UniqueConstraint(name = "uk_assinatura_os_ordem_servico", columnNames = "ordem_servico_id")
       })
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = {"ordemServico"})
public class AssinaturaOS extends AuditableEntity {

    @NotNull(message = "Ordem de serviço é obrigatória")
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ordem_servico_id", nullable = false, unique = true)
    private OrdemServico ordemServico;

    @NotNull(message = "Empresa é obrigatória")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "empresa_id", nullable = false)
    private Empresa empresa;

    @Lob
    @Column(name = "assinatura_cliente_base64", columnDefinition = "TEXT")
    private String assinaturaClienteBase64;

    @Size(max = 200, message = "Nome do cliente responsável deve ter no máximo 200 caracteres")
    @Column(name = "nome_cliente_responsavel", length = 200)
    private String nomeClienteResponsavel;

    @Pattern(regexp = "\\d{11}|\\d{14}", message = "Documento deve ter formato válido (CPF ou CNPJ)")
    @Column(name = "documento_cliente_responsavel", length = 14)
    private String documentoClienteResponsavel;

    @Lob
    @Column(name = "assinatura_tecnico_base64", columnDefinition = "TEXT")
    private String assinaturaTecnicoBase64;

    @Size(max = 200, message = "Nome do técnico responsável deve ter no máximo 200 caracteres")
    @Column(name = "nome_tecnico_responsavel", length = 200)
    private String nomeTecnicoResponsavel;

    @Column(name = "data_hora_coleta")
    private LocalDateTime dataHoraColeta;

    @Size(max = 20, message = "Status deve ter no máximo 20 caracteres")
    @Column(name = "status", length = 20)
    private String status;

    @Column(name = "observacoes", columnDefinition = "TEXT")
    private String observacoes;

    @Column(name = "ip_coleta", length = 45)
    private String ipColeta;

    @Column(name = "user_agent", length = 500)
    private String userAgent;

    @Column(name = "localizacao_coleta", length = 200)
    private String localizacaoColeta;

    @Column(name = "eh_digital")
    private Boolean ehDigital = true;

    @Column(name = "qualidade_assinatura", precision = 3)
    private Double qualidadeAssinatura;

    @PrePersist
    protected void onCreate() {
        super.onCreate();
        if (dataHoraColeta == null) {
            dataHoraColeta = LocalDateTime.now();
        }
        if (status == null) {
            status = "PENDENTE";
        }
    }
	
    public boolean isCompleta() {
        return assinaturaClienteBase64 != null && 
               assinaturaTecnicoBase64 != null &&
               nomeClienteResponsavel != null &&
               nomeTecnicoResponsavel != null;
    }
	
    public boolean isPendente() {
        return "PENDENTE".equals(status);
    }
	
    public boolean isAssinada() {
        return "ASSINADA".equals(status);
    }
	
    public boolean isRejeitada() {
        return "REJEITADA".equals(status);
    }
	
    public void marcarComoAssinada() {
        this.status = "ASSINADA";
        this.dataHoraColeta = LocalDateTime.now();
    }
	
    public void marcarComoRejeitada() {
        this.status = "REJEITADA";
    }
	
    public boolean temAssinaturaCliente() {
        return assinaturaClienteBase64 != null && !assinaturaClienteBase64.isEmpty();
    }
	
    public boolean temAssinaturaTecnico() {
        return assinaturaTecnicoBase64 != null && !assinaturaTecnicoBase64.isEmpty();
    }
	
    public boolean isAltaQualidade() {
        return qualidadeAssinatura != null && qualidadeAssinatura >= 0.8;
    }
	
    public String getDocumentoClienteFormatado() {
        if (documentoClienteResponsavel == null) return null;
        if (documentoClienteResponsavel.length() == 11) {
            return documentoClienteResponsavel.replaceAll("(\\d{3})(\\d{3})(\\d{3})(\\d{2})", "$1.$2.$3-$4");
        } else if (documentoClienteResponsavel.length() == 14) {
            return documentoClienteResponsavel.replaceAll("(\\d{2})(\\d{3})(\\d{3})(\\d{4})(\\d{2})", "$1.$2.$3/$4-$5");
        }
        return documentoClienteResponsavel;
    }
	
    public String getDescricaoCompleta() {
        StringBuilder sb = new StringBuilder();
        if (nomeClienteResponsavel != null) {
            sb.append("Cliente: ").append(nomeClienteResponsavel);
        }
        if (nomeTecnicoResponsavel != null) {
            if (sb.length() > 0) sb.append(" | ");
            sb.append("Técnico: ").append(nomeTecnicoResponsavel);
        }
        if (status != null) {
            if (sb.length() > 0) sb.append(" | ");
            sb.append("Status: ").append(status);
        }
        return sb.toString();
    }
}