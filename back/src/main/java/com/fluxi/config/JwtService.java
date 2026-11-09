package com.fluxi.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.security.SecureRandom;
import java.util.Date;
import java.util.UUID;

@Service
public class JwtService {

    private static final Logger log = LoggerFactory.getLogger(JwtService.class);
    private static final int TAMANHO_MINIMO_BYTES = 32; // exigido pelo HS256

    private final Key signingKey;

    /**
     * Usa a chave informada em api.security.token.secret (ou na variável API_SECURITY_TOKEN_SECRET).
     * Se nenhuma for informada, gera uma chave aleatória a cada inicialização: os tokens
     * emitidos deixam de valer quando a API reinicia, e os usuários precisam entrar de novo.
     */
    public JwtService(@Value("${api.security.token.secret:}") String secret) {
        if (secret == null || secret.isBlank()) {
            byte[] aleatoria = new byte[64];
            new SecureRandom().nextBytes(aleatoria);
            this.signingKey = Keys.hmacShaKeyFor(aleatoria);
            log.warn("Nenhuma chave JWT configurada (api.security.token.secret / API_SECURITY_TOKEN_SECRET). "
                    + "Usando uma chave aleatória: os logins expiram sempre que a API reiniciar.");
            return;
        }

        byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < TAMANHO_MINIMO_BYTES) {
            throw new IllegalStateException("A chave JWT precisa ter pelo menos " + TAMANHO_MINIMO_BYTES
                    + " bytes. Gere uma com: openssl rand -base64 48");
        }
        this.signingKey = Keys.hmacShaKeyFor(bytes);
    }

    private Key getSigningKey() {
        return signingKey;
    }

    public String gerarToken(String email, UUID tenantId, Long usuarioId, String perfil) {
        return Jwts.builder()
                .setSubject(email)
                .claim("tenant_id", tenantId.toString())
                .claim("usuario_id", usuarioId)
                .claim("perfil", perfil)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 86400000))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public Claims extrairClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public boolean isTokenValido(String token) {
        try {
            Claims claims = extrairClaims(token);
            return !claims.getExpiration().before(new Date());
        } catch (Exception e) {
            return false;
        }
    }
}