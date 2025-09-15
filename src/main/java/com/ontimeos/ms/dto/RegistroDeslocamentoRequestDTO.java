package com.ontimeos.ms.dto;

import com.ontimeos.ms.model.RegistroDeslocamento;
import java.time.LocalDate;

/**
 * DTO para requisições de criação e atualização de registros de deslocamento.
 * Contém todos os campos necessários para cadastrar ou modificar um registro de deslocamento.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */
public record RegistroDeslocamentoRequestDTO(
    Long ordemServicoId,
    Long tecnicoId,
    LocalDate data,
    String placaVeiculo,
    Double kmInicial,
    Double kmFinal,
    String saidaDe,
    String chegadaEm
) {
    
    public RegistroDeslocamento toEntity() {
        RegistroDeslocamento registro = new RegistroDeslocamento();
        registro.setData(this.data());
        registro.setPlacaVeiculo(this.placaVeiculo());
        registro.setKmInicial(this.kmInicial());
        registro.setKmFinal(this.kmFinal());
        registro.setSaidaDe(this.saidaDe());
        registro.setChegadaEm(this.chegadaEm());
        return registro;
    }
}