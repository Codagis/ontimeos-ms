package com.ontimeos.ms.model;

import com.ontimeos.ms.enumerator.TipoCliente;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Entidade responsável pelo gerenciamento de clientes do sistema.
 * Representa tanto pessoas físicas quanto jurídicas com seus dados completos.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */

@Entity
@Table(name = "clientes",
       indexes = {
           @Index(name = "idx_cliente_cpf_cnpj", columnList = "cpf_cnpj"),
           @Index(name = "idx_cliente_email", columnList = "email"),
           @Index(name = "idx_cliente_tipo", columnList = "tipo_cliente"),
           @Index(name = "idx_cliente_cep", columnList = "cep"),
           @Index(name = "idx_cliente_cidade", columnList = "cidade"),
           @Index(name = "idx_cliente_estado", columnList = "estado"),
           @Index(name = "idx_cliente_deleted", columnList = "deleted")
       },
       uniqueConstraints = {
           @UniqueConstraint(name = "uk_cliente_cpf_cnpj", columnNames = "cpf_cnpj"),
           @UniqueConstraint(name = "uk_cliente_email", columnNames = "email")
       })
@Data 
@NoArgsConstructor 
@AllArgsConstructor 
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = {"empresa"})
public class Cliente extends BaseEntity {

    @NotNull(message = "Tipo de cliente é obrigatório")
    @Enumerated(EnumType.STRING) 
    @Column(name = "tipo_cliente", nullable = false, length = 20)
    private TipoCliente tipoCliente;

    @NotBlank(message = "Nome completo é obrigatório")
    @Size(max = 200, message = "Nome completo deve ter no máximo 200 caracteres")
    @Column(name = "nome_completo", nullable = false, length = 200)
    private String nomeCompleto; 

    @NotBlank(message = "CPF/CNPJ é obrigatório")
    @Pattern(regexp = "\\d{11}|\\d{14}", message = "CPF deve ter 11 dígitos ou CNPJ deve ter 14 dígitos")
    @Column(name = "cpf_cnpj", nullable = false, unique = true, length = 14)
    private String cpfCnpj; 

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

    @NotBlank(message = "Rua é obrigatória")
    @Size(max = 200, message = "Rua deve ter no máximo 200 caracteres")
    @Column(name = "rua", nullable = false, length = 200)
    private String rua;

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

    @Column(name = "ativo", nullable = false)
    private Boolean ativo = true;

    @Column(name = "observacoes", columnDefinition = "TEXT")
    private String observacoes;

    @OneToMany(mappedBy = "cliente", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Equipamento> equipamentos = new ArrayList<>();

    @OneToMany(mappedBy = "cliente", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<OrdemServico> ordensServico = new ArrayList<>();

    @OneToMany(mappedBy = "cliente", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Orcamento> orcamentos = new ArrayList<>();

    @NotNull(message = "Empresa é obrigatória")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "empresa_id", nullable = false)
    private Empresa empresa;
	
    public boolean isPessoaFisica() {
        return tipoCliente == TipoCliente.PESSOA_FISICA;
    }

    public boolean isPessoaJuridica() {
        return tipoCliente == TipoCliente.PESSOA_JURIDICA;
    }

    public String getCpfCnpjFormatado() {
        if (cpfCnpj == null) return null;
        
        if (cpfCnpj.length() == 11) {
            // Formatar CPF: 000.000.000-00
            return cpfCnpj.replaceAll("(\\d{3})(\\d{3})(\\d{3})(\\d{2})", "$1.$2.$3-$4");
        } else if (cpfCnpj.length() == 14) {
            // Formatar CNPJ: 00.000.000/0000-00
            return cpfCnpj.replaceAll("(\\d{2})(\\d{3})(\\d{3})(\\d{4})(\\d{2})", "$1.$2.$3/$4-$5");
        }
        return cpfCnpj;
    }


    public String getCepFormatado() {
        if (cep == null) return null;
        return cep.replaceAll("(\\d{5})(\\d{3})", "$1-$2");
    }
}

