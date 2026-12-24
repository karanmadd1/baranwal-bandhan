package com.baranwalbandhan.metrimonial.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

@Component
public class JwtUtil {

    private final Key signingKey;

    public JwtUtil(@Value("${app.jwt.secret}") String secret) {

        this.signingKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    private Key getKey() {
        return signingKey;
    }

    // 1. Generate JWT token
    public String generateToken(String email) {

        return Jwts.builder().setSubject(email).setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 86400000))
                .signWith(getKey(), SignatureAlgorithm.HS256).compact();
    }

    // 2. Extract email from JWT
    public String extractEmail(String token) {

        return Jwts.parserBuilder().setSigningKey(getKey())
                .build().parseClaimsJws(token).getBody().getSubject();
    }

    // 3. Validate JWT token
    public boolean validateToken(String token, UserDetails userDetails) {

        try {

            Claims claims = Jwts.parserBuilder().setSigningKey(getKey()).build().parseClaimsJws(token).getBody();

            String email = claims.getSubject();

            return email != null && email.equals(userDetails.getUsername())
                    && claims.getExpiration() != null && claims.getExpiration().after(new Date())
                    && userDetails.isEnabled() && userDetails.isAccountNonLocked()
                    && userDetails.isAccountNonExpired() && userDetails.isCredentialsNonExpired();

        } catch (JwtException | IllegalArgumentException e) {

            return false;
        }
    }
}