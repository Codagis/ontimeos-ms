package com.ontimeos.ms.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Entidade responsável pelo gerenciamento de empresas no sistema whitelabel.
 * Representa as empresas que utilizam o sistema com seus dados corporativos e customizações.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */

@Entity
@Table(name = "empresas",
       indexes = {
           @Index(name = "idx_empresa_cnpj", columnList = "cnpj"),
           @Index(name = "idx_empresa_email", columnList = "email"),
           @Index(name = "idx_empresa_razao_social", columnList = "razao_social"),
           @Index(name = "idx_empresa_nome_fantasia", columnList = "nome_fantasia"),
           @Index(name = "idx_empresa_ativo", columnList = "ativo"),
           @Index(name = "idx_empresa_deleted", columnList = "deleted")
       },
       uniqueConstraints = {
           @UniqueConstraint(name = "uk_empresa_cnpj", columnNames = "cnpj"),
           @UniqueConstraint(name = "uk_empresa_email", columnNames = "email")
       })
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = {"usuarios", "clientes", "tiposServico"})
public class Empresa extends BaseEntity {

    @NotBlank(message = "Razão social é obrigatória")
    @Size(max = 200, message = "Razão social deve ter no máximo 200 caracteres")
    @Column(name = "razao_social", nullable = false, length = 200)
    private String razaoSocial;

    @NotBlank(message = "Nome fantasia é obrigatório")
    @Size(max = 200, message = "Nome fantasia deve ter no máximo 200 caracteres")
    @Column(name = "nome_fantasia", nullable = false, length = 200)
    private String nomeFantasia;

    @NotBlank(message = "CNPJ é obrigatório")
    @Pattern(regexp = "\\d{14}", message = "CNPJ deve ter 14 dígitos")
    @Column(name = "cnpj", nullable = false, unique = true, length = 14)
    private String cnpj;

    @NotBlank(message = "Inscrição estadual é obrigatória")
    @Size(max = 20, message = "Inscrição estadual deve ter no máximo 20 caracteres")
    @Column(name = "inscricao_estadual", nullable = false, length = 20)
    private String inscricaoEstadual;

    @Size(max = 20, message = "Inscrição municipal deve ter no máximo 20 caracteres")
    @Column(name = "inscricao_municipal", length = 20)
    private String inscricaoMunicipal;

    @NotBlank(message = "Email é obrigatório")
    @Email(message = "Email deve ter formato válido")
    @Size(max = 100, message = "Email deve ter no máximo 100 caracteres")
    @Column(name = "email", nullable = false, unique = true, length = 100)
    private String email;

    @NotBlank(message = "Telefone principal é obrigatório")
    @Pattern(regexp = "\\(?\\d{2}\\)?\\s?\\d{4,5}-?\\d{4}", message = "Telefone deve ter formato válido")
    @Column(name = "telefone_principal", nullable = false, length = 20)
    private String telefonePrincipal;

    @Pattern(regexp = "\\(?\\d{2}\\)?\\s?\\d{4,5}-?\\d{4}", message = "Telefone adicional deve ter formato válido")
    @Column(name = "telefone_adicional", length = 20)
    private String telefoneAdicional;

    @NotBlank(message = "CEP é obrigatório")
    @Pattern(regexp = "\\d{5}-?\\d{3}", message = "CEP deve ter formato válido")
    @Column(name = "cep", nullable = false, length = 9)
    private String cep;

    @NotBlank(message = "Logradouro é obrigatório")
    @Size(max = 200, message = "Logradouro deve ter no máximo 200 caracteres")
    @Column(name = "logradouro", nullable = false, length = 200)
    private String logradouro;

    @NotBlank(message = "Número é obrigatório")
    @Size(max = 10, message = "Número deve ter no máximo 10 caracteres")
    @Column(name = "numero", nullable = false, length = 10)
    private String numero;

    @Size(max = 100, message = "Complemento deve ter no máximo 100 caracteres")
    @Column(name = "complemento", length = 100)
    private String complemento;

    @NotBlank(message = "Bairro é obrigatório")
    @Size(max = 100, message = "Bairro deve ter no máximo 100 caracteres")
    @Column(name = "bairro", nullable = false, length = 100)
    private String bairro;

    @NotBlank(message = "Cidade é obrigatória")
    @Size(max = 100, message = "Cidade deve ter no máximo 100 caracteres")
    @Column(name = "cidade", nullable = false, length = 100)
    private String cidade;

    @NotBlank(message = "Estado é obrigatório")
    @Size(min = 2, max = 2, message = "Estado deve ter exatamente 2 caracteres")
    @Column(name = "estado", nullable = false, length = 2)
    private String estado;

