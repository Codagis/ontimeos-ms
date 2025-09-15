package com.ontimeos.ms.controller;

import com.ontimeos.ms.controller.interfaces.IUsuarioController;
import com.ontimeos.ms.dto.DesempenhoTecnicoDTO;
import com.ontimeos.ms.dto.SenhaUpdateRequestDTO;
import com.ontimeos.ms.dto.UsuarioRequestDTO;
import com.ontimeos.ms.dto.UsuarioResponseDTO;
import com.ontimeos.ms.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller responsável pelo gerenciamento de usuários do sistema.
 * Fornece endpoints para CRUD de usuários, controle de senhas e relatórios de desempenho.
 * 
 * @author Sistema OntimeOS
 * @version 1.0
 */

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController implements IUsuarioController {
	
	@Autowired
	private UsuarioService usuarioService;
	
	@Override
	public ResponseEntity<List<UsuarioResponseDTO>> getAllUsuarios() {
		List<UsuarioResponseDTO> usuarios = usuarioService.findAllUsuarios();
		return ResponseEntity.ok(usuarios);
	}
	
	@Override
	public ResponseEntity<UsuarioResponseDTO> getUsuarioById(
			@PathVariable Long id) {
		UsuarioResponseDTO usuario = usuarioService.findUsuarioById(id);
		return ResponseEntity.ok(usuario);
	}
	
	@Override
	public ResponseEntity<UsuarioResponseDTO> createUsuario(
			@RequestBody UsuarioRequestDTO usuarioRequestDTO) {
		UsuarioResponseDTO savedUsuario = usuarioService.createUsuario(usuarioRequestDTO);
		return ResponseEntity.status(HttpStatus.CREATED).body(savedUsuario);
	}
	
	@Override
	public ResponseEntity<UsuarioResponseDTO> updateUsuario(
			@PathVariable Long id,
			@RequestBody UsuarioRequestDTO usuarioRequestDTO) {
		UsuarioResponseDTO updatedUsuario = usuarioService.updateUsuario(id, usuarioRequestDTO);
		return ResponseEntity.ok(updatedUsuario);
	}
	
	@Override
	public ResponseEntity<Void> updatePassword(
			@PathVariable Long id,
			@RequestBody SenhaUpdateRequestDTO request) {
		usuarioService.updatePassword(id, request.novaSenha());
		return ResponseEntity.ok().build();
	}
	
	@Override
	public ResponseEntity<Void> deleteUsuario(
			@PathVariable Long id) {
		usuarioService.deleteUsuario(id);
		return ResponseEntity.noContent().build();
	}
	
	@Override
	public ResponseEntity<List<DesempenhoTecnicoDTO>> getDesempenhoDosTecnicos() {
		List<DesempenhoTecnicoDTO> desempenho = usuarioService.getDesempenhoTecnicos();
		return ResponseEntity.ok(desempenho);
	}
}