package com.communityconnect.backend.security;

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
    private final SecretKey signingKey;
    private final long expiration;

    //constructor
    public JwtService(@Value("${JWT_SECRET}") String secret, @Value("${jwt.expiration}") long expiration){
        //The generated secret needs to be at least 32 bytes for this HMAC-SHA key configuration.
        // openssl rand -base64 32 produces a 32-byte value encoded as Base64,
        // so its Base64 text is longer than 32 characters.
        // For this code, decode it before creating the key.
        byte[] keyBytes = java.util.Base64.getDecoder().decode(secret);
        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
        this.expiration = expiration;
    }

    //creates a signed token for a user
    public String generateToken(Long userId, String email){
        Date now = new Date();
        Date expirationDate = new Date(now.getTime() + expiration);
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("email", email)
                .issuedAt(now)
                .expiration(expirationDate)
                .signWith(signingKey)
                .compact();
    }

    //reads the user's ID from a verified token
    public Long extractUserId(String token){
        Claims claims = Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return Long.parseLong(claims.getSubject());
    }

    //checks whether the token is valid and unexpired
    public boolean isTokenValid(String token){
        try {
            extractUserId(token);
            return true;
        } catch (Exception exception){
            return false;
        }
    }

    //user's database ID is stored as the JWT subject
    //their email is included as a claim
    //the signing key verifies that the token hasn't been altered
    //the expiration is set to 24 hours using your configuration
}
