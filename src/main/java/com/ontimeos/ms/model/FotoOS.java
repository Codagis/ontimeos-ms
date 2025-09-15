package com.ontimeos.ms.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Entidade responsável pelo gerenciamento de fotos das ordens de serviço.
 * Armazena imagens em Base64 com metadados e informações de qualidade.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */

@Entity
@Table(name = "fotos_os",
       indexes = {
           @Index(name = "idx_foto_os_ordem_servico", columnList = "ordem_servico_id"),
           @Index(name = "idx_foto_os_data_upload", columnList = "data_upload"),
           @Index(name = "idx_foto_os_tipo", columnList = "tipo_foto"),
           @Index(name = "idx_foto_os_ativo", columnList = "ativo")
       })
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = {"ordemServico"})
public class FotoOS extends AuditableEntity {

    @NotNull(message = "Ordem de serviço é obrigatória")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ordem_servico_id", nullable = false)
    private OrdemServico ordemServico;

    @NotNull(message = "Empresa é obrigatória")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "empresa_id", nullable = false)
    private Empresa empresa;

    @NotBlank(message = "Foto em Base64 é obrigatória")
    @Lob 
    @Column(name = "foto_base64", columnDefinition = "TEXT", nullable = false) 
    private String fotoBase64; 

    @Size(max = 500, message = "Descrição deve ter no máximo 500 caracteres")
    @Column(name = "descricao", length = 500)
    private String descricao; 

    @Size(max = 255, message = "Nome do arquivo deve ter no máximo 255 caracteres")
    @Column(name = "nome_arquivo_original", length = 255)
    private String nomeArquivoOriginal;

    @Size(max = 100, message = "Tipo de conteúdo deve ter no máximo 100 caracteres")
    @Column(name = "tipo_conteudo", length = 100)
    private String tipoConteudo;

    @Positive(message = "Tamanho do arquivo deve ser positivo")
    @Column(name = "tamanho_arquivo")
    private Long tamanhoArquivo;

    @Column(name = "data_upload")
    private LocalDateTime dataUpload;

    @Size(max = 500, message = "Caminho temporário deve ter no máximo 500 caracteres")
    @Column(name = "caminho_temporario", length = 500)
    private String caminhoTemporario;

    @Size(max = 50, message = "Tipo da foto deve ter no máximo 50 caracteres")
    @Column(name = "tipo_foto", length = 50)
    private String tipoFoto;

    @Column(name = "ativo", nullable = false)
    private Boolean ativo = true;

    @Column(name = "eh_principal")
    private Boolean ehPrincipal = false;

    @Column(name = "ordem_exibicao")
    private Integer ordemExibicao;

    @Column(name = "resolucao", length = 20)
    private String resolucao;

    @Column(name = "qualidade", precision = 3)
    private Double qualidade;

    @PrePersist
    protected void onCreate() {
        super.onCreate();
        if (dataUpload == null) {
            dataUpload = LocalDateTime.now();
        }
    }
	
    public boolean isFotoAtiva() {
        return ativo;
    }
	
    public boolean isPrincipal() {
        return Boolean.TRUE.equals(ehPrincipal);
    }
	
    public void definirComoPrincipal() {
        this.ehPrincipal = true;
    }
	
    public void removerComoPrincipal() {
        this.ehPrincipal = false;
    }
	
    public Double getTamanhoArquivoMB() {
        if (tamanhoArquivo == null) return null;
        return tamanhoArquivo / (1024.0 * 1024.0);
    }
	
    public boolean isImagemValida() {
        return tipoConteudo != null && 
               (tipoConteudo.startsWith("image/") || 
                tipoConteudo.equals("image/jpeg") || 
                tipoConteudo.equals("image/png") || 
                tipoConteudo.equals("image/jpg"));
    }
	
    public boolean isAltaQualidade() {
        return qualidade != null && qualidade >= 0.8;
    }
	
    public String getDescricaoCompleta() {
        StringBuilder sb = new StringBuilder();
        if (descricao != null && !descricao.isEmpty()) {
            sb.append(descricao);
        }
        if (tipoFoto != null && !tipoFoto.isEmpty()) {
            if (sb.length() > 0) sb.append(" - ");
            sb.append("Tipo: ").append(tipoFoto);
        }
        if (resolucao != null && !resolucao.isEmpty()) {
            if (sb.length() > 0) sb.append(" - ");
            sb.append("Resolução: ").append(resolucao);
        }
        return sb.toString();
    }
}