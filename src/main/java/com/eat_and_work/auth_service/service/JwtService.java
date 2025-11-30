package com.eat_and_work.auth_service.service;

import com.eat_and_work.auth_service.enitity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
@RequiredArgsConstructor
public class JwtService {

    private final SecretKey key;

    @Value("${security.jwt.access-expiry-minutes:30}")
    private long accessExpiry;

    @Value("${security.jwt.refresh-expiry-days:30}")
    private long refreshExpiry;

    public String generateAccessToken(User user) {
        return Jwts.builder()
            .subject(user.getId().toString())
            .claim("role", user.getRole().name())
            .claim("tenantId", user.getTenantId())
            .issuedAt(new Date())
            .expiration(new Date(System.currentTimeMillis() + accessExpiry * 60 * 1000))
            .signWith(key)
            .compact();
    }

    public String generateRefreshToken(User user) {
        return Jwts.builder()
            .subject(user.getId().toString())
            .issuedAt(new Date())
            .expiration(new Date(System.currentTimeMillis() + refreshExpiry * 24 * 60 * 60 * 1000L))
            .signWith(key)
            .compact();
    }

    public Claims extractClaims(String token) {
        return Jwts.parser()
            .verifyWith(key)
            .build()
            .parseSignedClaims(token)
            .getPayload();
    }
}