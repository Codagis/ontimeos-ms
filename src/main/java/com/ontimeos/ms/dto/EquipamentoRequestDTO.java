package com.ontimeos.ms.dto;

import com.ontimeos.ms.model.Equipamento;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/**
 * DTO para requisições de criação e atualização de equipamentos.
 * Contém todos os campos necessários para cadastrar ou modificar um equipamento de cliente.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */
public record EquipamentoRequestDTO(
    @NotBlank(message = "Tipo é obrigatório")
    @Size(max = 100, message = "Tipo deve ter no máximo 100 caracteres")
    String tipo,
    
    @NotBlank(message = "Marca/Modelo é obrigatório")
    @Size(max = 200, message = "Marca/Modelo deve ter no máximo 200 caracteres")
    String marcaModelo,
    
    @Size(max = 100, message = "Número de série/chassi deve ter no máximo 100 caracteres")
    String numeroSerieChassi,
    
    @PositiveOrZero(message = "Horímetro deve ser positivo ou zero")
    Double horimetro,
    
    @NotNull(message = "ID do cliente é obrigatório")
    Long clienteId,
    
    @NotNull(message = "ID da empresa é obrigatório")
    Long empresaId
) {
    
    public Equipamento toEntity() {
        Equipamento equipamento = new Equipamento();
        equipamento.setTipo(this.tipo());
        equipamento.setMarcaModelo(this.marcaModelo());
        equipamento.setNumeroSerieChassi(this.numeroSerieChassi());
        equipamento.setHorimetro(this.horimetro());
        return equipamento;
    }
}