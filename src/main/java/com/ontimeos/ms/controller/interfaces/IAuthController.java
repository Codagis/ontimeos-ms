package com.ontimeos.ms.controller.interfaces;

import com.ontimeos.ms.dto.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Autenticação", description = "Endpoints para autenticação e gerenciamento de tokens JWT")
public interface IAuthController {
    
    @Operation(
            summary = "Realizar login",
            description = "Autentica um usuário e retorna tokens de acesso (access token e refresh token)"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Login realizado com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = LoginResponseDTO.class),
                            examples = @ExampleObject(
                                    name = "Login bem-sucedido",
                                    value = "{\"id\": 1, \"nome\": \"João Silva\", \"cracha\": \"TEC001\", \"email\": \"joao@empresa.com\", \"perfil\": \"TECNICO\", \"accessToken\": \"eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...\", \"refreshToken\": \"eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...\", \"tokenType\": \"Bearer\", \"expiresIn\": 86400, \"fotoPerfil\": \"base64encodedimage\"}"
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Credenciais inválidas",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "Credenciais inválidas",
                                    value = "{\"message\": \"Credenciais inválidas\"}"
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Usuário inativo",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "Usuário inativo",
                                    value = "{\"message\": \"Usuário inativo\"}"
                            )
                    )
            )
    })
    @PostMapping("/login")
    ResponseEntity<LoginResponseDTO> login(
            @RequestBody LoginRequestDTO loginRequestDTO,
            HttpServletRequest request);
    
    @Operation(
            summary = "Renovar token",
            description = "Renova o access token usando o refresh token"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Token renovado com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = TokenResponseDTO.class),
                            examples = @ExampleObject(
                                    name = "Token renovado",
                                    value = "{\"accessToken\": \"eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...\", \"refreshToken\": \"eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...\", \"tokenType\": \"Bearer\", \"expiresIn\": 86400}"
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Refresh token inválido ou expirado",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "Refresh token inválido",
                                    value = "{\"message\": \"Refresh token inválido ou expirado\"}"
                            )
                    )
            )
    })
    @PostMapping("/refresh")
    ResponseEntity<TokenResponseDTO> refreshToken(
            @RequestBody RefreshTokenRequestDTO refreshTokenRequest,
            HttpServletRequest request);
    
    @Operation(
            summary = "Realizar logout",
            description = "Invalida o refresh token e encerra a sessão"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Logout realizado com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "Logout bem-sucedido",
                                    value = "{\"message\": \"Logout realizado com sucesso\"}"
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Refresh token inválido",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "Refresh token inválido",
                                    value = "{\"message\": \"Refresh token inválido\"}"
                            )
                    )
            )
    })
    @PostMapping("/logout")
    ResponseEntity<?> logout(
            @RequestBody LogoutRequestDTO logoutRequest);
    
    @Operation(
            summary = "Logout de todas as sessões",
            description = "Invalida todos os refresh tokens do usuário"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Logout de todas as sessões realizado com sucesso",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "Logout de todas as sessões",
                                    value = "{\"message\": \"Logout de todas as sessões realizado com sucesso\"}"
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erro interno do servidor",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "Erro interno",
                                    value = "{\"message\": \"Erro interno do servidor\"}"
                            )
                    )
            )
    })
    @PostMapping("/logout-all")
    ResponseEntity<?> logoutAllSessions(Authentication authentication);
    
    @Operation(
            summary = "Validar token",
            description = "Valida se o access token é válido"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Token válido",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "Token válido",
                                    value = "{\"valid\": true, \"username\": \"joao@empresa.com\", \"authorities\": [\"ROLE_TECNICO\"]}"
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Token inválido",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "Token inválido",
                                    value = "{\"valid\": false, \"message\": \"Token inválido\"}"
                            )
                    )
            )
    })
    @GetMapping("/validate")
    ResponseEntity<?> validateToken(Authentication authentication);
}