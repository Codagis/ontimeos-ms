package com.ontimeos.ms.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Exceção para erros de regras de negócio.
 * Representa violações de regras específicas do domínio da aplicação.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }

    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }
}