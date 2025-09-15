package com.ontimeos.ms.controller;

import com.ontimeos.ms.controller.interfaces.IHealthController;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller responsável pelos endpoints de health check e status da aplicação.
 * Fornece informações básicas sobre o estado do sistema.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */

@RestController
public class HealthController implements IHealthController {
	
	@Override
	public String health() {
		return "OK";
	}
	
	@Override
	public String home() {
		return "Nordeste Serviços API - Running!";
	}
} 