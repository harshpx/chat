package com.chat.auth_service.Services;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {
  @Value("${jwt.secret}")
  private String secret;

  @Value("${jwt.access-expiration}")
  private long accessTokenExpiration;

  @Value("${jwt.refresh-expiration}")
  private long refreshTokenExpiration;

  public String generateAccessToken(String userId) {
    return generateToken(userId, accessTokenExpiration);
  }

  public String generateRefreshToken(String userId) {
    return generateToken(userId, refreshTokenExpiration);
  }

  private String generateToken(String userId, long expirationInMillis) {
    Key signingKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    Date now = new Date();
    Date expiryDate = new Date(now.getTime() + expirationInMillis);
    return Jwts.builder()
        .subject(userId)
        .issuedAt(now)
        .expiration(expiryDate)
        .signWith(signingKey)
        .compact();
  }
}
