package com.ontimeos.ms.enumerator;

/**
 * Enumeração dos status possíveis para ordens de serviço.
 * Define os estados do ciclo de vida de uma solicitação de manutenção.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */
public enum StatusOS {
    EM_ABERTO,
    ATRIBUIDA,
    EM_ANDAMENTO,
    PENDENTE_PECAS,
    AGUARDANDO_APROVACAO,
    CONCLUIDA,
    ENCERRADA,
    CANCELADA
}