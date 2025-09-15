package com.ontimeos.ms.dto;

/**
 * DTO para informações de desempenho de técnicos.
 * Contém dados de performance e estatísticas de técnicos.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */
public record DesempenhoTecnicoDTO(
    Long id,
    String nome,
    String fotoPerfil,
    int totalOS,
    double desempenho
) {}