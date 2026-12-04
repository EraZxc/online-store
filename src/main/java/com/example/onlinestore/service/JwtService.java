package com.example.onlinestore.service;
import io.jsonwebtoken.Jwt;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
public class JwtService {
    private final SecretKey secretKey;
    private final long accessExpiration;
    private final long refreshExpiration;

public JwtService(
        @Value("${jwt.secret}")String secret,
        @Value("${jwt.expiration}") long accessExpiration,
        @Value("${jwt.refresh-expiration}") long refreshExpiration){
            this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
            this.accessExpiration = accessExpiration;
            this.refreshExpiration = refreshExpiration;
}

public String generateAccessToken(String username){
    return generateToken(username, accessExpiration);
}
public String generateRefreshToken(String username){
    return generateToken(username, refreshExpiration);
}

private String generateToken(String username, long expiration){
            Date now = new Date();
            return Jwts.builder()
                    .subject(username)
                    .issuedAt(now)
                    .expiration(new Date(now.getTime() + expiration))
                    .signWith(secretKey)
                    .compact();
}
public String extractUsername(String token){
            return Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload()
                    .getSubject();
}

}
