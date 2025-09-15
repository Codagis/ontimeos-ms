package com.ontimeos.ms.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Entidade responsável pelo gerenciamento de peças e materiais do estoque.
 * Controla inventário, preços e informações de fornecedores.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */

@Entity
@Table(name = "pecas_materiais",
       indexes = {
           @Index(name = "idx_peca_codigo", columnList = "codigo"),
           @Index(name = "idx_peca_descricao", columnList = "descricao"),
           @Index(name = "idx_peca_categoria", columnList = "categoria"),
           @Index(name = "idx_peca_estoque", columnList = "estoque"),
           @Index(name = "idx_peca_ativo", columnList = "ativo"),
           @Index(name = "idx_peca_deleted", columnList = "deleted")
       },
       uniqueConstraints = {
           @UniqueConstraint(name = "uk_peca_codigo", columnNames = "codigo")
       })
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = {"empresa"})
public class PecaMaterial extends BaseEntity {

    @NotBlank(message = "Código é obrigatório")
    @Size(max = 50, message = "Código deve ter no máximo 50 caracteres")
    @Column(name = "codigo", nullable = false, unique = true, length = 50)
    private String codigo;

    @NotBlank(message = "Descrição é obrigatória")
    @Size(max = 200, message = "Descrição deve ter no máximo 200 caracteres")
    @Column(name = "descricao", nullable = false, length = 200)
    private String descricao;

    @PositiveOrZero(message = "Preço deve ser positivo ou zero")
    @Column(name = "preco", precision = 10)
    private Double preco;

    @PositiveOrZero(message = "Estoque deve ser positivo ou zero")
    @Column(name = "estoque", nullable = false)
    private Integer estoque = 0;

    @Size(max = 100, message = "Categoria deve ter no máximo 100 caracteres")
    @Column(name = "categoria", length = 100)
    private String categoria;

    @Size(max = 50, message = "Unidade deve ter no máximo 50 caracteres")
    @Column(name = "unidade", length = 50)
    private String unidade;

    @Column(name = "estoque_minimo")
    private Integer estoqueMinimo = 0;

    @Column(name = "estoque_maximo")
    private Integer estoqueMaximo;

    @Column(name = "ativo", nullable = false)
    private Boolean ativo = true;

    @Column(name = "observacoes", columnDefinition = "TEXT")
    private String observacoes;

    @Column(name = "localizacao", length = 100)
    private String localizacao;

    @Column(name = "fornecedor", length = 200)
    private String fornecedor;

    @OneToMany(mappedBy = "pecaMaterial", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<ItemOrcamento> itensOrcamento = new ArrayList<>();

    @OneToMany(mappedBy = "pecaMaterial", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<ItemOSUtilizado> itensUtilizados = new ArrayList<>();

    @NotNull(message = "Empresa é obrigatória")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "empresa_id", nullable = false)
    private Empresa empresa;
	
    public boolean isEstoqueBaixo() {
        return estoque != null && estoqueMinimo != null && estoque <= estoqueMinimo;
    }
	
    public boolean isEstoqueZerado() {
        return estoque == null || estoque == 0;
    }
	
    public boolean temEstoqueSuficiente(Integer quantidade) {
        if (quantidade == null || estoque == null) return false;
        return estoque >= quantidade;
    }
	
    public boolean baixarEstoque(Integer quantidade) {
        if (temEstoqueSuficiente(quantidade)) {
            this.estoque -= quantidade;
            return true;
        }
        return false;
    }
	
    public void adicionarEstoque(Integer quantidade) {
        if (quantidade != null && quantidade > 0) {
            this.estoque = (this.estoque == null ? 0 : this.estoque) + quantidade;
        }
    }
	
    public boolean isPecaAtiva() {
        return isActive() && ativo;
    }
	
    public Double getValorTotalEstoque() {
        if (preco == null || estoque == null) return null;
        return preco * estoque;
    }
	
    public String getDescricaoCompleta() {
        return String.format("%s - %s (Estoque: %d)", codigo, descricao, estoque);
    }
}