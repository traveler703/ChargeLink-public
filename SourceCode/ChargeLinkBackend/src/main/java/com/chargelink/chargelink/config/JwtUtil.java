package com.chargelink.chargelink.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.Date;
import java.util.Map;

@Component
public class JwtUtil {

    @Value("${jwt.secret:YWFhYWFhYWFhYWFhYWFhYWFhYWFhYWFhYWFhYQ==}")
    private String base64Secret;

    @Value("${jwt.expirationMillis:2592000000}") // default 30 days
    private long expirationMillis;

    private Key getSigningKey() {
        byte[] keyBytes;
        try {
            keyBytes = Decoders.BASE64.decode(base64Secret);
        } catch (IllegalArgumentException ignore) {
            keyBytes = base64Secret.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        }

        if (keyBytes == null || keyBytes.length < 32) {
            // Derive a 256-bit key via SHA-256 to satisfy HS256 requirement
            try {
                MessageDigest sha256 = MessageDigest.getInstance("SHA-256");
                byte[] derived = sha256.digest(base64Secret.getBytes(java.nio.charset.StandardCharsets.UTF_8));
                keyBytes = Arrays.copyOf(derived, 32);
            } catch (Exception e) {
                throw new IllegalStateException("Failed to derive JWT signing key", e);
            }
        }

        return Keys.hmacShaKeyFor(keyBytes);
    }

    public String generateToken(String subject, Map<String, Object> claims) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + expirationMillis);
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuedAt(now)
                .setExpiration(expiry)
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public Claims validateAndParse(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}


