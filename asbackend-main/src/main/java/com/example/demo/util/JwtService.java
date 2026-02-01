package com.example.demo.util;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.example.demo.entity.Users;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private long expirationTime;

    @Value("${jwt.refresh.expiration:604800000}") // 7 days default
    private long refreshExpirationTime;

    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String generateToken(Users user) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", user.getUserId());
        claims.put("name", user.getName());
        claims.put("email", user.getEmail());
        claims.put("phoneNumber", user.getPhoneNumber());
        claims.put("status", user.getStatus());
        claims.put("referralCount", user.getReferralCount());
        claims.put("refer", user.getReferenceCode());
        claims.put("role", user.getRole().name());  // ✅ include role
        claims.put("type", "access"); // Token type

        Date now = new Date();
        Date expiryDate = new Date(System.currentTimeMillis() + expirationTime);

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(user.getEmail())
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public String generateRefreshToken(Users user) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", user.getUserId());
        claims.put("email", user.getEmail());
        claims.put("type", "refresh"); // Token type

        Date now = new Date();
        Date expiryDate = new Date(System.currentTimeMillis() + refreshExpirationTime);

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(user.getEmail())
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public boolean validateToken(String token, String email) {
        try {
            final String username = extractAllClaims(token).getSubject();
            return (username.equals(email) && !isTokenExpired(token));
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    public boolean validateRefreshToken(String token) {
        try {
            Claims claims = extractAllClaims(token);
            String tokenType = (String) claims.get("type");
            return "refresh".equals(tokenType) && !isTokenExpired(token);
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    public String getEmailFromToken(String token) {
        try {
            return extractAllClaims(token).getSubject();
        } catch (JwtException | IllegalArgumentException e) {
            return null;
        }
    }

    private boolean isTokenExpired(String token) {
        return extractAllClaims(token).getExpiration().before(new Date());
    }

    public Map<String, Object> decodeToken(String token) {
        try {
            // Validate token first
            if (token == null || token.trim().isEmpty()) {
                throw new IllegalArgumentException("Token is null or empty");
            }
            
            // Check if token is expired
            if (isTokenExpired(token)) {
                throw new IllegalArgumentException("Token has expired");
            }
            
            Claims claims = extractAllClaims(token);
            Map<String, Object> response = new HashMap<>();
            response.put("id", claims.get("id"));
            response.put("name", claims.get("name"));
            response.put("email", claims.getSubject());
            response.put("phoneNumber", claims.get("phoneNumber"));
            response.put("status", claims.get("status"));
            response.put("referralCount", claims.get("referralCount"));
            response.put("refer", claims.get("refer"));
            response.put("role", claims.get("role"));
            return response;
        } catch (JwtException e) {
            System.err.println("❌ JWT parsing error: " + e.getMessage());
            throw new IllegalArgumentException("Invalid JWT token: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("❌ Unexpected error in decodeToken: " + e.getMessage());
            throw new RuntimeException("Failed to decode token: " + e.getMessage());
        }
    }
}
