package com.nstrange.saasmonolith.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Service
@Slf4j
public class JwtService {

    public static final String JWT_SECRET = "sspICtmSRA5hlxDqStFA9WrgAkHLgf1vc5Gz4zCZbmx";

    private final long JWT_EXPIRATION = 1000 * 60 * 60; // 1 hour

    public String extractEmail(String token) {
//        log.info("Extracting email from token");
        return extractClaim(token, Claims::getSubject);
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
//        log.info("Extracting claim from token");
        final Claims claims = extractAllClaims(token);
//        log.info("Extracted claims: {}", claims);
        return claimsResolver.apply(claims);
    }

//    public Date extractExpiration(String token) {
//        log.info("Extracting expiration from token");
//        return extractClaim(token, Claims::getExpiration);
//    }

//    public Boolean isTokenExpired(String token) {
//        log.info("Checking if token is expired");
//        Date expiration = extractExpiration(token);
//        log.info("Extracted expiration: {}", expiration);
//        return expiration.before(new Date());
//    }

    public Boolean validateToken(String token, UserDetails userDetails) {
//        final String extractedEmail = extractEmail(token);
//        log.info("Extracted email: {}", extractedEmail);
//        log.info("User details username: {}", userDetails.getUsername());
//        return (extractedEmail.equals(userDetails.getUsername()) && !isTokenExpired(token));
        Claims claims = extractAllClaims(token);
        String extractedEmail = claims.getSubject();
//        log.info("Extracted email: {}", extractedEmail);
        Date expiration = claims.getExpiration();
//        log.info("Extracted expiration: {}", expiration);
        return extractedEmail.equals(userDetails.getUsername()) && expiration.after(new Date());
    }

    public Claims extractAllClaims(String token) {
//        log.info("Extracting all claims from token");
        return Jwts.parser()
                .verifyWith(getSignKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String generateAccessToken(String email) {
        Map<String, Object> claims = new HashMap<>();
        return createToken(claims, email);
    }

    public String createToken(Map<String, Object> claims, String email) {
        return Jwts.builder()
                .claims(claims)
                .subject(email)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + JWT_EXPIRATION))
                .signWith(getSignKey(), Jwts.SIG.HS256)
                .compact();
    }

    public SecretKey getSignKey() {
        byte[] keyBytes = Decoders.BASE64.decode(JWT_SECRET);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}