    @Size(max = 7, message = "Cor primária deve ter formato hexadecimal válido")
    @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "Cor primária deve ser um código hexadecimal válido")
    @Column(name = "cor_primaria", length = 7)
    private String corPrimaria = "#1976d2";

    @Size(max = 7, message = "Cor secundária deve ter formato hexadecimal válido")
    @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "Cor secundária deve ser um código hexadecimal válido")
    @Column(name = "cor_secundaria", length = 7)
    private String corSecundaria = "#424242";

    @Size(max = 7, message = "Cor de destaque deve ter formato hexadecimal válido")
    @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "Cor de destaque deve ser um código hexadecimal válido")
    @Column(name = "cor_destaque", length = 7)
    private String corDestaque = "#ff5722";

    @Size(max = 7, message = "Cor de sucesso deve ter formato hexadecimal válido")
    @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "Cor de sucesso deve ser um código hexadecimal válido")
    @Column(name = "cor_sucesso", length = 7)
    private String corSucesso = "#4caf50";

    @Size(max = 7, message = "Cor de aviso deve ter formato hexadecimal válido")
    @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "Cor de aviso deve ser um código hexadecimal válido")
    @Column(name = "cor_aviso", length = 7)
    private String corAviso = "#ff9800";

    @Size(max = 7, message = "Cor de erro deve ter formato hexadecimal válido")
    @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "Cor de erro deve ser um código hexadecimal válido")
    @Column(name = "cor_erro", length = 7)
    private String corErro = "#f44336";

    @Lob
    @Column(name = "logo", columnDefinition = "TEXT")
    private String logo;

    @Lob
    @Column(name = "logo_favicon", columnDefinition = "TEXT")
    private String logoFavicon;

    @Lob
    @Column(name = "logo_login", columnDefinition = "TEXT")
    private String logoLogin;

    @Size(max = 100, message = "Título do sistema deve ter no máximo 100 caracteres")
    @Column(name = "titulo_sistema", length = 100)
    private String tituloSistema = "OntimeOS";

    @Size(max = 255, message = "Descrição do sistema deve ter no máximo 255 caracteres")
    @Column(name = "descricao_sistema", length = 255)
    private String descricaoSistema;

    @Size(max = 100, message = "Nome da empresa no rodapé deve ter no máximo 100 caracteres")
    @Column(name = "nome_rodape", length = 100)
    private String nomeRodape;

    @Size(max = 500, message = "Texto do rodapé deve ter no máximo 500 caracteres")
    @Column(name = "texto_rodape", length = 500)
    private String textoRodape;

    @Size(max = 255, message = "URL do site deve ter no máximo 255 caracteres")
    @Column(name = "url_site", length = 255)
    private String urlSite;

    @Size(max = 255, message = "URL do suporte deve ter no máximo 255 caracteres")
    @Column(name = "url_suporte", length = 255)
    private String urlSuporte;

    @Column(name = "mostrar_logo_navbar")
    private Boolean mostrarLogoNavbar = true;

    @Column(name = "mostrar_logo_login")
    private Boolean mostrarLogoLogin = true;

    @Column(name = "mostrar_titulo_sistema")
    private Boolean mostrarTituloSistema = true;

    @Column(name = "mostrar_rodape")
    private Boolean mostrarRodape = true;

    @Column(name = "tema_escuro")
    private Boolean temaEscuro = false;

    @Column(name = "ativo", nullable = false)
    private Boolean ativo = true;

    @Column(name = "observacoes", columnDefinition = "TEXT")
    private String observacoes;

    @OneToMany(mappedBy = "empresa", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Usuario> usuarios = new ArrayList<>();

    @OneToMany(mappedBy = "empresa", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Cliente> clientes = new ArrayList<>();

    @OneToMany(mappedBy = "empresa", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<TipoServico> tiposServico = new ArrayList<>();

    public String getCnpjFormatado() {
        if (cnpj == null) return null;
        return cnpj.replaceAll("(\\d{2})(\\d{3})(\\d{3})(\\d{4})(\\d{2})", "$1.$2.$3/$4-$5");
    }

    public String getCepFormatado() {
        if (cep == null) return null;
        return cep.replaceAll("(\\d{5})(\\d{3})", "$1-$2");
    }

    public String getEnderecoCompleto() {
        StringBuilder endereco = new StringBuilder();
        if (logradouro != null) endereco.append(logradouro);
        if (numero != null) endereco.append(", ").append(numero);
        if (complemento != null && !complemento.isEmpty()) endereco.append(", ").append(complemento);
        if (bairro != null) endereco.append(" - ").append(bairro);
        if (cidade != null) endereco.append(", ").append(cidade);
        if (estado != null) endereco.append("/").append(estado);
        if (cep != null) endereco.append(" - ").append(getCepFormatado());
        return endereco.toString();
    }

    public boolean temCustomizacaoVisual() {
        return (corPrimaria != null && !corPrimaria.equals("#1976d2")) ||
               (corSecundaria != null && !corSecundaria.equals("#424242")) ||
               (corDestaque != null && !corDestaque.equals("#ff5722")) ||
               logo != null ||
               logoLogin != null ||
               (tituloSistema != null && !tituloSistema.equals("OntimeOS"));
    }

    public boolean temLogo() {
        return logo != null && !logo.isEmpty();
    }

    public boolean temLogoLogin() {
        return logoLogin != null && !logoLogin.isEmpty();
    }

    public boolean temFavicon() {
        return logoFavicon != null && !logoFavicon.isEmpty();
    }

    public void aplicarTemaPadrao() {
        this.corPrimaria = "#1976d2";
        this.corSecundaria = "#424242";
        this.corDestaque = "#ff5722";
        this.corSucesso = "#4caf50";
        this.corAviso = "#ff9800";
        this.corErro = "#f44336";
        this.tituloSistema = "OntimeOS";
        this.temaEscuro = false;
    }
}
