package com.ontimeos.ms;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Classe principal da aplicação OntimeOS.
 * Sistema de gerenciamento de ordens de serviço, clientes, equipamentos e técnicos.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */

@SpringBootApplication
public class OntimeOSApplication {
	public static void main(String[] args) {
		SpringApplication.run(OntimeOSApplication.class, args);
	}
}
