
package com.mssystech.finance_manager.security;

import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

    @Value("${app.jwt.secret}")
    private String secret;

    @Value("${app.jwt.expiration}")
    private long expiration;

    private SecretKey getSigningKey() {

        if (secret == null || secret.isBlank()) {
            throw new IllegalStateException(
                    "A chave secreta JWT não está configurada."
            );
        }

        try {
            byte[] keyBytes = Decoders.BASE64.decode(secret);

            return Keys.hmacShaKeyFor(keyBytes);

        } catch (Exception e) {
            throw new IllegalStateException(
                    "A chave secreta JWT é inválida.",
                    e
            );
        }
    }

    public String gerarToken(String email) {

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "O email do utilizador é obrigatório para gerar o token."
            );
        }

        if (expiration <= 0) {
            throw new IllegalArgumentException(
                    "A duração do token JWT deve ser superior a zero."
            );
        }

        Date agora = new Date();

        Date validade = new Date(
                agora.getTime() + expiration
        );

        return Jwts.builder()
                .subject(email.trim())
                .issuedAt(agora)
                .expiration(validade)
                .signWith(getSigningKey())
                .compact();
    }

    public String extrairEmail(String token) {

        Claims claims = extrairClaims(token);

        String email = claims.getSubject();

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "O token JWT não contém um email válido."
            );
        }

        return email;
    }

    public boolean validarToken(String token) {

        try {

            if (token == null || token.isBlank()) {
                return false;
            }

            Claims claims = extrairClaims(token);

            String email = claims.getSubject();

            return email != null && !email.isBlank();

        } catch (Exception e) {
            return false;
        }
    }

    private Claims extrairClaims(String token) {

        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException(
                    "O token JWT não pode estar vazio."
            );
        }

        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
