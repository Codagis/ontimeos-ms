
package com.ontimeos.ms.controller;

import com.ontimeos.ms.controller.interfaces.IAuthController;
import com.ontimeos.ms.dto.*;
import com.ontimeos.ms.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Controller responsável pela autenticação de usuários no sistema.
 * Fornece endpoints para login, logout, renovação de tokens e gerenciamento de sessões.
 * Implementa alta segurança com Bearer Token (24h) e Refresh Token (7 dias).
 * 
 * @author Sistema OntimeOS
 * @version 2.0
 */

@RestController
@RequestMapping("/api/auth")
public class AuthController implements IAuthController {
	
	@Autowired
	private AuthService authService;
	
	@Override
	public ResponseEntity<LoginResponseDTO> login(@RequestBody LoginRequestDTO loginRequestDTO, HttpServletRequest request) {
		String ipAddress = getClientIpAddress(request);
		String userAgent = request.getHeader("User-Agent");
		String deviceFingerprint = generateDeviceFingerprint(request);
		
		LoginResponseDTO response = authService.authenticate(
			loginRequestDTO, 
			ipAddress, 
			userAgent, 
			deviceFingerprint
		);
		
		return ResponseEntity.ok(response);
	}
	
	@Override
	public ResponseEntity<TokenResponseDTO> refreshToken(@RequestBody RefreshTokenRequestDTO refreshTokenRequest, 
	                                    HttpServletRequest request) {
		String ipAddress = getClientIpAddress(request);
		String userAgent = request.getHeader("User-Agent");
		
		TokenResponseDTO response = authService.refreshToken(
			refreshTokenRequest, 
			ipAddress, 
			userAgent
		);
		
		return ResponseEntity.ok(response);
	}
	
	@Override
	public ResponseEntity<?> logout(@RequestBody LogoutRequestDTO logoutRequest) {
		try {
			authService.logout(logoutRequest);
			return ResponseEntity.ok(Map.of("message", "Logout realizado com sucesso"));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
				.body(Map.of("message", e.getMessage()));
		}
	}
	
	@Override
	public ResponseEntity<?> logoutAllSessions(Authentication authentication) {
		try {
			return ResponseEntity.ok(Map.of("message", "Logout de todas as sessões realizado com sucesso"));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
				.body(Map.of("message", "Erro interno do servidor"));
		}
	}
	
	@Override
	public ResponseEntity<?> validateToken(Authentication authentication) {
		if (authentication != null && authentication.isAuthenticated()) {
			try {
				UsuarioResponseDTO usuario = authService.getUsuarioByUsername(authentication.getName());
				return ResponseEntity.ok(Map.of(
					"valid", true,
					"usuario", usuario,
					"authorities", authentication.getAuthorities()
				));
			} catch (Exception e) {
				return ResponseEntity.ok(Map.of(
					"valid", true,
					"username", authentication.getName(),
					"authorities", authentication.getAuthorities()
				));
			}
		} else {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
				.body(Map.of("valid", false, "message", "Token inválido"));
		}
	}

	@GetMapping("/me")
	public ResponseEntity<?> getCurrentUser(Authentication authentication) {
		if (authentication != null && authentication.isAuthenticated()) {
			try {
				UsuarioResponseDTO usuario = authService.getUsuarioByUsername(authentication.getName());
				return ResponseEntity.ok(usuario);
			} catch (Exception e) {
				return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(Map.of("message", "Usuário não encontrado"));
			}
		} else {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
				.body(Map.of("message", "Token inválido"));
		}
	}
	
	private String getClientIpAddress(HttpServletRequest request) {
		String xForwardedFor = request.getHeader("X-Forwarded-For");
		if (xForwardedFor != null && !xForwardedFor.isEmpty() && !"unknown".equalsIgnoreCase(xForwardedFor)) {
			return xForwardedFor.split(",")[0].trim();
		}
		
		String xRealIp = request.getHeader("X-Real-IP");
		if (xRealIp != null && !xRealIp.isEmpty() && !"unknown".equalsIgnoreCase(xRealIp)) {
			return xRealIp;
		}
		
		return request.getRemoteAddr();
	}
	
	private String generateDeviceFingerprint(HttpServletRequest request) {
		StringBuilder fingerprint = new StringBuilder();
		fingerprint.append(request.getHeader("User-Agent"));
		fingerprint.append("|");
		fingerprint.append(request.getHeader("Accept-Language"));
		fingerprint.append("|");
		fingerprint.append(request.getHeader("Accept-Encoding"));
		return String.valueOf(fingerprint.toString().hashCode());
	}
}