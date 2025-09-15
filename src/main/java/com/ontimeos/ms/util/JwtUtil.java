package com.ontimeos.ms.util;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Utilitário para geração e validação de tokens JWT com alta segurança.
 * Fornece funcionalidades para autenticação e autorização baseada em tokens.
 * Implementa Bearer Token (24h) e Refresh Token (7 dias) com controles de segurança.
 * 
 * @author Sistema OntimeOS
 * @version 2.0
 */

@Component
public class JwtUtil {
	
    @Value("${jwt.secret:UmaChaveSecretaMuitoForteParaAssinarSeusTokensJWTQueNinguemVaiAdivinharComPeloMenos256Bits}")
    private String SECRET_KEY_STRING;
    private Key SECRET_KEY;
	
    public void init() {
        SECRET_KEY = Keys.hmacShaKeyFor(SECRET_KEY_STRING.getBytes());
    }

    public static final long ACCESS_TOKEN_VALIDITY = 24 * 60 * 60 * 1000;
    
    public static final long REFRESH_TOKEN_VALIDITY = 7 * 24 * 60 * 60 * 1000;
    
    private static final String CLAIM_TOKEN_TYPE = "token_type";
    private static final String CLAIM_USER_ID = "user_id";
    private static final String CLAIM_USER_ROLE = "user_role";
    private static final String CLAIM_EMPRESA_ID = "empresa_id";
    
    public static final String TOKEN_TYPE_ACCESS = "access";
    public static final String TOKEN_TYPE_REFRESH = "refresh";

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }
    
    public String extractTokenType(String token) {
        return extractClaim(token, claims -> claims.get(CLAIM_TOKEN_TYPE, String.class));
    }
    
    public Long extractUserId(String token) {
        return extractClaim(token, claims -> claims.get(CLAIM_USER_ID, Long.class));
    }
    
    public String extractUserRole(String token) {
        return extractClaim(token, claims -> claims.get(CLAIM_USER_ROLE, String.class));
    }
    
    public Long extractEmpresaId(String token) {
        return extractClaim(token, claims -> claims.get(CLAIM_EMPRESA_ID, Long.class));
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        if (SECRET_KEY == null) {
            init();
        }
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(SECRET_KEY)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (ExpiredJwtException e) {
            throw new SecurityException("Token expirado", e);
        } catch (UnsupportedJwtException e) {
            throw new SecurityException("Token não suportado", e);
        } catch (MalformedJwtException e) {
            throw new SecurityException("Token malformado", e);
        } catch (io.jsonwebtoken.security.SignatureException e) {
            throw new SecurityException("Assinatura inválida", e);
        } catch (IllegalArgumentException e) {
            throw new SecurityException("Token inválido", e);
        }
    }

    private Boolean isTokenExpiredInternal(String token) {
        final Date expiration = extractExpiration(token);
        return expiration.before(new Date());
    }

    public String generateAccessToken(String username, Long userId, String userRole, Long empresaId) {
        Map<String, Object> claims = new HashMap<>();
        claims.put(CLAIM_TOKEN_TYPE, TOKEN_TYPE_ACCESS);
        claims.put(CLAIM_USER_ID, userId);
        claims.put(CLAIM_USER_ROLE, userRole);
        claims.put(CLAIM_EMPRESA_ID, empresaId);
        return createToken(claims, username, ACCESS_TOKEN_VALIDITY);
    }
    
    public String generateRefreshToken(String username, Long userId, Long empresaId) {
        Map<String, Object> claims = new HashMap<>();
        claims.put(CLAIM_TOKEN_TYPE, TOKEN_TYPE_REFRESH);
        claims.put(CLAIM_USER_ID, userId);
        claims.put(CLAIM_EMPRESA_ID, empresaId);
        return createToken(claims, username, REFRESH_TOKEN_VALIDITY);
    }

    private String createToken(Map<String, Object> claims, String subject, long validity) {
        if (SECRET_KEY == null) {
            init();
        }
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + validity))
                .signWith(SECRET_KEY, SignatureAlgorithm.HS256)
                .compact();
    }

    public Boolean validateToken(String token, String username) {
        try {
            final String extractedUsername = extractUsername(token);
            return (extractedUsername.equals(username) && !isTokenExpiredInternal(token));
        } catch (Exception e) {
            return false;
        }
    }
    
    public Boolean validateAccessToken(String token) {
        try {
            String tokenType = extractTokenType(token);
            return TOKEN_TYPE_ACCESS.equals(tokenType) && !isTokenExpiredInternal(token);
        } catch (Exception e) {
            return false;
        }
    }
    
    public Boolean validateRefreshToken(String token) {
        try {
            String tokenType = extractTokenType(token);
            return TOKEN_TYPE_REFRESH.equals(tokenType) && !isTokenExpiredInternal(token);
        } catch (Exception e) {
            return false;
        }
    }
    
    public Boolean isTokenExpired(String token) {
        try {
            return isTokenExpiredInternal(token);
        } catch (Exception e) {
            return true;
        }
    }
    
    public static Long getEmpresaIdFromAuthentication(Authentication authentication) {
        if (authentication == null || authentication.getPrincipal() == null) {
            throw new SecurityException("Autenticação não encontrada");
        }
        
        // Extrai o token do header Authorization
        String token = authentication.getCredentials() != null ? 
            authentication.getCredentials().toString() : null;
            
        if (token == null) {
            throw new SecurityException("Token não encontrado na autenticação");
        }
        
        // Remove o prefixo "Bearer " se presente
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        
        JwtUtil jwtUtil = new JwtUtil();
        return jwtUtil.extractEmpresaId(token);
    }
}