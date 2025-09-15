package com.ontimeos.ms.controller;

import com.ontimeos.ms.controller.interfaces.ITempImageController;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Controller responsável pelo acesso a imagens temporárias do sistema.
 * Fornece endpoints para recuperar arquivos de imagem armazenados temporariamente.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */

@RestController
@RequestMapping("/api/internal/temp-images")
public class TempImageController implements ITempImageController {
	
	@Override
	public ResponseEntity<InputStreamResource> getTempImage(
			@PathVariable String filename) {
		try {
			
			Path filePath = Paths.get(System.getProperty("java.io.tmpdir"), filename);
			File file = filePath.toFile();
			
			if (file.exists()) {
				InputStreamResource resource = new InputStreamResource(new FileInputStream(file));
				
				return ResponseEntity.ok()
						.contentType(MediaType.parseMediaType(Files.probeContentType(filePath)))
						.body(resource);
			} else {
				return ResponseEntity.notFound().build();
			}
		} catch (IOException e) {
			return ResponseEntity.internalServerError().build();
		}
	}
}