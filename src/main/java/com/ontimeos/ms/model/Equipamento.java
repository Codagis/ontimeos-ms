package com.ontimeos.ms.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.*;

/**
 * Entidade responsável pelo gerenciamento de equipamentos dos clientes.
 * Representa máquinas, veículos e outros equipamentos com suas características técnicas.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */
@Entity
@Table(name = "equipamentos",
       indexes = {
           @Index(name = "idx_equipamento_cliente", columnList = "cliente_id"),
           @Index(name = "idx_equipamento_tipo", columnList = "tipo"),
           @Index(name = "idx_equipamento_numero_serie", columnList = "numero_serie_chassi"),
           @Index(name = "idx_equipamento_deleted", columnList = "deleted")
       },
       uniqueConstraints = {
           @UniqueConstraint(name = "uk_equipamento_numero_serie", columnNames = "numero_serie_chassi")
       })
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = {"cliente", "empresa"})
public class Equipamento extends BaseEntity {

    @NotBlank(message = "Tipo é obrigatório")
    @Size(max = 100, message = "Tipo deve ter no máximo 100 caracteres")
    @Column(name = "tipo", nullable = false, length = 100)
    private String tipo;

    @NotBlank(message = "Marca/Modelo é obrigatório")
    @Size(max = 200, message = "Marca/Modelo deve ter no máximo 200 caracteres")
    @Column(name = "marca_modelo", nullable = false, length = 200)
    private String marcaModelo;

    @Size(max = 100, message = "Número de série/chassi deve ter no máximo 100 caracteres")
    @Column(name = "numero_serie_chassi", unique = true, length = 100)
    private String numeroSerieChassi;

    @PositiveOrZero(message = "Horímetro deve ser positivo ou zero")
    @Column(name = "horimetro", precision = 10)
    private Double horimetro;

    @NotNull(message = "Cliente é obrigatório")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    @NotNull(message = "Empresa é obrigatória")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "empresa_id", nullable = false)
    private Empresa empresa;

    public String getDescricaoCompleta() {
        StringBuilder sb = new StringBuilder();
        if (tipo != null) {
            sb.append(tipo);
        }
        if (marcaModelo != null && !marcaModelo.isEmpty()) {
            if (sb.length() > 0) sb.append(" - ");
            sb.append(marcaModelo);
        }
        if (numeroSerieChassi != null && !numeroSerieChassi.isEmpty()) {
            if (sb.length() > 0) sb.append(" (");
            sb.append(numeroSerieChassi).append(")");
        }
        return sb.toString();
    }
}