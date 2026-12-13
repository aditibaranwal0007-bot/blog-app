package com.blog.backend.security;

import com.blog.backend.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
public class JwtService {

    private final SecretKey key;      // the secret key used to sign tokens
    private final long expirationMs;  // how long a token lives

    // Spring fills these two values from your properties files
    public JwtService(@Value("${app.jwt.secret}") String secret,
                      @Value("${app.jwt.expiration-ms}") long expirationMs) {
        // turn the secret text into a real key object
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expirationMs = expirationMs;
    }

    // Make a token for this user (used after login or register)
    public String generateToken(User user) {
        Date now = new Date();
        return Jwts.builder()
                .subject(user.getEmail())                 // who the token is for
                .claim("role", user.getRole())            // extra fact: USER or ADMIN
                .issuedAt(now)                            // when it was made
                .expiration(new Date(now.getTime() + expirationMs)) // when it dies
                .signWith(key)                            // stamp it with the secret key
                .compact();                               // build the final text
    }

    // Read a token. This also CHECKS the signature and the expiry.
    // If the token is fake or expired, it throws an error.
    public Claims parse(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}