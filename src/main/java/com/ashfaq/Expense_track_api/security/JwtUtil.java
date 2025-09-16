package com.ashfaq.Expense_track_api.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Component
public class JwtUtil {

    private final Key key;
    private final long jwtExpiration; 

    public JwtUtil(
        @Value("${jwt.secret}") String secret,
        @Value("${jwt.expiration}") long jwtExpiration) {
    this.key = Keys.hmacShaKeyFor(secret.getBytes());
    this.jwtExpiration = jwtExpiration;
}

public String generateToken(UUID id, String name, String email) {
    Map<String, Object> claims = new HashMap<>();
    claims.put("id", id);
    claims.put("email", email);
    claims.put("name", name);

    return Jwts.builder()
            .setClaims(claims)
            .setSubject(email) // subject = email
            .setIssuedAt(new Date())
            .setExpiration(new Date(System.currentTimeMillis() + jwtExpiration)) // ✅ fixed
            .signWith(key, SignatureAlgorithm.HS256)
            .compact();
}

public String extractUsername(String token) {
    return Jwts.parserBuilder()
            .setSigningKey(key)
            .build()
            .parseClaimsJws(token)
            .getBody()
            .getSubject();
}

public UUID extractUserId(String token) {
    return UUID.fromString(Jwts.parserBuilder()
            .setSigningKey(key)
            .build()
            .parseClaimsJws(token)
            .getBody()
            .get("id", String.class));
}

public String extractName(String token) {
    return Jwts.parserBuilder()
            .setSigningKey(key)
            .build()
            .parseClaimsJws(token)
            .getBody()
            .get("name", String.class);
}

public boolean validateToken(String token) {
    try {
        Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token);
        return true;
    } catch (JwtException | IllegalArgumentException e) {
        return false;
    }
}

}
